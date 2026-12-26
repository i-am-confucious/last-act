package dev.lastact.update;

import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;

/** Offline release tooling. Do not package this class or the private signing key in the mod. */
public final class ReleaseTool {
    public static void main(String[] args) throws Exception {
        if (args.length == 3 && "keygen".equals(args[0])) {
            Path secret = Path.of(args[1]);
            Path pub = Path.of(args[2]);
            if (Files.exists(pub)) throw new FileAlreadyExistsException(pub.toString());
            KeyPair pair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
            if (secret.getFileSystem().supportedFileAttributeViews().contains("posix")) {
                Files.createFile(secret, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
                Files.write(secret, pair.getPrivate().getEncoded(), LinkOption.NOFOLLOW_LINKS, StandardOpenOption.WRITE);
            } else {
                Files.write(secret, pair.getPrivate().getEncoded(), StandardOpenOption.CREATE_NEW);
            }
            Files.write(pub, pair.getPublic().getEncoded(), StandardOpenOption.CREATE_NEW);
            System.out.println("Created signing keys. Keep the private key outside the repository.");
        } else if (args.length == 5 && "sign".equals(args[0])) {
            PrivateKey key = KeyFactory.getInstance("Ed25519").generatePrivate(
                    new PKCS8EncodedKeySpec(Files.readAllBytes(Path.of(args[1]))));
            byte[] manifest = sign(key, args[2], Path.of(args[3]));
            Files.write(Path.of(args[4]), manifest, StandardOpenOption.CREATE_NEW);
            System.out.println("Signed and verified CrystalOreo " + args[2] + ".");
        } else {
            throw new IllegalArgumentException("Use keygen PRIVATE_FILE PUBLIC_FILE or sign PRIVATE_FILE X.Y.Z JAR PROPERTIES");
        }
    }

    static byte[] sign(PrivateKey key, String version, Path jar) throws Exception {
        byte[] data = Updater.readJar(jar);
        PublicKey embedded = Updater.inspect(jar, version);
        var release = new Updater.Release(version, Updater.sha256(data));
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(key);
        signer.update(release.payload());
        byte[] manifest = release.manifest(signer.sign());
        Updater.verify(manifest, embedded);
        return manifest;
    }
}
