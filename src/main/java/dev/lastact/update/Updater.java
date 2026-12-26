package dev.lastact.update;

import javax.net.ssl.HttpsURLConnection;
import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.jar.JarFile;
import java.util.regex.Pattern;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.LinkOption.NOFOLLOW_LINKS;

/** The updater and its exit helper deliberately have no Minecraft or loader dependencies. */
public final class Updater {
    private static final String GAME = "1.21.11";
    private static final String REPO = "/i-am-confucious/last-act/releases/";
    private static final String ASSET = "last-act-" + GAME;
    private static final int MAX_JAR = 8 * 1024 * 1024;
    private static final AtomicBoolean ACTIVE = new AtomicBoolean();

    private Updater() {}

    public static boolean busyOrQueued(){return ACTIVE.get();}

    /** Checks never overlap. Once an upgrade is queued this process never schedules another. */
    public static void start(Path jar, String currentVersion, Consumer<String> status) {
        start(jar,currentVersion,status,notice->{});
    }

    public enum Phase { DOWNLOADING, READY, RETRY }
    public record Notice(String version, Phase phase) {}

    public static void start(Path jar, String currentVersion, Consumer<String> status, Consumer<Notice> notify) {
        if (!ACTIVE.compareAndSet(false, true)) return;
        Thread.ofPlatform().daemon().name("CrystalOreo update check").start(() -> {
            String available=null;
            boolean queued=false;
            try {
                Path target = jar.toAbsolutePath().normalize();
                String installed = sha256(readJar(target));
                PublicKey key = inspect(target, currentVersion);
                byte[] manifest = download(".properties", 2048, null);
                Release release = verify(manifest, key);
                if (!newer(release.version(), currentVersion)) {
                    status.accept("CrystalOreo is up to date.");
                    return;
                }
                available=release.version();
                notify.accept(new Notice(available,Phase.DOWNLOADING));
                byte[] candidate = download(".jar", MAX_JAR, release.version());
                check(sha256(candidate).equals(release.sha256()), "Downloaded JAR checksum mismatch");
                // Hold the verified download in memory. Quitting abruptly leaves no pending installer.
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    try {
                        launch(target, currentVersion, installed, manifest, candidate);
                    } catch (Exception e) {
                        System.err.println("CrystalOreo update skipped. " + e.getMessage());
                    }
                }, "CrystalOreo update on exit"));
                queued=true;
                notify.accept(new Notice(available,Phase.READY));
                status.accept("CrystalOreo " + release.version() + " verified. Installs on exit.");
            } catch (Exception e) {
                if(available!=null)notify.accept(new Notice(available,Phase.RETRY));
                status.accept("CrystalOreo update check skipped. " + e.getMessage());
            } finally {
                if(!queued)ACTIVE.set(false);
            }
        });
    }

    // GitHub redirects the latest asset to its release tag and then to a signed CDN URL.
    // Never take an arbitrary download URL or file name from the release manifest.
    private static byte[] download(String extension, int limit, String expected) throws IOException {
        String name = ASSET + extension;
        URI uri = URI.create("https://github.com" + REPO + "latest/download/" + name);
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(35);
        String tag = null;
        for (int redirects = 0; redirects <= 4; redirects++) {
            check(System.nanoTime() < deadline, "Update timed out");
            check("https".equals(uri.getScheme()) && uri.getRawUserInfo() == null
                    && (uri.getPort() == -1 || uri.getPort() == 443), "Invalid update URL");
            if ("github.com".equals(uri.getHost()) && redirects > 0) {
                tag = releaseTag(uri.getRawPath(), name);
                check(expected == null || tag.equals(expected), "Latest release changed during download");
            } else if (redirects > 0) {
                check("release-assets.githubusercontent.com".equals(uri.getHost())
                        || "objects.githubusercontent.com".equals(uri.getHost()), "Unexpected release host");
            }
            HttpsURLConnection conn = (HttpsURLConnection) uri.toURL().openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(8000);
            conn.setInstanceFollowRedirects(false);
            conn.setUseCaches(false);
            conn.setRequestProperty("User-Agent", "CrystalOreo-Updater");
            try {
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    uri = uri.resolve(conn.getHeaderField("Location"));
                    continue;
                }
                check(code == 200, "GitHub returned HTTP " + code);
                check(conn.getContentLengthLong() <= limit, "Update asset too large");
                try (var input = conn.getInputStream(); var out = new ByteArrayOutputStream()) {
                    byte[] buffer = new byte[8192];
                    for (int n; (n = input.read(buffer)) != -1;) {
                        check(System.nanoTime() < deadline, "Update timed out");
                        check(out.size() + n <= limit, "Update asset too large");
                        out.write(buffer, 0, n);
                    }
                    byte[] bytes = out.toByteArray();
                    if (expected == null && tag != null) {
                        check(new String(bytes, US_ASCII).startsWith("version=" + tag + "\n"), "Release tag mismatch");
                    }
                    return bytes;
                }
            } finally {
                conn.disconnect();
            }
        }
        throw new IOException("Too many redirects");
    }

    static String releaseTag(String path, String name) throws IOException {
        String prefix = REPO + "download/";
        check(path.regionMatches(true, 0, prefix, 0, prefix.length()) && path.endsWith("/" + name)
                && path.lastIndexOf('/') > prefix.length(), "Unexpected release URL");
        String version = path.substring(prefix.length(), path.lastIndexOf('/')).replaceFirst("^v", "");
        versionParts(version);
        return version;
    }

    static int[] versionParts(String version) throws IOException {
        check(version.matches("(?:0|[1-9][0-9]{0,8})(?:\\.(?:0|[1-9][0-9]{0,8})){2}"), "Invalid release version");
        return Arrays.stream(version.split("\\.")).mapToInt(Integer::parseInt).toArray();
    }

    static boolean newer(String next, String current) throws IOException {
        return Arrays.compare(versionParts(next), versionParts(current)) > 0;
    }

    record Release(String version, String sha256) {
        byte[] payload() {
            return ("version=" + version + "\nsha256=" + sha256 + "\nminecraft=" + GAME + "\n").getBytes(US_ASCII);
        }

        byte[] manifest(byte[] signature) {
            return (new String(payload(), US_ASCII) + "signature=" + Base64.getEncoder().encodeToString(signature)
                    + "\n").getBytes(US_ASCII);
        }
    }

    static Release verify(byte[] manifest, PublicKey key) throws GeneralSecurityException, IOException {
        check(manifest.length <= 2048, "Invalid update manifest size");
        Properties values = new Properties();
        values.load(new ByteArrayInputStream(manifest));
        var release = new Release(values.getProperty("version", ""), values.getProperty("sha256", ""));
        versionParts(release.version());
        check(release.sha256().matches("[a-f0-9]{64}"), "Invalid update checksum");
        byte[] signature = Base64.getDecoder().decode(values.getProperty("signature", ""));
        check(Arrays.equals(manifest, release.manifest(signature)), "Wrong game version or invalid update manifest");
        var verifier = Signature.getInstance("Ed25519");
        verifier.initVerify(key);
        verifier.update(release.payload());
        check(verifier.verify(signature), "Invalid release signature");
        return release;
    }

    static String sha256(byte[] data) throws GeneralSecurityException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
    }

    static byte[] readJar(Path path) throws IOException {
        check(path.toString().endsWith(".jar") && Files.isRegularFile(path, NOFOLLOW_LINKS), "Expected a local JAR");
        return readFile(path);
    }

    private static byte[] readFile(Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path, NOFOLLOW_LINKS)) {
            byte[] bytes = in.readNBytes(MAX_JAR + 1);
            check(bytes.length > 0 && bytes.length <= MAX_JAR, "Invalid JAR size");
            return bytes;
        }
    }

    // Check signed build metadata, not just its file name. The old JAR supplies the trust anchor.
    static PublicKey inspect(Path path, String version) throws GeneralSecurityException, IOException {
        versionParts(version);
        try (JarFile jar = new JarFile(path.toFile())) {
            check(jar.getEntry("dev/lastact/update/Updater.class") != null, "Missing CrystalOreo updater");
            String json = new String(entry(jar, "fabric.mod.json", 32768), UTF_8);
            for (var expected : Map.of("id", "lastact", "version", version, "minecraft", GAME).entrySet()) {
                String regex = "\"" + expected.getKey() + "\"\\s*:\\s*\"" + Pattern.quote(expected.getValue()) + "\"";
                check(Pattern.compile(regex).matcher(json).find(), "Wrong mod " + expected.getKey());
            }
            return KeyFactory.getInstance("Ed25519").generatePublic(
                    new X509EncodedKeySpec(entry(jar, "lastact.pub", 128)));
        }
    }

    private static byte[] entry(JarFile jar, String name, int limit) throws IOException {
        var entry = jar.getEntry(name);
        check(entry != null && entry.getSize() > 0 && entry.getSize() <= limit, "Missing or invalid " + name);
        try (var input = jar.getInputStream(entry)) {
            return input.readNBytes(limit);
        }
    }

    private static Path backup(Path target, String version) {
        return target.resolveSibling(target.getFileName() + "." + version + ".bak");
    }

    private static void launch(Path target, String version, String digest, byte[] manifest, byte[] candidate)
            throws Exception {
        byte[] original = readJar(target);
        check(sha256(original).equals(digest), "Installed mod changed");
        Path copy = backup(target, version);
        check(!copy.toString().contains(File.pathSeparator), "Unsupported classpath");
        if (!Files.exists(copy, NOFOLLOW_LINKS)) Files.write(copy, original, StandardOpenOption.CREATE_NEW);
        check(sha256(readFile(copy)).equals(digest), "Backup mismatch");
        Path pending = Files.createTempFile(target.getParent(), ".lastact-", ".tmp");
        try {
            Files.write(pending, candidate, NOFOLLOW_LINKS, StandardOpenOption.TRUNCATE_EXISTING);
            // Only local, already-installed code runs in the helper, never the downloaded JAR.
            String executable = File.separatorChar == '\\' ? "javaw.exe" : "java";
            Path java = Path.of(System.getProperty("java.home"), "bin", executable);
            new ProcessBuilder(java.toString(), "-cp", copy.toString(), Updater.class.getName(),
                    Long.toString(ProcessHandle.current().pid()), target.toString(), version, digest,
                    Base64.getEncoder().encodeToString(manifest), pending.toString()).inheritIO().start();
        } catch (Exception e) {
            Files.deleteIfExists(pending);
            throw e;
        }
    }

    /** One-shot helper. Wait for Minecraft to release Windows file handles before moving the JAR. */
    public static void main(String[] args) throws Exception {
        if (args.length != 6) throw new IllegalArgumentException("Expected an update from CrystalOreo");
        Path target = Path.of(args[1]).toAbsolutePath().normalize();
        Path pending = Path.of(args[5]).toAbsolutePath().normalize();
        check(pending.getParent().equals(target.getParent())
                && pending.getFileName().toString().matches("\\.lastact-[0-9]+\\.tmp"), "Invalid staged path");
        try {
            var parent = ProcessHandle.of(Long.parseLong(args[0]));
            if (parent.isPresent()) parent.get().onExit().get(60, TimeUnit.SECONDS);
            byte[] manifest = Base64.getDecoder().decode(args[4]);
            for (int retry = 0; ; retry++) {
                try {
                    install(target, args[2], args[3], manifest, pending);
                    break;
                } catch (AccessDeniedException busy) {
                    if (retry >= 40) throw busy;
                    Thread.sleep(250);
                }
            }
        } finally {
            Files.deleteIfExists(pending);
        }
    }

    static void install(Path target, String version, String digest, byte[] manifest, Path pending) throws Exception {
        check(sha256(readJar(target)).equals(digest), "Installed mod changed");
        PublicKey key = inspect(target, version);
        check(sha256(readFile(backup(target, version))).equals(digest), "Backup mismatch");
        Release release = verify(manifest, key);
        check(newer(release.version(), version), "Not an upgrade");
        check(sha256(readFile(pending)).equals(release.sha256()), "Staged update checksum mismatch");
        check(key.equals(inspect(pending, release.version())), "Update signing key changed");
        Files.move(pending, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    private static void check(boolean valid, String reason) throws IOException {
        if (!valid) throw new IOException(reason);
    }
}
