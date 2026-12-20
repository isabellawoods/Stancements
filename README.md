<div align="center">
  <img src="assets/banner_1170x500.png" alt="A banner with Stancements' wide logo. Background screenshot taken in the Mellomedley [1.21.1] instance."/>

*For NeoForge 26.1.2*

<!-- Copied from Ender IO / https://github.com/othneildrew/Best-README-Template -->

<p>
    Adds many miscellaneous but relatively useful features for <i>Minecraft</i>
    <br />
    <br />
    <a href="https://github.com/isabellawoods/Stancements/issues/new">Report Bug</a>
    &middot;
    <a href="https://github.com/isabellawoods/Informational-Mod-Features/tree/main/Stancements/Docs">Documentation</a>
    &middot;
    <a href="https://github.com/isabellawoods/Informational-Mod-Features/tree/main/Stancements/Changelogs">Changelogs</a>
  </p>
</div>

Many features from this mod were, are and will be taken from my other mods, since I plan to merge all "slightly useful but not random" features to reduce clutter and increase maintainability.

### Music recorder
<div align="center">
  <img src="assets/readme_music_recorder.png" alt="A music recorder block recording a disc from an adjacent jukebox. Note particles are being emitted from both blocks." width="250"/>
</div>

A block that allows you to record music playing for you with **Vinyl Discs** (with limited mod support).

You can also create copies of existing music discs by placing the recorder besides a Jukebox and playing the disc, although ambient music takes priority. Jukebox Upgrades from *Sophisticated Backpacks/Storage* also work for this.

### Crop pots
<div align="center">
  <img src="assets/readme_crop_pots.png" alt="Two crop pots on top of decorated pots. One has Nether wart and the other has beetroots." width="250"/>
</div>

A small terracotta pot that can grow most vanilla crops. Crops are harvested by right-clicking, but **hopping crop pots** will do this automatically when grown.

If placed on top of a chest (or any other container), the drops will instead be placed inside it if possible.

### Tagging rails and tags
<div align="center">
  <img src="assets/readme_tagging_rails.png" alt="A purple tagging rail in the middle of a minecart track. Near it is a purple tag item." width="250"/>
</div>

**Tagging rails** are a detector rail variant that only triggers when a minecart has a tag of the same color as it, or if the minecart has no tags. **Tags** can be placed on minecarts by right-clicking or by dispenser, and are removed using shears.

*(tags don't render on minecarts because i'm lazy and never added it, it only shows up on Jade)*

## Original mods
This is a list of the mods I've pulled ideas from, including some that I might add in the future:
- ***Melony Additions***: Some blocks, like the missing blocks and *Classic* wool colors will be added with more features;
- ***Melony Lib***: Various feature backports and tags (still need to set a boundary between features for this mod and ***Stackports***);
- ***Decorativelary***: Some blocks, and the pre-existing shelves;
- [***My Other Stuff (Others)***](https://github.com/isabellawoods/My-Other-Stuff): Many random but cool-looking blocks (I really like the new textures I made, and don't want them to go to waste);
- ***JTW Labs***: The crop pots, as that's basically the only feature from that mod;
- [***Revaried***](https://github.com/isabellawoods/Revaried): Many small additions that are worth porting to modern versions, although some do require a bit of reworking.

## Using debugging flags
*Stancements* adds **debugging flags** for testing new content during development. These flags can be enabled by adding them to the "VM options" field on the default "Application" run configurations.

This mod currently adds **1** flag:
- `-Dstdebug.logging`:
  - Enables debug logs for when the [vinyl modifier](https://github.com/isabellawoods/Informational-Mod-Features/blob/main/Stancements/Docs/Vinyl%20Modifier.md) pipeline runs. These will be logged under `VinylModifier/namespace:modifier_id`:
    - available strategies: *\[strategies]*, current: *\[current strategy]*
    - acts on *\[track]*? true/false
    - modifies copies: *\[modifies copies]*; copying song: *\[copying song]*
  - It also controls whether [album definitions](https://github.com/isabellawoods/Informational-Mod-Features/blob/main/Stancements/Docs/Album.md) print their track listing to the logs.
