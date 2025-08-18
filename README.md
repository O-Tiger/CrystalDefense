# CrystalDefense Plugin

## Overview
CrystalDefense is a Minecraft plugin designed for managing arenas and game modes within the Minecraft server environment. This plugin allows players to engage in exciting gameplay involving crystal defense mechanics, where they must protect a crystal from waves of enemies.

## Features
- Arena management: Create, remove, and manage arenas.
- Game control: Start and stop game waves, manage crystal health.
- Dynamic wave spawning: Load wave definitions from configuration files.
- Player points system: Award points for defeating enemies and completing objectives.
- Customizable settings: Adjust game settings through configuration files.

## Project Structure
```
CrystalDefense
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── tiger
│   │   │           └── crystaldefense
│   │   │               ├── CrystalDefensePlugin.java
│   │   │               ├── commands
│   │   │               │   └── CrystalCommand.java
│   │   │               ├── arena
│   │   │               │   └── ArenaManager.java
│   │   │               ├── model
│   │   │               │   └── Arena.java
│   │   │               ├── game
│   │   │               │   └── GameController.java
│   │   │               ├── wave
│   │   │               │   ├── WaveManager.java
│   │   │               │   └── MobSpawner.java
│   │   │               ├── listeners
│   │   │               │   ├── CombatListener.java
│   │   │               │   ├── KillListener.java
│   │   │               │   └── TickTask.java
│   │   │               └── points
│   │   │                   └── PointService.java
│   │   └── resources
│   │       ├── plugin.yml
│   │       ├── config.yml
│   │       ├── messages.yml
│   │       └── waves.yml
├── pom.xml
└── README.md
```

## Setup Instructions
1. **Clone the repository**: Use Git to clone the repository to your local machine.
2. **Build the project**: Navigate to the project directory and run `mvn clean install` to build the plugin.
3. **Install the plugin**: Place the generated JAR file in the `plugins` folder of your PaperMC server.
4. **Configure the plugin**: Edit the `config.yml` and other configuration files in the `plugins/CrystalDefense` directory to customize the plugin settings.
5. **Start the server**: Launch your PaperMC server and enjoy the CrystalDefense gameplay!

## Usage
- Use the command `/crystal` to manage arenas and game modes.
- Ensure you have the necessary permissions to execute commands.

## Dependencies
- PaperMC server (1.20.4–1.21.x)
- Required plugins: Oraxen, ItemsAdder, MythicMobs, PlaceholderAPI

## Contributing
Contributions are welcome! Please fork the repository and submit a pull request for any enhancements or bug fixes.

## License
This project is licensed under the MIT License. See the LICENSE file for details.