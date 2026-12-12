# GiantVR — Minecraft Forge 1.20.1 + Vivecraft

GiantVR is a Forge add-on for Vivecraft. Vivecraft supplies SteamVR integration, headset/controller tracking, and stick locomotion. GiantVR reads Vivecraft's server-known tracking pose and changes the third-person avatar.

## Target setup

- Minecraft Java Edition 1.20.1
- Minecraft Forge 47.2.0
- Java 17
- Vivecraft Forge 1.20.1
- SteamVR and Meta Quest Touch controllers

## Current avatar implementation

- The third-person VR avatar keeps the tracked head.
- The torso, legs, vanilla clothing overlays, and full-length arms are hidden.
- The two vanilla arm meshes are currently compressed into short palm-like shapes and positioned/oriented at the Vivecraft controller poses.
- Player skin texture is retained on the head and palm-like meshes.
- The normal player model state is restored after rendering.
- Vivecraft continues to provide headset/controller tracking and stick locomotion.

The compact palms are an initial visual implementation, not a finished articulated hand model. Finger animation, controller trigger/grip state mapping, grabbing, throwing, punching, block breaking, and the character-size system are not implemented yet.

## Build

Requirements: JDK 17 and Gradle 8.x (ForgeGradle 6).

Windows: run `build.bat` from this folder.

Linux/macOS: run `./build.sh` from this folder.

The compiled mod is in `build/libs/giantvr-1.0.0.jar`.

## Install

1. Install Minecraft Forge 1.20.1 / Forge 47.2.0.
2. Install a matching Vivecraft Forge 1.20.1 build on the client and, for multiplayer VR pose sharing, on the server.
3. Put `giantvr-1.0.0.jar` in the `mods` folder.
4. Launch the Forge + Vivecraft profile with SteamVR running.

For multiplayer, clients need GiantVR to render this custom avatar. The server needs Vivecraft to receive and expose VR poses. A live Quest 3 / SteamVR gameplay test is still required; a successful CI build alone does not verify in-game appearance or tracking.
