# GiantVR 1.0.0 — Minecraft Forge 1.20.1 + Vivecraft

GiantVR is a Forge add-on for Vivecraft. Vivecraft supplies SteamVR/OpenVR integration, headset/controller tracking, and stick locomotion. GiantVR reads Vivecraft's server-known tracking pose and changes the third-person player model.

## Target setup

- Minecraft Java Edition 1.20.1
- Minecraft Forge 47.2.0
- Java 17
- Vivecraft Forge 1.20.1, release 1.3.8
- SteamVR installed and configured by Vivecraft

## Features in the source

- Reads Vivecraft's head and dominant/non-dominant controller poses through the public VRAPI.
- Uses world-space positions and yaw/pitch/roll from Vivecraft (angles are radians).
- Correctly maps hands in left-handed and right-handed controller modes.
- Third-person avatar shows head and both arms; torso, legs, and clothing overlays are hidden.
- Head and arms are scaled 10x visually.
- Restores player model part state after rendering so ordinary players are unaffected.
- Uses Vivecraft's own stick movement and turning; GiantVR does not replace controller input.

## Build the mod

Requirements: JDK 17 and Gradle 8.x (ForgeGradle 6).

Windows:
1. Install JDK 17 and Gradle 8.x.
2. Open this folder in a terminal.
3. Run `build.bat`.
4. The compiled mod will be in `build/libs/giantvr-1.0.0.jar`.

Linux/macOS:
1. Install JDK 17 and Gradle 8.x.
2. Run `./build.sh`.
3. The compiled mod will be in `build/libs/giantvr-1.0.0.jar`.

The first build downloads ForgeGradle, Forge, and Vivecraft from their Maven repositories, so internet access is required.

## Install

1. Install the matching Forge 1.20.1 profile.
2. Install Vivecraft Forge 1.20.1-1.3.8 on the client and on the server if using multiplayer.
3. Copy `giantvr-1.0.0.jar` into the `mods` folder.
4. Launch the Forge + Vivecraft profile with SteamVR running.
5. In Vivecraft settings, set the left stick to smooth movement and the right stick to smooth/snap turning as desired.

For multiplayer, every client that should render the tracked avatar needs GiantVR. The server needs Vivecraft so it can receive and expose players' VR poses. A player without Vivecraft remains a normal Minecraft player.

## Scope and known constraints

- The 10x scale is visual only. It does not enlarge collision, reach, camera position, or server hitbox.
- In first-person VR, Vivecraft renders the local controller hands. The head-and-arms avatar is the third-person representation visible to other players and in third-person views.
- This project has not been compiled or run inside Minecraft in this execution environment. A live Forge/Vivecraft smoke test is still required before calling the binary release production-verified.
- Mods that replace or heavily alter the vanilla player renderer may need compatibility patches.
