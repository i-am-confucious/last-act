package dev.lastact.update;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.jar.*;

import static java.nio.charset.StandardCharsets.US_ASCII;

/** No network, subprocesses, Minecraft installation or permanent key pair required. */
public final class UpdateTests {
    @FunctionalInterface
    interface Attempt { void run() throws Exception; }

    private static int passed;

    private static void expect(boolean value) {
        if (!value) throw new AssertionError("Check " + (passed + 1) + " failed");
        passed++;
    }

    private static void reject(Attempt operation) throws Exception {
        try {
            operation.run();
        } catch (IOException | GeneralSecurityException | IllegalArgumentException expected) {
            passed++;
            return;
        }
        throw new AssertionError("Check " + (passed + 1) + " accepted an invalid update");
    }

    private static void jar(Path file, String version, PublicKey key) throws IOException {
        try (var output = new JarOutputStream(Files.newOutputStream(file))) {
            output.putNextEntry(new JarEntry("fabric.mod.json"));
            output.write(("""
                    {"id":"lastact", "version":"%s", "depends":{"minecraft":"1.21.11"}}
                    """).formatted(version).getBytes(US_ASCII));
            output.putNextEntry(new JarEntry("lastact.pub"));
            output.write(key.getEncoded());
            for (String cls : List.of("Updater", "Updater$Release", "Updater$Phase", "Updater$Notice")) {
                String path = "dev/lastact/update/" + cls + ".class";
                output.putNextEntry(new JarEntry(path));
                try (var code = Updater.class.getResourceAsStream("/" + path)) {
                    Objects.requireNonNull(code).transferTo(output);
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory(Path.of(".").toAbsolutePath().normalize(), ".lastact-tests-");
        try {
            runTests(dir);
            System.out.println("CrystalOreo updater passed " + passed + " checks.");
        } finally {
            try (var entries = Files.list(dir)) {
                for (Path file : entries.toList()) Files.deleteIfExists(file);
            }
            Files.delete(dir);
        }
    }

    private static void runTests(Path dir) throws Exception {
        expect(Updater.newer("1.10.0", "1.9.9"));
        expect(!Updater.newer("1.0.0", "1.0.0"));
        expect(!Updater.newer("1.9.9", "2.0.0"));
        for (String bad : List.of("1.0.0-beta", "1.00.1", "99999999999.0.0", "../bad", "1.0"))
            reject(() -> Updater.newer(bad, "1.0.0"));
        String prefix = "/i-am-confucious/last-act/releases/download/";
        String asset = "last-act-1.21.11.jar";
        expect(Updater.releaseTag(prefix + "v1.0.5/" + asset, asset).equals("1.0.5"));
        reject(() -> Updater.releaseTag(prefix + "v1.0.5/" + asset, "other.jar"));
        reject(() -> Updater.releaseTag(prefix + "../v1.0.5/" + asset, asset));
        reject(() -> Updater.releaseTag("/other/repo/releases/download/v1.0.5/" + asset, asset));

        var generator = KeyPairGenerator.getInstance("Ed25519");
        var pair = generator.generateKeyPair();
        var other = generator.generateKeyPair();
        Path target = dir.resolve("Last Act.jar");
        Path backup = dir.resolve("Last Act.jar.1.0.0.bak");
        Path next = dir.resolve("updated.jar");
        Path pending = Files.createTempFile(dir, ".lastact-", ".tmp");
        Path config = Files.writeString(dir.resolve("lastact.json"), "my settings");
        jar(target, "1.0.0", pair.getPublic());
        jar(next, "1.1.0", pair.getPublic());
        byte[] original = Files.readAllBytes(target);
        byte[] candidate = Files.readAllBytes(next);
        String digest = Updater.sha256(original);
        byte[] manifest = ReleaseTool.sign(pair.getPrivate(), "1.1.0", next);
        String text = new String(manifest, US_ASCII);
        expect(Updater.verify(manifest, pair.getPublic()).version().equals("1.1.0"));
        reject(() -> Updater.verify(manifest, other.getPublic()));
        reject(() -> Updater.verify(text.replace("1.1.0", "1.2.0").getBytes(US_ASCII), pair.getPublic()));
        reject(() -> Updater.verify(text.replace("1.21.11", "1.21.10").getBytes(US_ASCII), pair.getPublic()));
        reject(() -> Updater.verify((text + "unknown=value\n").getBytes(US_ASCII), pair.getPublic()));
        reject(() -> Updater.verify(new byte[2049], pair.getPublic()));
        reject(() -> ReleaseTool.sign(other.getPrivate(), "1.1.0", next));
        reject(() -> ReleaseTool.sign(pair.getPrivate(), "2.0.0", next));

        Attempt install = () -> Updater.install(target, "1.0.0", digest, manifest, pending);
        Files.write(pending, candidate);
        reject(install); // missing backup
        Files.write(backup, candidate);
        reject(install); // incorrect backup
        Files.write(backup, original);
        Files.write(pending, new byte[] {1}, StandardOpenOption.APPEND);
        reject(install); // payload changed after validation
        Files.write(pending, candidate);
        Files.write(target, candidate);
        reject(install); // another mod manager changed the mod
        Files.write(target, original);
        byte[] same = ReleaseTool.sign(pair.getPrivate(), "1.0.0", target);
        Files.write(pending, original);
        reject(() -> Updater.install(target, "1.0.0", digest, same, pending));

        // Reject even correctly signed bytes if build metadata does not match the manifest.
        for (String version : List.of("0.9.0", "1.2.0", "1.3.0")) {
            jar(pending, version, version.equals("1.3.0") ? other.getPublic() : pair.getPublic());
            var bad = new Updater.Release(version.equals("1.2.0") ? "1.2.1" : version,
                    Updater.sha256(Files.readAllBytes(pending)));
            var signer = Signature.getInstance("Ed25519");
            signer.initSign(pair.getPrivate());
            signer.update(bad.payload());
            byte[] signed = bad.manifest(signer.sign());
            reject(() -> Updater.install(target, "1.0.0", digest, signed, pending));
        }
        expect(Arrays.equals(original, Files.readAllBytes(target)));

        // Run the actual one-shot helper from its .bak with no mod loader on the classpath.
        Files.write(pending, candidate, LinkOption.NOFOLLOW_LINKS, StandardOpenOption.TRUNCATE_EXISTING);
        try (var loader = new URLClassLoader(new URL[] {backup.toUri().toURL()}, ClassLoader.getPlatformClassLoader())) {
            Class<?> helper = loader.loadClass("dev.lastact.update.Updater");
            var arguments = new String[] {"2147483647", target.toString(), "1.0.0", digest,
                    Base64.getEncoder().encodeToString(manifest), pending.toString()};
            helper.getMethod("main", String[].class).invoke(null, (Object) arguments);
        }
        expect(Arrays.equals(candidate, Files.readAllBytes(target)));
        expect(Arrays.equals(original, Files.readAllBytes(backup)));
        expect(Files.readString(config).equals("my settings"));
        expect(!Files.exists(pending));
    }
}
