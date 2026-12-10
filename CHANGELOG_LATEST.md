The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/) and this project adheres to [Semantic Versioning](http://semver.org/spec/v2.0.0.html).

For the full version history, see [CHANGELOG.md](CHANGELOG.md).

## [Unreleased] - 7.0.0+26.4
### Changed
- Ported the back slot, **X** key, and animated shulker boxes to Minecraft 26.4 on Fabric and NeoForge using Trinkets: Updated.
- The two rendering settings still use `shulkerboxslot-server.toml`. Fabric uses Forge Config API Port; NeoForge uses its built-in config. World-specific overrides now belong in `syncedconfig/`.
### Removed
- The 26.4 port does not include the optional integrations for Reinforced Shulker Boxes / Reinforced Core, Elytra Slot, or Quick Right-Click. Those mods did not have 26.4 builds when this port was made.
