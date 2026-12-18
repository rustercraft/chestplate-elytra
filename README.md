<img src="images/banner.gif">
<img src="images/loaders.png">
<img src="images/Chestplate Elytra feature long.gif">
<img src="images/Chestplate Elytra fusion.gif">
<img src="images/Chestplate Elytra front.png">
<img src="images/Chestplate Elytra back.png">
<img src="images/Chestplate Elytra recipes.png">
# Chestplate Elytra

Fuse an elytra into a chestplate at the smithing table.

## Supported loaders and versions

| Minecraft | Loaders | Branch |
| --- | --- | --- |
| 1.20.1 | Forge, Fabric (also runs on Quilt) | `feature/fabric-1.20.1` |
| 1.21.1 | NeoForge, Forge, Fabric (also runs on Quilt) | `port/forge-1.21.1` |
| 1.21.11 | NeoForge, Forge, Fabric (also runs on Quilt) | `port/forge-1.21.11` |
| 26.2 | NeoForge, Forge, Fabric (also runs on Quilt) | `port/26.2` |
| 26.3 | NeoForge, Forge, Fabric (also runs on Quilt) | `port/26.3` |
| 26.4 | NeoForge, Forge, Fabric (also runs on Quilt) | `port/26.4` |

This branch (`port/26.4`) builds Minecraft 26.4 for: NeoForge, Forge and Fabric (also runs on Quilt).

## How to build

You need JDK 25.

```
./gradlew build
```

On Windows use `gradlew.bat build`. The mod jars end up in `neoforge/build/libs/`, `forge/build/libs/` and `fabric/build/libs/`.

The Advanced Netherite compatibility textures are not included in this repository.

## License

MIT, see [LICENSE](LICENSE).
