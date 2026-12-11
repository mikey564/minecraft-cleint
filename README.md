# Cosmic Client (Fabric 1.21.11)

## Build
JDK 21, then `gradle wrapper` (once) and `./gradlew build`. Put `build/libs/cosmic-client-1.0.0.jar` in `mods/` with Fabric API.
If a version fails to resolve, copy current ones from https://fabricmc.net/develop/ into `gradle.properties`.

## Use
- **Right Shift** opens the menu (read directly from the keyboard; rebind with the "Menu key" button at the bottom).
- Left-click module = toggle, right-click = expand. In an expanded module: "Bind" row (click, press a key, ESC clears), then settings (left = up/toggle, right = down).
- "HUD Editor" button: click an element to pick it up, click again to drop it.
- Everything saves to `.minecraft/config/cosmic/config.json`.
- Custom skin: 64x64 PNG at `.minecraft/config/cosmic/skin.png`.
- On joining a world you get a chat line "[Cosmic] Loaded". If you don't see it, the mod isn't loading (check mods folder / latest.log).

## Notes
- ESP/finders are drawn as a 2D screen overlay (projected by hand), so they show through walls. They use your FOV setting, so boxes drift a little while sprinting.
- Freecam mining only works within the integrated server's normal reach of your body.

## Build without installing anything (GitHub)
1. Make a free GitHub account, create a new repository, and upload everything in this folder (including the hidden `.github` folder).
2. Open the repo's **Actions** tab, wait for the "build" run to finish (green tick). If it doesn't start, click "build" > "Run workflow".
3. Open the finished run, download **cosmic-client-jar** under Artifacts, unzip it.
4. Use the jar that does NOT end in `-sources.jar` or `-dev.jar`.
