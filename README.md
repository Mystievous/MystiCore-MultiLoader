# MystiCore

MystiCore is a core library mod used for most of my (Mystievous) minecraft mods and plugins. It provides a
platform-agnostic API that runs server-side on Fabric, NeoForge, and Paper.
I was most familiar with making Paper plugins, but wanted to be able to run them on modded servers too, which made me
create this project.

This is the evolution of my previous core plugins which were built only for Paper:

- [MystiCore](https://github.com/Mystievous/MystiCore): A lot of general helpers and utilities, like text/chat, items,
  colors, etc.
- [MystiGui](https://github.com/Mystievous/MystiGui): GUI Library entirely using server-controlled inventories, with a
  full widget system for laying out lists, buttons, displays, tabs, whatever might be needed. Best when used with custom
  item models, but not required.

Code that is written against the `common` API works (as far as I can tell) identically on all three platforms.

The current branch targets Minecraft `1.21.11` with Java 21.
See [Minecraft Versions and Branches](#minecraft-versions-and-branches) for other versions.

## Project Structure

| Module             | Purpose                                                                                                                                                                                                                                                               |
| ------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `common`           | The public API that runs on any platform. Pure Java with no access to direct minecraft/platform code. Holds the generic wrappers (entities, players, world, etc.), the interfaces that the specific loader modules implement, the GUI system, and the command system. |
| `minecraft-common` | The vanilla Minecraft implementation of the `common` services, shared by Fabric and NeoForge.                                                                                                                                                                         |
| `fabric`           | The Fabric entrypoint and anything that needs Fabric-specific code.                                                                                                                                                                                                   |
| `neoforge`         | The NeoForge entrypoint and anything that needs NeoForge-specific code.                                                                                                                                                                                               |
| `paper`            | The Paper implementation of the `common` services, built on the Paper API.                                                                                                                                                                                            |
| `resourcepack`     | The recommended companion resource pack (models, textures, item definitions). Bundled into the Fabric and NeoForge jars through `minecraft-common`. Paper servers must serve this to clients separately.                                                              |

### How platform code is loaded

`common` reaches platform code through Java's `ServiceLoader`. Each service interface in `common/.../platform/services`
is loaded by `Services`. Each platform registers its implementation in a file under `META-INF/services` named after the
interface's fully qualified class name.

To add a new service:

1. Add the interface to `common/src/main/java/com/starseekstudios/mysticore/platform/services`.
2. Add a field for it in `Services`.
3. Implement it in `minecraft-common` and in `paper`. A service that differs between Fabric and NeoForge (such as
   `IPlatformHelper` and `IPermissionHelper`) is implemented in `fabric` and `neoforge` instead of `minecraft-common`.
4. Register each implementation in that module's `src/main/resources/META-INF/services` folder.

### Access transformers and wideners

Many vanilla setters used by the wrappers are private. Fabric and NeoForge open them in two different files, and both
must be kept in sync:

- NeoForge: `minecraft-common/src/main/resources/META-INF/accesstransformer.cfg`
- Fabric: `minecraft-common/src/main/resources/mysticore.accesswidener`

### Permissions

Permission nodes (for example `mysticore.reload`) are checked through `Services.PERMISSION`. Use
`Services.PERMISSION.hasPermission(player, node)` in code, or `Services.PERMISSION.commandPredicate(node)` in a
Brigadier `.requires(...)`. Each platform resolves nodes differently:

| Platform | How nodes are checked                                                                                                                                              | Without a permissions mod              |
| -------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------------------- |
| Paper    | Bukkit permissions, so any Bukkit permissions plugin works.                                                                                                        | Bukkit defaults apply.                 |
| Fabric   | [fabric-permissions-api](https://github.com/lucko/fabric-permissions-api), bundled in the MystiCore jar. Works with any mod that implements it, such as LuckPerms. | Falls back to op level 2 (gamemaster). |
| NeoForge | LuckPerms, as an optional dependency.                                                                                                                              | Falls back to op level 2 (gamemaster). |

On NeoForge, LuckPerms is required for real per-node permissions. Without it, the node is ignored: every check passes
for players with op level 2 or higher, and fails for everyone else. With LuckPerms installed, a check fails for a
player that LuckPerms has not loaded (for example, an offline player).

## Using MystiCore From Another Project

Commands are written once, directly with Brigadier, and are then registered on every platform by MystiCore. Implement
`SimpleCommand`, then register it from your project's initialization:

```java
CommandRegistry.registerCommands(new MyCommand(), new OtherCommand());
```

Everything else is reached through the `common` API, for example `Services.PLAYER` or `Services.WORLD`.

## Development Setup

### Requirements

- Java 21
- Gradle (the wrapper is included)

### Nix / devenv

The repository includes a [devenv](https://devenv.sh) environment (`devenv.nix`). This is how I develop from my computer
that runs NixOS. With Intellij IDEA closed, I run `intellij-idea . &` from within the devenv shell to open the IDE with
the proper libraries loaded.

### Building

```
./gradlew build
```

Each platform's jar is written to that module's `build/libs` folder.

### Running

| Platform | Command                                                            |
| -------- | ------------------------------------------------------------------ |
| Fabric   | `./gradlew :fabric:runServer` or `./gradlew :fabric:runClient`     |
| NeoForge | `./gradlew :neoforge:runServer` or `./gradlew :neoforge:runClient` |
| Paper    | `./gradlew :paper:runServer`                                       |

### Configuration

Project and dependency versions are set in `gradle.properties`. Every property added there must also be added to the
`expandProps` map in `buildSrc/src/main/groovy/multiloader-common.gradle`.

## Minecraft Versions and Branches

Each supported Minecraft version has its own branch, named after the version (for example `1.21.11`). The branches form
a chain from oldest to newest, and shared work always flows forward along that chain.

### Merge forward, never backward

Do shared work (features and bug fixes) on the oldest branch that is still supported, then merge it into each newer
branch in turn:

```
git checkout <newer-version>
git merge <older-version>
```

Never merge a newer branch into an older one. Doing so would bring the newer version's mappings, API changes and access
transformer/widener entries into the older branch.

- Keep version-specific changes (dependency bumps, mapping and API fixes) in their own commits, separate from feature
  commits.
- A feature that only exists on a newer version stays on that branch and is never merged back, since it doesn't apply.
- A fix made on a newer branch that also applies to an older one can be brought back with `git cherry-pick -x <sha>`.
- Keep the public API in `common` the same across versions, so that projects built on MystiCore need as few changes as
  possible between versions. Version churn should stay in `minecraft-common` and `paper`.

### Adding a newer version

Create the branch from the newest existing branch, then update the dependencies and fix the compile errors in a
dedicated port commit:

```
git checkout -b <new-version> <newest-version>
```

### Adding an older version

1. Create the branch from the oldest existing branch, then downgrade and fix the compile errors against the older API:

    ```
    git checkout -b <old-version> <oldest-version>
    ```

2. Before any shared work is merged forward from it, mark the downgrade commits as already merged into the next branch
   up:

    ```
    git checkout <oldest-version>
    git merge -s ours <old-version>
    ```

    Without this step, the first forward merge would apply the downgrade commits to the newer branch and revert it to the
    older APIs. Once this is done, the new branch is the start of the chain and shared work begins there.

## License

MystiCore is licensed under the [Mozilla Public License 2.0](LICENSE). Projects that use MystiCore can use any license.
Changes to MystiCore's own files must be shared under the same license when distributed.
