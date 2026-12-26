"""Build with a local, official 1.21.11 install, Python 3.10+ and JDK 21. No Gradle or API mod needed."""
from pathlib import Path
import argparse
import hashlib
import json
import os
import struct
import subprocess
import sys
import tempfile
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parent
BUILD = ROOT / 'build'
MAVEN = 'https://maven.fabricmc.net/net/fabricmc/'
# Pinned artifacts, including the standalone Tiny Remapper CLI and merged Yarn mappings.
DEP = {
    'merged': ('yarn/1.21.11+build.4/yarn-1.21.11+build.4-mergedv2.jar',
               '022b53e490de387138f36e52ed315bf78ded6d1a85b1a7b6cc55dabbd0461b97'),
    'remap': ('tiny-remapper/0.12.3/tiny-remapper-0.12.3-fat.jar',
              '703a3d340f4e06e850efbfd05ce4fbee3e367c4a59d48486504f7341410f4be5'),
    'loader': ('fabric-loader/0.18.4/fabric-loader-0.18.4.jar',
               'ea300b841949a290641db8c137e3da205462a089a7472d8f1657179fd23bcf4a'),
    'mixin': ('sponge-mixin/0.17.0+mixin.0.8.7/sponge-mixin-0.17.0+mixin.0.8.7.jar',
              'e7889fcd185e4199052dcbcf0fe2128581cbf8630aea7feb37429667b1ba49a9'),
}

def dependency(name):
    path = BUILD / (name + '.jar')
    url, expected = DEP[name]
    data = path.read_bytes() if path.exists() else urllib.request.urlopen(MAVEN+url, timeout=45).read()
    if hashlib.sha256(data).hexdigest() != expected:
        raise ValueError('SHA-256 mismatch for ' + name)
    if not path.exists():
        path.write_bytes(data)
    return path

def run(*args):
    subprocess.run([str(x) for x in args], check=True)

def pack(files, target):
    with zipfile.ZipFile(target, 'w') as out:
        for name, data in sorted(files.items()):
            info = zipfile.ZipInfo(name, date_time=(2025,1,1,0,0,0))
            info.create_system = 0
            out.writestr(info, data, compress_type=zipfile.ZIP_DEFLATED)

def sources(folder):
    return sorted((ROOT / folder).rglob('*.java'))

def include_films(files, resources):
    """Check the player's seek table and payload before packing a signed update."""
    for stem, seconds in (('guide', 48), ('lore', 64)):
        root = 'tour/' + stem
        for suffix in ('.idx', '.mjpg', '.ogg'):
            files[root + suffix] = (resources / (root + suffix)).read_bytes()
        table = files[root + '.idx']
        frames = files[root + '.mjpg']
        fps, count = struct.unpack_from('>ii', table)
        if not 1 <= fps <= 30 or count != seconds*fps or len(table) != 8+count*4:
            raise ValueError('Invalid film timeline for ' + stem)
        pos = 0
        for (size,) in struct.iter_unpack('>i', table[8:]):
            if not 4 <= size <= 1024*1024 or frames[pos:pos+2] != b'\xff\xd8' or frames[pos+size-2:pos+size] != b'\xff\xd9':
                raise ValueError('Damaged frame for ' + stem)
            pos += size
        audio = files[root + '.ogg']
        if pos != len(frames) or not audio.startswith(b'OggS') or b'\x01vorbis' not in audio[:128]:
            raise ValueError('Incomplete film for ' + stem)
        print(stem, count, 'frames,', seconds, 'seconds')

def grove_packs(base,resources):
    """Generate local-to-save packs, outside the globally mounted assets/data roots."""
    grove=base/'grove'
    for generator in ('grove_data.py','grove_plants.py'):
        run(sys.executable,ROOT/'tools'/generator,grove)
    data={f.relative_to(grove).as_posix():f.read_bytes() for f in grove.rglob('*') if f.is_file()}
    if not any(k.endswith('.nbt') for k in data):
        raise ValueError('Missing Grove world generation templates')
    pack(data,BUILD/'oreo-grove.zip')
    skins={'pack.mcmeta':json.dumps({'pack':{'min_format':[75,0],'max_format':[75,0],
                                             'description':'Oreo Grove animals'}}).encode()}
    for kind in ('cow','pig','chicken'):
        path='assets/lastact/textures/entity/grove/'+kind+'.png'
        skins[path]=(resources/path).read_bytes()
    pack(skins,BUILD/'grove-animals.zip')

def main():
    default = Path(os.environ.get('APPDATA',Path.home())) / '.minecraft'
    if sys.platform == 'darwin':
        default = Path.home()/'Library/Application Support/minecraft'
    parser = argparse.ArgumentParser()
    parser.add_argument('--minecraft', type=Path, default=default, help='Official launcher game directory')
    parser.add_argument('--test', action='store_true', help='Run offline scene, attribution and update tests')
    parser.add_argument('--gallery',action='store_true',help='Render the gallery to build/gallery')
    args = parser.parse_args()
    mc = args.minecraft
    BUILD.mkdir(exist_ok=True)
    client = mc / 'versions/1.21.11/1.21.11.jar'
    if not client.exists() or hashlib.sha1(client.read_bytes()).hexdigest() != 'ba2df812c2d12e0219c489c4cd9a5e1f0760f5bd':
        sys.exit('Install Minecraft Java 1.21.11 using the official launcher first or pass --minecraft PATH.')
    version = json.loads(client.with_suffix('.json').read_text(encoding='utf-8'))
    libs = [mc/'libraries'/item['downloads']['artifact']['path'] for item in version['libraries']]
    libs = [p for p in libs if p.exists() and 'natives-' not in p.name]
    remap, loader, mixin = map(dependency, ('remap','loader','mixin'))
    mapping = BUILD / 'merged.tiny'
    with zipfile.ZipFile(dependency('merged')) as z:
        mapping.write_bytes(z.read('mappings/mappings.tiny'))
    named = BUILD/'named.jar'
    with tempfile.TemporaryDirectory(dir=BUILD) as tmp:
        base = Path(tmp)
        resources = ROOT/'src/main/resources'
        grove_packs(base,resources)
        if not named.exists():
            run('java','-jar',remap,client,base/'named.jar',mapping,'official','named','--ignoreConflicts')
            (base/'named.jar').replace(named)
        classes = base/'classes'
        cp = os.pathsep.join(map(str,[named, loader, mixin, *libs]))
        run('javac','--release','21','-encoding','UTF-8','-proc:none','-cp',cp,
            '-d',classes,*sources('src/main/java'))
        if args.test or args.gallery:
            tools = BUILD/'tools'
            testcp = os.pathsep.join(map(str,[tools,classes,cp]))
            run('javac','--release','21','-encoding','UTF-8','-proc:none','-cp',testcp,
                '-d',tools,*sources('tools'))
            if args.test:
                run('java','-cp',testcp,'dev.lastact.SceneTests')
                run('java','-Djava.awt.headless=true','-cp',testcp,'dev.lastact.OreoWorldTests',client)
                run('java','-cp',testcp,'dev.lastact.GroveTests',BUILD)
                run('java','-cp',testcp,'dev.lastact.update.UpdateTests')
            if args.gallery:
                run('java','-Djava.awt.headless=true','-cp',testcp,'dev.lastact.Preview',BUILD/'gallery')
                run('java','-Djava.awt.headless=true','-cp',testcp,'dev.lastact.AnchorGallery',BUILD/'gallery/anchors.png')
                run('java','-Djava.awt.headless=true','-cp',testcp,'dev.lastact.OreoGallery',BUILD/'gallery/oreo-mode.png',ROOT/'src/main/resources/assets/lastact/textures')
        # Injection selectors and accessors already use runtime intermediary IDs.
        out = base/'intermediary'
        out.mkdir()
        run('java','-jar',remap,classes,out,mapping,'named','intermediary',named,
            loader,mixin,'--ignoreConflicts')
        files = {p.relative_to(out).as_posix():p.read_bytes() for p in out.rglob('*.class')}
        for name in ('oreo-grove.zip','grove-animals.zip'):
            files['grove/'+name]=(BUILD/name).read_bytes()
        for filename in ['fabric.mod.json','lastact.mixins.json','lastact.pub']:
            files[filename] = (resources/filename).read_bytes()
        for asset in (resources/'assets/lastact').rglob('*'):
            if asset.suffix in ('.png','.json','.mcmeta'):
                files[asset.relative_to(resources).as_posix()] = asset.read_bytes()
        include_films(files, resources)
        target = BUILD/'OreoCraft-1.21.11.jar'
        pack(files,target)
        if target.stat().st_size >= 8*1024*1024:
            raise ValueError('JAR exceeds the download limit of existing installations')
        # Preserve the update endpoint and the download link from earlier releases.
        for alias in ('last-act-1.21.11.jar', 'CrystalOreo-1.21.11.jar'):
            (BUILD/alias).write_bytes(target.read_bytes())
        print(target, hashlib.sha256(target.read_bytes()).hexdigest())

if __name__ == '__main__':
    main()
