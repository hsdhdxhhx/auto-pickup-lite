# AutoPickupLite

AutoPickupLite moves block drops, mob drops, and experience directly into the player's inventory on Paper 1.21+ servers. Any items that cannot fit remain on the ground.

## Features

- Direct inventory collection for block drops and player-killed mob drops.
- Respects Fortune, Silk Touch, and Looting enchantments.
- Overflow items stay on the ground with an optional full-inventory action bar warning.
- Optional automatic XP collection on block break and mob kills.
- Per-player toggle command and configurable disabled worlds list.

## Commands and Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/autopickup toggle` | Toggle auto-pickup for yourself | `autopickup.use` | `true` |
| `/autopickup reload` | Reload `config.yml` | `autopickup.admin` | `op` |

## Default `config.yml`

```yaml
enabled-by-default: true
block-drops: true
mob-drops: true
auto-xp: true
full-inventory-warning: true
disabled-worlds: []
```

## Requirements

- Paper / Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
