# VROnly

VROnly is a server-side Fabric mod that allows only verified VR players to remain connected. The first supported provider is Vivecraft, using Vivecraft's public server API instead of packet sniffing.

## Requirements

- Minecraft `1.21.11`
- Java `17`
- Fabric Loader `0.19.3` or newer
- Fabric API `0.141.4+1.21.11` or newer
- Vivecraft on the server and VR clients

Minecraft `26.2` support is prepared but not the default build target yet because Fabric Loom cannot currently resolve Mojang or Yarn mappings for `26.2`. Older Minecraft support is prepared through `modrinth/version-matrix.md`. Each line needs its matching Minecraft, Fabric API, mappings, and Vivecraft versions because Minecraft server APIs are not binary-compatible across releases.

## Installation

1. Install Fabric Loader on the server.
2. Put Fabric API, Vivecraft, and the VROnly jar into the server `mods` folder.
3. Start the server once to create `config/vronly.json`.
4. Edit the config if needed and run `/vronly reload`.

## Commands

- `/checkvr` shows your VR provider, detection result, and tracked connection status.
- `/checkvr <player>` checks another online player.
- `/vrcheck` is kept as an alias for compatibility.
- `/vronly reload` reloads `config/vronly.json`.
- `/vronly bypass <player> [duration]` grants a temporary or permanent bypass for a player. `duration` accepts values like `inf`, `3h`, `2d 3h`, `10 minutes`, `10 mth`, or `1 yr`.
- `/vronly unbypass <player>` removes a temporary bypass.
- `/vronly help` or `/vronly ?` shows the command list.

## Configuration

```json
{
  "enabled": true,
  "handshakeDelay": 3000,
  "kickMessage": "§cThis server is VR-only!\n\nPlease join using Vivecraft.",
  "allowSpectatorFallback": false,
  "enableBypassPermission": true,
  "logConnections": true
}
```

`handshakeDelay` is in milliseconds. Players are checked only after this delay, giving Vivecraft time to finish its server handshake.

## Permissions

VROnly checks `vronly.bypass`. If Fabric Permissions API is present, it is used. Otherwise, OP level 4 can bypass when `enableBypassPermission` is enabled.

## Compatibility

The mod is now prepared for a wider Minecraft release matrix through a small build helper script. The current verified targets are:

- `1.19.2`
- `1.20.1`
- `1.21.1`

The helper script at `scripts/build-release-matrix.ps1` can build the jar for each listed target and copy the outputs into `releases/`.

## Building From Source

In VS Code:

1. Install the Java Extension Pack.
2. Open this folder.
3. Use `Terminal: Run Task` and select `gradlew build`.

From a terminal:

```powershell
.\gradlew.bat build
```

The built jar will be in `build/libs`.

Current upload-ready outputs in this workspace:
- `releases/vronly-1.0.0.jar`
- `releases/vronly-1.21.1.jar`

To produce additional versioned jars, run:

```powershell
./scripts/build-release-matrix.ps1
```

## FAQ

### Does this work without Vivecraft on the server?

No. Vivecraft's server API is the supported detection path.

### Does it kick immediately?

No. It waits for `handshakeDelay`, defaulting to 3000 ms.

### Can staff bypass the check?

Yes. Grant `vronly.bypass` through a permissions mod, or use OP level 4 when no permissions API is installed.

### Why is older-version support not one jar?

Minecraft server classes and mod APIs change between versions. The code is structured to support backports, but each older release line should be built with its matching dependency set.
