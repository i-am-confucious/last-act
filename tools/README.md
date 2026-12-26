# OreoCraft release tools

Run these commands from the repository root with JDK 21. Keep the tools and compiled test classes out of the mod.

## Offline checks

```sh
javac -d build/update-tools src/main/java/dev/lastact/update/Updater.java tools/ReleaseTool.java tools/UpdateTests.java
java -cp build/update-tools dev.lastact.update.UpdateTests
```

The tests use temporary keys and files. They verify upgrade and rollback rules, signatures, file checksums, game and mod versions, backup integrity, and preservation of settings. They run the helper from a backup in an isolated class loader. They do not contact GitHub, start another JVM, or use the installed game.

## Initial key setup

Skip this step if `src/main/resources/lastact.pub` already exists. The original private key must sign all updates for existing installations. Keep it outside the repository in a private directory with a secure backup. Replace `PRIVATE_KEY_PATH` in the commands with its actual path.

```sh
java -cp build/update-tools dev.lastact.update.ReleaseTool keygen PRIVATE_KEY_PATH src/main/resources/lastact.pub
```

The tool writes an Ed25519 private key in PKCS#8 DER and its matching public key in X.509 DER. Commit only the public key.

## Publish an update

1. Increase the stable `X.Y.Z` version in the built mod metadata. Build the final Minecraft 1.21.11 JAR with the original public key inside.
2. Sign the exact JAR to be published. Replace the example version and paths as needed. The command checks the embedded public key and mod metadata, then creates a new manifest. It will refuse to overwrite an existing file.

```sh
java -cp build/update-tools dev.lastact.update.ReleaseTool sign PRIVATE_KEY_PATH 1.0.1 last-act-1.21.11.jar last-act-1.21.11.properties
```

3. Attach both files under those exact names to the same GitHub release in `i-am-confucious/last-act`. Include the identical `OreoCraft-1.21.11.jar` for manual installations and `CrystalOreo-1.21.11.jar` for the old download link. Use the matching tag, such as `v1.0.1`, and mark the release as latest. Preserve the original update filenames and Fabric ID `lastact` for existing installations.

## How installation works

When enabled, the mod checks the latest GitHub release over HTTPS at launch, on request and when the game regains focus after an hour or more in the background. It verifies the signed version, game version and SHA-256 digest before queuing an update. On normal shutdown, it saves the existing mod beside the JAR as `<filename>.<version>.bak`. A single local Java process runs from that backup and waits for Minecraft to exit. It verifies both copies of the old JAR, the signature and the downloaded JAR, then replaces the installed mod with one atomic file move. It leaves settings alone. A failed verification or unavailable atomic move leaves the installed mod in place.

To restore a backup, close the game, move the current mod outside the mods folder, and rename the desired backup to the original JAR name. Turn off automatic updates before launching again if you want to keep the older version.
