# Quick Utils (Fabric 1.20.1, client-side)

Build: install JDK 17 and Gradle 8.6+, then in this folder run:

    gradle wrapper --gradle-version 8.6
    ./gradlew build        (Windows: gradlew.bat build)

The mod jar is in build/libs/quickutils-1.0.0.jar (not the -sources jar).
Put it in .minecraft/mods with Fabric Loader 0.15+ and Fabric API 0.92.2+1.20.1.

Keys (change in Controls > Quick Utils):
B fullbright | Z hold zoom | V auto sprint | H info HUD | J health indicators | Mouse Tweaks: unbound toggle

Mouse Tweaks-style: scroll up over a slot = move 1 item to the other inventory,
scroll down = pull 1 matching item in; hold Shift + drag over slots = quick-move each one.
