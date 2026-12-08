# Version Matrix

The project now supports a simple release build workflow for multiple Minecraft lines from `1.19.2` through `1.21.1`.

| Minecraft | Status | Notes |
| --- | --- | --- |
| 1.26.x | Pending mappings | The mod is prepared for the 1.26 line, but Loom cannot resolve official Mojang mappings for the 26.2 target yet |
| 1.21.11 | Pending verification | Uses Java 17, Fabric Loader 0.19.3, Fabric API 0.141.4+1.21.11, Vivecraft 1.21.11-1.3.13-fabric |
| 1.21.1 | Verified default | Uses Java 17, Fabric Loader 0.19.3, Fabric API 0.116.10+1.21.1, Vivecraft 1.21.1-1.3.13-fabric |
| 1.20.1 | Script-supported | Uses Java 17, Fabric Loader 0.15.11, Fabric API 0.92.2+1.20.1, Vivecraft 1.20.1-1.3.13-fabric |
| 1.19.2 | Script-supported | Uses Java 17, Fabric Loader 0.15.11, Fabric API 0.76.0+1.19.2, Vivecraft 1.19.2-1.3.13-fabric |

Backports should be made as dedicated branches or release build profiles because Minecraft server classes are not binary-compatible between major release lines.
