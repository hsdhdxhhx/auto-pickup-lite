# AutoPickupLite

AutoPickupLite is a Paper 1.21+ plugin that sends block drops, mob drops, and experience directly into the player's inventory. Items that do not fit remain on the ground as normal drops.

## Features

- Moves block drops (`BlockDropItemEvent`) and mob drops (`EntityDeathEvent`) into the player's inventory.
- Preserves Fortune, Silk Touch, and Looting behavior by handling the actual dropped items.
- Leaves overflow items on the ground when the inventory is full, with an optional action bar warning.
- Supports automatic XP collection for block breaks and mob kills.
- Supports per-player toggling and per-world exclusions.

## Commands and Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/autopickup toggle` | Toggle auto-pickup for yourself | `autopickup.use` | `true` |
| `/autopickup reload` | Reload `config.yml` | `autopickup.admin` | `op` |

Command alias: `/ap`

## Configuration

```yaml
enabled-by-default: true
block-drops: true
mob-drops: true
auto-xp: true
full-inventory-warning: true
disabled-worlds: []
```

## Requirements

- Paper or Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
