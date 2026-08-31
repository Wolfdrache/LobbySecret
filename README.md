# LobbySecret

LobbySecret is a Paper-compatible Minecraft plugin that lets players discover hidden lobby secrets, earn Vault economy rewards, and track their progress in a GUI.

It is built for Minecraft 1.19.3 and depends on Vault and an economy plugin such as EssentialsX or another Vault-compatible economy provider.

## Features

- Hidden lobby secrets placed in a configured world
- Per-player secret tracking saved to disk
- Vault economy rewards for each found secret
- GUI-based overview of all secrets and progress
- NPC interaction to open the secret menu
- Reward display using custom item icons and optional player-head textures

## Requirements

- Minecraft server on Paper or a compatible Spigot/Paper fork
- Java 17
- Vault
- An economy plugin that supports Vault

## Installation

1. Build the plugin jar with Maven:

   ```bash
   mvn clean package
   ```

2. Place the generated jar from `target/` into your server's `plugins/` folder.
3. Start the server once so the plugin creates its default config files.
4. Install and configure Vault and a compatible economy plugin.
5. Restart the server.

## Commands

The plugin registers one command:

- `/lobbysecretui` — opens the LobbySecret GUI for the player

The GUI can also be opened by interacting with the configured Lobby Secret NPC.

## Configuration

The main config file is:

```text
plugins/LobbySecret/lobbysecrets.yml
```

Example layout:

```yaml
npc:
  world: "world"
  location: "0 64 0 0 0"

world: "world"
secrets:
  - number: 1
    name: "Secret 1"
    location: "0 64 0"
    reward: 100
    material: "DIAMOND"
    headTexture: ""
    radius: 5
  - number: 2
    name: "Secret 2"
    location: "10 64 10"
    reward: 200
    material: "GOLD_INGOT"
    headTexture: ""
    radius: 5
```

### Configuration fields

- `npc.world` — the world where the Lobby Secret NPC is spawned
- `npc.location` — NPC location in the format `x y z yaw pitch`
- `world` — the world where all secrets are checked
- `secrets[]` — list of secrets to track
  - `number` — unique secret number
  - `name` — the public name shown in the GUI and sign
  - `location` — secret position in the format `x y z`
  - `reward` — Vault money reward for discovering the secret
  - `material` — item material used in the GUI (for example `DIAMOND`, `GOLD_INGOT`, `PLAYER_HEAD`)
  - `headTexture` — optional texture value for a custom player head
  - `radius` — detection radius in blocks for triggering discovery

> The plugin reads and saves player progress in `plugins/LobbySecret/playersecrets.yml`.

## How secrets are detected

When a player stands within the configured circular radius of a secret in the configured secret world, the plugin marks that secret as found and grants the configured Vault reward.

Found secrets are stored per player and survive restarts.

## GUI behavior

- Players can open the Lobby Secret menu with `/lobbysecretui`
- The menu shows secret entries in paginated pages
- Found secrets are revealed in the GUI
- Hidden or unfound secrets remain obscured until discovered
- A clickable NPC is also spawned at the configured location and can be used to open the GUI

## Development

To compile the project locally:

```bash
mvn -B verify
```

To run tests:

```bash
mvn -B test
```

## Notes

- This plugin is designed for lobby-style secret discovery and reward systems.
- Secret values are not automatically generated; they must be configured manually in the YAML file.
- The plugin expects Vault to be installed and a working economy provider to be present on the server.

## Example setup flow

1. Install Vault and an economy plugin.
2. Add your secrets in `lobbysecrets.yml`.
3. Set the NPC location and the secret world.
4. Start the server and use `/lobbysecretui` to test the menu.
5. Walk near a secret to trigger the reward and progress update.
