# Last Act

**[Download the JAR for Minecraft Java 1.21.11](https://github.com/i-am-confucious/last-act/releases/latest/download/last-act-1.21.11.jar)** · [Release notes](https://github.com/i-am-confucious/last-act/releases/latest) · [All 15 effects](images/gallery.png)

Last Act plays a short 3D animation where a player you killed dies. A glowing stand-in takes their place. Only you see and hear it. The mod runs on the client, sends no gameplay packets and requires no server installation.

![Preview render of Tractor Beam, Last Train, Duck and Cover, Final Judgement, Leviathan and Final Countdown](images/preview.gif)

## Install once

1. Close Minecraft. Use a **Fabric** profile for **Minecraft Java 1.21.11** with Fabric Loader 0.18.0 or newer. This mod works without Fabric API.
2. Download [last-act-1.21.11.jar](https://github.com/i-am-confucious/last-act/releases/latest/download/last-act-1.21.11.jar). Keep the file intact. The release's `.properties` file is for the updater.
3. Open that profile’s game folder and put the JAR in its `mods` folder. Create the folder if needed. With the default Windows launcher, press **Win + R**, enter `%appdata%\.minecraft` and open `mods`. With a separate instance, use the launcher's **Open folder** action for that instance.
4. Start that Fabric profile. Enter a world, look toward open space and press **Shift + K**. A flying saucer should appear. Press it again to see the next animation.

If the profile needs Fabric, see the [official installer](https://fabricmc.net/use/installer/) and [Fabric's installation guide](https://docs.fabricmc.net/players/installing-mods). Check the server's rules on cosmetic mods before playing.

## Controls

| Control | Action |
| --- | --- |
| **K** | Open the effect menu while in a world. |
| **Shift + K** | Play the next preview without changing the selection. |
| **Effect name** then **Preview** | Close the menu and play that scene in front of the camera. |
| **Mode** | Shuffle all 15 without repeats, or pin the selected effect to every kill. |
| **Kills** | Enable or disable automatic playback. Previews still work. |
| **Size** | Use smaller effects for close fights or return to full size. |
| **Sound** | Toggle the local start and impact sounds. They use the Players volume slider. |
| **Updates** | Change automatic update checks starting with the next launch. |

The menu saves changes immediately. If K conflicts with another mod, change `menuKey` in `config/lastact.properties` while the game is closed. Use a [GLFW key code](https://www.glfw.org/docs/latest/group__keys.html). K is 75.

## Test a kill

Try a direct hit and a crystal kill in a duel. A totem save should play no finisher. Only one scene should play for the kill. Test in a place with space around the opponent. Solid blocks can hide the effect.

The mod checks for another player's death event and matches it to structured server kill credit. If credit is unavailable, it checks whether the server attributed the most recent damage to you within 0.6 seconds. It ignores mobs, your own death and invisible targets. It clears a pending hit on a totem save. Custom death systems, rapid intervening hits and servers that strip attribution can cause missed or mistaken effects. A client cannot guarantee the final kill credit on every server.

If previews work but a kill doesn't, note the server mode, whether a totem popped, whether it was a crystal or a direct hit, and what the death message said with names removed. For a startup problem, record the Fabric Loader version and the relevant Last Act error lines from `logs/latest.log`. Avoid posting whole logs or personal information.

## Updates

Automatic checks are on by default. Once per launch the mod requests this project's latest release manifest from GitHub. It sends no player names, chat, server list, or gameplay data. GitHub receives the ordinary web request. A newer matching release must pass Ed25519 signature and SHA-256 checks. The menu shows the result.

On normal exit a local Java helper waits for the game to close, verifies the download again and replaces only this JAR. The previous version remains beside it with a `.bak` extension. Settings stay in `config/lastact.properties`. An offline or failed check leaves the mod in place. See [release and rollback instructions](tools/README.md).

## Gallery

![All fifteen finishers, from Tractor Beam to Final Countdown](images/gallery.png)

The previews use the mod's scene geometry on a neutral stage. In Minecraft the effects appear in the world, with the game’s camera and terrain.

## Build and test

Use JDK 21 on PATH, Python 3.10 or newer and a local copy of Java Edition 1.21.11 launched once with the official launcher.

```sh
python build.py --test
```

The script fetches pinned Fabric tools, checks their hashes, maps the local client for compilation and builds `build/last-act-1.21.11.jar` in Fabric's intermediary namespace. Use `--minecraft PATH` to choose another game directory, or add `--gallery` to render the previews. The JAR contains no game classes or assets.

The tests check kill attribution, shuffled selection, animation geometry and update verification. A live server test is still needed for each server's kill reporting.

Unofficial community mod. Not affiliated with or approved by Mojang or Microsoft.
