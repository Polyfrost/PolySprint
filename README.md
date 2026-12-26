# PolySprint

[![Modrinth downloads](https://img.shields.io/modrinth/dt/i9xRThb3?style=flat&logo=modrinth&label=Modrinth&color=1bd96a)](https://modrinth.com/mod/polysprint)
[![CurseForge downloads](https://img.shields.io/curseforge/dt/1147262?style=flat&logo=curseforge&label=CurseForge&color=f16436)](https://www.curseforge.com/minecraft/mc-mods/polysprint)

PolySprint is a toggle sprint and toggle sneak mod, with a HUD that tells you which state you're in.

- Toggle sprint and sneak with a single press, and keep the toggle after a restart
- Bind separate toggle keys, so the normal keys still work for holding
- Turn off double-tap W sprinting
- Stop sneaking automatically when you start flying
- "Fly Boost" speeds up creative flight while you hold sprint (singleplayer only)
- On modern versions, the toggles stay in sync with the Sprint and Sneak options in Minecraft's Controls menu

![Settings](.github/images/settings.gif)

### HUD

The HUD shows a line like `[Sprinting (toggled)]`, and tells you whether you are holding the key, toggled it, or the game started it for you. It covers flying and riding too. Every text can be changed, and you move and scale it in the OneConfig HUD editor.

![State HUD](.github/images/hud.gif)

![HUD texts](.github/images/hud-texts.gif)

You can use `/polysprint` to open your settings.

## Supported versions

- Minecraft 1.8.9 on Ornithe.
- Minecraft 1.21.1, 1.21.11, and 26.1-26.4 on Fabric.

PolySprint needs [OneConfig](https://modrinth.com/mod/oneconfig) and Fabric Language Kotlin. The Fabric builds also need Fabric API.

## Support

- Report bugs and ask questions on the [Polyfrost Discord](https://discord.gg/polyfrost).
- Check [Polyfrost Status](https://status.polyfrost.org/) if a Polyfrost service is down.

## License

PolySprint is licensed under the [GNU AGPL 3.0 or later](LICENSE).
