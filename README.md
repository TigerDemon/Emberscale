# Emberscale (NeoForge 1.21.1)

## Install
1. Install NeoForge for Minecraft 1.21.1. Use version 21.1.172. Newer 21.1.x versions are not tested.
2. Download the jar from the [releases page](https://github.com/TigerDemon/Emberscale/releases).
3. Put the jar in the `mods` folder of your game or server.

The mod runs on a client and on a server. Games and servers must use the same config values. When they differ, the game shows a warning in chat when you join the server.

## Build
**Easiest:** push this folder to a GitHub repo. The workflow in `.github/workflows/build.yml` builds it
automatically; download the jar from the run's *Artifacts*.

**Locally:** install JDK 21 and point `JAVA_HOME` at it, then run `./gradlew build` (`gradlew.bat build` on Windows). Jar is in `build/libs/`. Gradle 8.10.2 does not run on Java 22 or newer.
Test with `./gradlew runClient`. If `neo_version` / the ModDevGradle plugin version isn't found, bump to the latest.

## Getting Ember Scales
- Ender Dragon: 24-32 per kill (configurable)
- Endermen killed by a player: 2% chance for 1
- End City treasure chests: 20% chance for 2-6

## Crafting
1. **Emberscale Upgrade Smithing Template** (crafting table, consumed on each use):
   ```
   B S B
   D N D        S = Ember Scale, D = Diamond, N = Netherite Ingot, B = Obsidian
   B S B
   ```
2. **Smithing Table:** Emberscale Upgrade Smithing Template + **base item** + **Nether Star**:

| Result | Base item |
|---|---|
| Emberscale Helmet / Chestplate / Leggings / Boots | Netherite Helmet / Chestplate / Leggings / Boots |
| Emberscale Sword / Pickaxe / Axe / Shovel / Hoe | Netherite Sword / Pickaxe / Axe / Shovel / Hoe |
| Emberscale Bow | Bow |

Enchantments on the base item carry over. One of everything costs 10 nether stars, 20 scales, 20 diamonds, 10 netherite ingots and 40 obsidian
(for the templates), plus 9 pieces of netherite gear and a Bow.

## Gear (all unbreakable)
- **Armor** (30 armor, 20 toughness, no knockback), crafted in vanilla shapes:
  - Helmet: Night Vision, Water Breathing
  - Chestplate: Regeneration III, Resistance III
  - Leggings: Speed III
  - Boots: Jump Boost IV, one-block step assist
  - **Full set:** flight (press **G** to toggle; costs 1 hunger point per 10 s), Strength IV, Haste III, Absorption V, Fire Resistance,
    flame aura, immunity to fall/fire/explosion/drowning/projectile/dragon breath/magic/wither damage
- **Tools** (mining speed 30, about 3.3x netherite): Sword (~40 dmg, ignites, slows, heals you, lightning that hits every mob near the strike but never players or tamed pets, built-in Looting X),
  Pickaxe (built-in Fortune X), Shovel/Hoe (single block), Axe (fells whole trees; sneak to chop one log)
- **Bow:** no arrows needed, 3x draw speed, 3 flaming piercing arrows with a flame trail, ~108 damage each,
  explode on impact (never breaks blocks, never hurts you)

All Emberscale armor, tools and the Emberscale Bow accept normal enchantments in the enchanting table and anvil
(for example Protection, Respiration, Swift Sneak, Sharpness, Efficiency, Fortune, Silk Touch, Power, Unbreaking
and Mending). The durability data is only there so the game allows enchantments; the gear stays unbreakable.

**Beheading** (sword enchantment, max level I): killing a mob with a Beheading sword has a 25% chance to drop its
head (zombie, skeleton, wither skeleton, creeper, piglin, ender dragon). Get it from the enchanting table, enchanted
books, librarian trades and loot. It works on all swords, including the Emberscale Sword. The sword tooltip shows the chance.

**Silence** (boots enchantment, max level I): while you wear boots with Silence, sculk sensors, shriekers and
wardens do not hear you. Get it from the enchanting table, enchanted books, librarian trades and loot. It works on
all boots, including Emberscale Boots. The boot tooltip shows what it does.

Food: the Ender Dragon also drops Raw Dragon Beef (`food.dragonBeefDrop`, default 8). Cook it in a furnace, a
smoker or a campfire to get Dragon Steak (nutrition 100 and 140 saturation; vanilla steak is 8 and 12.8). Both foods show their
hunger and saturation in the tooltip, and you cannot eat them when the hunger bar is full. Raw Dragon Beef has a
30% chance to give you the Hunger effect for 30 seconds.

Item tooltips describe each ability. Six advancements are included (Wyrmslayer, Ascendant, ...).

## Config
`config/emberscale-common.toml` (created on first launch) lets you change scale drop rates, bow damage /
explosion / draw speed / arrows / piercing, sword healing, lightning chance, damage and radius and built-in Looting level, pickaxe Fortune level, tree felling, flight on/off and hunger cost,
step assist, damage immunities and the aura. Armor values and tool speed/durability are fixed at registration.
The flight cost is `armor.flightHungerPerTick` (default 0.005 = one hunger point per 10 s). Flight takes from the
hunger bar itself, not from saturation.

## Servers / anti-cheat
Flight uses the vanilla creative-flight ability and step assist uses the vanilla step-height attribute, so most
anti-cheat plugins that understand vanilla mechanics behave, but some flag them. If yours does, set
`armor.enableFlight = false` and/or `armor.enableStepAssist = false`, or whitelist the effects. The config is
per-install; keep the same values on client and server so the bow draw animation matches. If the values do not match, a chat warning appears when you join. Copy `config/emberscale-common.toml` from the server to your game to fix it.

## Bug reports
Use the [issue tracker](https://github.com/TigerDemon/Emberscale/issues) to report a bug. Choose **Bug report** and fill in the form. You need:
- the Emberscale version and the NeoForge version
- where it happened: single-player game, server or dedicated server
- what you did and what went wrong
- your `config/emberscale-common.toml` if settings may matter
- `logs/latest.log` or the crash report

The full change history is in [CHANGELOG.md](CHANGELOG.md).

## Textures
- Item icons are 128x128 pixel art in a black / crimson / gold style. The armor and tool icons are custom art
  supplied by the mod author; the Ember Scale is also supplied art; the bow (with its three draw frames) and the Upgrade Template were drawn to match.
- Worn-armor layers are 128x64 (2x vanilla layout) and are the author's own art: layer 1 (helmet, chestplate, arms, boots)
  and layer 2 (leggings).
- Replace the PNGs in `assets/emberscale/textures/` to restyle anything.
- Note: 128x128 icons are heavier than vanilla's 16x16. If you see lag on low-end PCs, downscale the PNGs to 64x64 or 32x32.

## Version
`mod_version` in `gradle.properties` is the only place the version lives. `neoforge.mods.toml` reads it, and the
jar is named `emberscale-<version>.jar`. Bump `mod_version` for every change (1.0.0 -> 1.0.1 for a fix, 1.1.0 for
a new feature).
