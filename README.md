<h1 align="center">OreoCraft</h1>

<p align="center">
  <img src="images/oreo-burst.gif" width="540" alt="Oreo Burst — the defeated player bursts into 56 spinning sandwich cookies">
</p>

<p align="center">
  <strong><a href="https://github.com/i-am-confucious/last-act/releases/latest/download/OreoCraft-1.21.11.jar">Download OreoCraft for Java 1.21.11</a></strong>
  · <a href="https://github.com/i-am-confucious/last-act/releases/latest">Release notes</a>
  · <a href="images/anchors.png">Anchor skins</a>
  · <a href="images/gallery.png">All 26 effects</a>
</p>

OreoCraft plays a 3D finisher when you defeat an opponent or die yourself. Opponents become glowing figures. Your own animation uses your current skin. Only you see and hear the effects. The mod runs on the client, sends no gameplay packets and requires no server installation.

## Choose a Respawn Anchor skin

Press **K → Anchor skins** and click a block to apply it. The selection is saved automatically. Use **0–4** to preview each charge level. Four small marks on the sides show the actual charge in game.

The skin changes how all Respawn Anchors look on your client, including the ones in your hand and hotbar. Choose **Original** to restore your current resource pack. This is the default. Custom models that replace the standard anchor textures may keep their own appearance.

![Black Ice, Verdigris, Kintsugi, Sakura, Moonstone and Cookies & Cream with zero to four charges](images/anchors.png)

## Watch your own finisher

**K → My death** is on by default. When the death screen opens, the camera pulls back, the red tint fades and your character plays a finisher beside the respawn controls. **Respawn** works at the usual time and cuts the animation short. **Ctrl + K** also stops it.

To burst into cookies, select **Oreo Burst** and switch **Shuffle** to **Pinned**. In Shuffle, your deaths use the same checked effects as your kills, with a separate shuffle order. **My death** works even with **Focus** or **Kills** off. A totem save or an instant respawn without the normal death screen skips the scene.

## Switch off during a fight

Press **Ctrl + K** to turn OreoCraft off immediately. Press it again to restore your settings. You can also press **K** and click **Mod: On** or **Turn mod on**. The switch stays where you left it after restarting Minecraft.

Off stops active finishers and their sounds, restores the normal camera, crosshair, anchor textures and crystal size, and hides update notices. New checks wait until you turn it back on. An update already in progress can finish and install on exit. For a startup conflict, close Minecraft and move the JAR out of `mods`. Fabric still loads the mod when the switch is off.

## Choose a rotation

Press **K → Edit rotation → Clear**, check the finishers you want, then press **Save**. The page arrows show more choices on smaller screens. Saving switches the mode to **Shuffle**. Each checked scene plays once per cycle. Use **Select all** to include every finisher, or choose **Cancel** to discard your changes. You can select just one.

**Oreo Burst** is effect 26. Press **K → Oreo Burst → Preview** to watch the player break into 56 tiny spinning sandwich cookies. [Preview ten more finishers](images/preview.gif).

## Updating OreoCraft, CrystalOreo or Last Act

Leave your existing JAR in place. With updates enabled, launch Minecraft online or press **K → Check now** if available. An arrow on older versions shows the available update. Wait for **Installs on exit** or **Restart for 1.4.0**, quit Minecraft completely, wait a few seconds and reopen it. Look for **OreoCraft 1.4.0** in the K menu. Your original file name, selected effects and settings are preserved.

For a manual upgrade, close the game and **replace** the old JAR with OreoCraft. Keep only one copy. The JARs with older names keep update and download links working. All contain identical code.

## Install once

1. Close Minecraft. Use a **Fabric** profile for **Minecraft Java 1.21.11** with Fabric Loader 0.18.0 or newer. This mod works without Fabric API.
2. Download [OreoCraft-1.21.11.jar](https://github.com/i-am-confucious/last-act/releases/latest/download/OreoCraft-1.21.11.jar). Keep the file intact. The release's `.properties` file is for the updater.
3. Open that profile’s game folder and put the JAR in its `mods` folder. Create the folder if needed. With the default Windows launcher, press **Win + R**, enter `%appdata%\.minecraft` and open `mods`. With a separate instance, use the launcher's **Open folder** action for that instance.
4. Start that Fabric profile. Enter a world, look toward open space and press **Shift + K**. A flying saucer should appear. Press it again to see the next animation.

If the profile needs Fabric, see the [official installer](https://fabricmc.net/use/installer/) and [Fabric's installation guide](https://docs.fabricmc.net/players/installing-mods). Check the server's rules on cosmetic mods before playing.

## Controls

| Control | Action |
| --- | --- |
| **K** | Open the effect menu while in a world. |
| **Ctrl + K** | Turn the entire mod off or back on while playing. |
| **Anchor skins** | Pick one of six client-side Respawn Anchor textures or restore Original. The preview buttons change only the gallery. |
| **Shift + K** | Preview each of the 26 finishers, including those outside your rotation. |
| **Effect name** then **Preview** | Close the menu and play that scene in front of the camera. |
| **Shuffle / Pinned** | Shuffle the checked scenes without repeats, or pin one finisher without losing your custom list. |
| **Focus** | Center the camera on kills and previews, pull back and darken the background before playback. |
| **My death** | Toggle the camera and animation on your own death screen. |
| **Duration** | Set the animation length from 100% to 200%. The default is 130% of the original duration. |
| **Crystals** | Change the visible size of floating End Crystals from 25% to 200%. Default is 100%. This affects all placed crystals on your client. Their bases, beams and hitboxes stay unchanged. |
| **Reset** | Restore both sliders to their defaults. |
| **Kills** | Toggle finishers for defeated opponents. Previews and My death still work. |
| **FX** | Use smaller effects for close fights or return to full size. |
| **Sound** | Toggle the local start and impact sounds. They use the Players volume slider. |
| **Check now** | With Updates on, check GitHub immediately. This button is disabled during a check or when an update is already queued. |
| **Updates** | Check at launch and after Minecraft regains focus following at least an hour in the background. An update already queued still installs on exit. |

Focus frames the scene over 0.42 seconds. Your character's aim stays unchanged, so the crosshair hides while the camera moves. Turn the mouse, press attack or use, or open a screen to release the camera early. The scene keeps playing. A wall can limit camera travel. Leave Focus off if you prefer an uninterrupted view during PvP.

The menu saves your settings on close. If K conflicts with another mod, change `menuKey` in `config/lastact.properties` while the game is closed. Use a [GLFW key code](https://www.glfw.org/docs/latest/group__keys.html). K is 75. The Ctrl and Shift shortcuts follow the new key.

## Test a kill

Try a direct hit and a crystal kill in a duel. A totem save should play no finisher. Only one scene should play for the kill. Test in a place with space around the opponent. Solid blocks can hide the effect.

The mod checks for another player's death event and matches it to structured server kill credit. If credit is unavailable, it checks whether the server attributed the most recent damage to you within 0.6 seconds. Kill tracking ignores mobs and invisible targets. It clears a pending hit on a totem save. Custom death systems, rapid intervening hits and servers that strip attribution can cause missed or mistaken effects. A client cannot guarantee the final kill credit on every server.

If previews work but a kill doesn't, note the server mode, whether a totem popped, whether it was a crystal or a direct hit, and what the death message said with names removed. For a startup problem, record the Fabric Loader version and the relevant OreoCraft error lines from `logs/latest.log`. Avoid posting whole logs or personal information.

## Updates

Automatic checks are on by default. The mod requests the latest release manifest from GitHub at launch and once when you return after at least an hour in the background. It does not poll during active play. It sends no player names, chat, server list, or gameplay data. GitHub receives the ordinary web request. A newer matching release must pass Ed25519 signature and SHA-256 checks. A small upper-left indicator shows the update status and shrinks after eight seconds. The K menu keeps the details available.

On normal exit a local Java helper waits for the game to close, verifies the download again and replaces only this JAR. The previous version remains beside it with a `.bak` extension. Settings stay in `config/lastact.properties`. An offline or failed check leaves the mod in place. See [release and rollback instructions](tools/README.md).

## Gallery

![All 26 finishers, from Tractor Beam to Oreo Burst](images/gallery.png)

The previews use the mod's scene geometry on a neutral stage. In Minecraft the effects appear in the world, with the game’s camera and terrain.

## Build and test

Use JDK 21 on PATH, Python 3.10 or newer and a local copy of Java Edition 1.21.11 launched once with the official launcher.

```sh
python build.py --test
```

The script fetches pinned Fabric tools, checks their hashes, maps the local client for compilation and builds `build/OreoCraft-1.21.11.jar` in Fabric's intermediary namespace. Use `--minecraft PATH` to choose another game directory, or add `--gallery` to render the previews. The JAR contains no game classes or assets.

The tests check anchor textures and charge previews, filtering borders, the master switch, saved settings, camera timing and collisions, death-screen transitions, standard and slim skin geometry, kill attribution, shuffled selection, animation geometry and update verification. A live server test is still needed for each server's kill reporting.

Unofficial community mod. Not affiliated with or approved by Mojang or Microsoft.
