# 📊 NexusScoreboard

> An animated per-player sidebar scoreboard with PlaceholderAPI support.

![Paper](https://img.shields.io/badge/Paper-1.21%2B-2196F3?style=for-the-badge&logo=minecraft&logoColor=white) ![Java](https://img.shields.io/badge/Java-21-E76F00?style=for-the-badge&logo=openjdk&logoColor=white) ![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white) ![License](https://img.shields.io/badge/License-MIT-3DA639?style=for-the-badge)

NexusScoreboard gives every player a personal, animated sidebar. Lines are updated through per-line teams and diffed against their previous value, so the board animates smoothly without the classic scoreboard flicker.

## ✨ Features

- Per-player animated sidebar, rebuilt flicker-free via per-line **team diffing**
- Animated title frames at a configurable speed
- Nine built-in placeholders (`%player%`, `%ping%`, `%tps%`, `%online%` and more)
- Optional **PlaceholderAPI** integration when the plugin is present
- Per-player toggle and runtime reload
- All scoreboard mutation on the main thread; thread-safe player registry

## ⌨️ Commands

| Command | Aliases | Description | Permission |
| --- | --- | --- | --- |
| /nsb toggle | `scoreboard`, `sb` | Toggle your personal scoreboard | `nexusscoreboard.use` |
| /nsb reload | `scoreboard`, `sb` | Reload the configuration | `nexusscoreboard.admin` |

## 🔐 Permissions

| Permission | Description | Default |
| --- | --- | --- |
| `nexusscoreboard.use` | Toggle your scoreboard | `true` |
| `nexusscoreboard.admin` | Reload the configuration | `op` |

## ⚙️ Configuration

Everything is configurable in `config.yml`:

- `update-interval-ticks`
- `title` (animated frames) and `title-animation-speed`
- `lines` (MiniMessage, placeholder-aware) and `default-enabled`
- a `messages:` section

## 📦 Installation

1. Download the latest release jar, or build it yourself (see below).
2. Soft-depends on **PlaceholderAPI** (optional — works fully without it).
3. Drop the jar into your server's `plugins/` folder and restart.

## 🛠️ Building from source

Requires **JDK 21** and **Maven 3.9+**.

```bash
mvn clean package
```

The runnable jar is written to `target/NexusScoreboard-1.0.0.jar`.

## 🧱 Architecture

Packages: `board` (manager, per-player board, animation frames), `placeholder` (internal + PlaceholderAPI resolver), `listener`, `command`, `util`.

This project targets **Paper 1.21+** and Paper forks (Purpur, Pufferfish). All user-facing text uses the Adventure API (MiniMessage), which is native to Paper. The source is written to a senior standard with clear package separation and no code comments.

## 📄 License

Released under the MIT License. © 2026 CraftForge.
