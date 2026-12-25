Quark 4.1-491

Your gift this year is a Quark update.

# Fixes
- Fixed #5626: Non-wood Chests missing #minecraft:guarded_by_piglins tag
- Hopefully fixed #5724: Neoforge 1.21.1 Quark hardcoded enchantment refference breaks Ascended Arcana
- Fixed #5728: CompressedBlocksModule.burnsForever doesn't do anything
- Corundum JEI hints no longer show if the module is disabled.
# Changes
- New textures by Sully!
  - Shingles
  - Ancient Sapling
  - Jasper set
  - Industrial Palette
  - Dirty Glass block
  - Grate
  - Iron Rod
  - Ancient Tome
  - Bottled Cloud
  - Dirty Glass Shard
  - Pickarangs
  - Dragon Scale
  - Totem of Holding
  - Endermosh disc
  - Soul Bead
- Hoe Harvesting and Simple Harvest modules now disable themselves if the RightClickHarvest mod is installed
- Big Stone Clusters module's generated hints option from the last update has been further improved, so that block-specific information is prefixed to the hint before the list of biomes it generates in. In practice this only applies to Myalite's flavor text about its color being dependent on world position.
- Fixed Ancient Tomes and Pickarang modules crashing if Efficiency is not an enchantment (in case it gets disabled by a datapack). 
  - There's more instances of this problem for other enchantments across Quark, as a lot of our code generally assumes all vanilla enchantments exist because it predates data-driven enchantments. Let us know if you run into them.
- Ender Watcher no longer creates a new "virtual" enderman every tick even if no players are in range (performance improvement)
- It's now easier for other mods to add their own blocks to Greener Grass module (`GreenerGrassModule.registerGreenerColor` is now `public`) 
# Additions
- Pat The Dogs module now has minimum and maximum allowed distance options (disabled by default)
- Trumpet Saplings now have generated JEI hints for what biomes their tree can generate in, just like Big Stone Clusters' stones (can be disabled).
- EveryCompat textures for Pale Oak and Poplar sets by Sully