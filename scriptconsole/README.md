# Script Console Mod

A Minecraft Fabric client-side mod that provides an in-game scripting console for player automation.

## Features

- **In-game GUI Console**: Left-side panel with text input, execute button, and output log
- **Command System**: Parser for automation commands
- **Player Control**: Camera rotation, movement, and block interaction
- **Tick-based Execution**: Sequential command processing with wait support

## Commands

| Command | Description | Example |
|---------|-------------|---------|
| `look <yaw> <pitch>` | Set camera rotation | `look 90 0` |
| `move <direction> <seconds>` | Move in direction | `move forward 2` |
| `goto <x> <y> <z>` | Navigate to coordinates | `goto 100 64 200` |
| `break` | Break the targeted block | `break` |
| `place <block>` | Place a block | `place stone` |
| `wait <ticks>` | Wait for specified ticks | `wait 20` |

### Movement Directions
- `forward`, `backward`, `left`, `right`, `up`, `down`

### Supported Blocks
- `stone`, `dirt`, `grass_block`, `cobblestone`, `oak_planks`, `oak_log`
- `glass`, `sand`, `gravel`, `coal_ore`, `iron_ore`, `gold_ore`, `diamond_ore`
- `redstone`, `torch`, `water`, `lava`

## Building

```bash
cd scriptconsole
./gradlew build
```

The built JAR will be in `build/libs/`.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.20.1
2. Install [Fabric API](https://modrinth.com/mod/fabric-api)
3. Copy the built JAR to your `mods` folder

## Usage

1. Launch Minecraft with Fabric
2. Join a world
3. Press **`** (grave accent/tilde key) to open the console
4. Enter commands and click **Execute** or press **Ctrl+Enter**

## Example Scripts

### Simple Movement
```
look 90 0
move forward 3
wait 10
break
```

### Build a Tower
```
place stone
wait 5
look 0 90
place stone
wait 5
look 0 90
place stone
```

### Navigate and Interact
```
goto 100 64 100
break
place dirt
move backward 2
```

## Key Bindings

- **`** (Grave Accent): Open/close console
- **Ctrl+Enter**: Execute script
- **Scroll Wheel / Arrow Keys**: Scroll output log
- **ESC**: Close console

## Architecture

- `CommandManager`: Manages command queue and execution
- `MovementController`: Handles player rotation and movement
- `WorldInteractor`: Handles block breaking and placing
- `ConsoleScreen`: GUI implementation
- `CommandParser`: Parses script text into commands

## Requirements

- Java 17+
- Minecraft 1.20.1
- Fabric Loader 0.16.0+
- Fabric API 0.92.2+

## License

MIT License
