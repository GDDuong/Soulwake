<!-- Soulwake — a second chance should never come free. -->
<div align="center">

# ✦ SOULWAKE ✦

### Death is not the end. It is a debt.

*A Minecraft Fabric mod about loss, forbidden revival, and the price of calling someone back.*

**Minecraft Java 26.3** · **Fabric** · **Java 25** · **Prototype / Work in progress**

[The Ritual](#the-ritual) • [Getting Started](#getting-started) • [Technical Details](#technical-details) • [Roadmap](#the-road-ahead)

</div>

---

> The world goes quiet.
>
> Your inventory lies scattered. Your name is written among the fallen.
>
> But somewhere beyond the treeline, beneath the weight of ancient stone, an altar waits.
>
> **Bring back the head. Light the soul fire. Do not break the circle.**
>
> For a few moments, the boundary between the living and the dead is yours to challenge.
>
> *And every altar can answer only once.*

## What is Soulwake?

**Soulwake** is an experimental revival mod for Minecraft Java Edition. Instead of treating death as a simple respawn or a permanent menu screen, it turns the return to life into an in-world ritual. The living must recover a fallen player's head, approach a **Revival Altar**, and survive the ceremony long enough to call them back.

The mod already includes a working prototype of the ritual, cinematic camera sequences, spectral visual effects, death-linked revival heads, and distinct singleplayer and multiplayer behaviors. Some larger survival and structure-discovery systems are **planned, not implemented**.

## The Ritual

### I. A soul leaves a trace

When a player dies, Soulwake associates a revival head with that particular death. The head is protected against natural despawning and damage; special handling helps recover it after void deaths. An ordinary player head is not automatically a valid offering.

### II. Bring the fallen to the altar

Right-click a **Revival Altar** while holding the head associated with the current death. The existing ritual runs for approximately **six seconds**.

- Remain within **eight blocks** of the altar.
- Keep holding the offering.
- Watch **three spirals of soul fire** converge.
- Experience an opening cinematic shot of approximately **2.5 seconds**, followed by the rebirth shot (approximately **three seconds**) upon success.

Cinematic framing hides the hands and HUD and uses animated letterbox bars. A spectral blue vignette and lens distortion distinguish a ghost from an ordinary spectator.

**Success** consumes the revival head and changes the altar into its spent state. Its crying-obsidian surface gives way to ordinary obsidian. It can never perform another successful revival.

> *“This altar has given its last breath.”*

Interrupted attempts do **not** spend the altar. The interactive challenge events envisioned for the middle of the ritual are **not implemented yet**: the current interval is a placeholder, not a finished minigame.

## Two ways back

| Mode | What happens after death | How revival works |
| --- | --- | --- |
| **Singleplayer** | Return to Survival with health limited to **half a heart (1 HP)** and no absorption. | Recover your own head and perform the ritual. The health cap is temporarily lifted during the ceremony and removed on success. |
| **Multiplayer** | Become a spectator marked by Soulwake's ghost state. | Another living player must revive you using the head from your current death. The fallen player must be online and spectating. |
| **Auto** (default) | Chooses according to world/server context. | Private integrated worlds use singleplayer rules; published worlds and dedicated servers use multiplayer rules. |

Multiplayer revivals issue a configurable server-wide announcement on success. Regular spectators who aren't Soulwake ghosts do not receive the ghost visual effect.

**Warning:** For solo play, avoid forcing `MULTIPLAYER` unless you deliberately want to remain a spectator until another player revives you.

## Getting started

### Requirements

| Component | Current source configuration |
| --- | --- |
| Minecraft | **Java Edition 26.3** |
| Mod loader | **Fabric Loader 0.19.5** |
| Fabric API | **0.164.0+26.3** |
| Java | **JDK 25** for building |
| Side | Client **and** server components |

These versions reflect the checked-in source configuration, not a promise of compatibility with other versions. This is an early prototype; back up important worlds before experimenting.

1. Install Minecraft Java Edition **26.3**, a compatible **Fabric Loader**, and **Fabric API**.
2. Build the mod from source using the instructions below, or obtain a compatible JAR if one is published.
3. Put the mod JAR into your Minecraft `mods/` folder. On a dedicated server, install it on the server **and on connecting clients** for the intended cinematic experience.
4. Start Minecraft or your server. A configuration file is created on first launch.
5. In a test world, set up a Revival Altar and test the death-and-revival loop. **Rare altar structure generation is a design goal and is not yet documented as implemented.**

### Server configuration

Edit `config/soulwake.properties`:

```properties
# AUTO, SINGLEPLAYER or MULTIPLAYER.
# Restart the game/server after changing this value.
mode=AUTO
```

- `AUTO` — private singleplayer worlds use solo revival; dedicated servers and published worlds use multiplayer rules.
- `SINGLEPLAYER` — self-revival with a 1-HP cap, even if set on a server.
- `MULTIPLAYER` — spectator ghosts require another player to perform the ritual.

Changes take effect after a restart and **do not retroactively convert existing ghosts**.

## What works today?

| System | Status |
| --- | --- |
| Heads tied to confirmed deaths and protected from despawning/damage | ✅ Implemented in source |
| Void-death head recovery handling | ✅ Implemented in source |
| Head-triggered revival and soul-fire ritual | ✅ Prototype |
| Cinematic camera, HUD letterbox, and ghost post-processing | ✅ Prototype |
| Solo 1-HP ghost rules and multiplayer spectator revival | ✅ Prototype |
| Single-use, visibly spent altars | ✅ Implemented in source |
| Rare naturally generated altar structures and discovery guidance | 🛠️ Planned |
| Randomized, dangerous mid-ritual challenges | 🛠️ Planned |
| Timed solo survival / permanent-death deadline | 🛠️ Planned |

*“Implemented in source” means code exists in the repository; it does not claim exhaustive multiplayer, hardware, or world-upgrade testing.*

## Technical details

Soulwake is built using **Fabric Loom**, the Fabric API, Java and Minecraft's client rendering pipeline.

- **Death identity:** persistent player death records are used to associate offerings with the correct fallen player.
- **Ritual state:** a block entity manages offering validation, progress, interruption and completion. An altar's `spent` block-state property records successful use.
- **Networking:** a namespaced custom payload communicates ritual scenes to clients.
- **Rendering:** client-side camera mixins, HUD extraction and a custom post-processing shader produce the cinematic and ghost effects.
- **Health handling:** solo ghost health is limited using an attribute modifier rather than permanently rewriting base health attributes.
- **Configuration:** the server reads its mode from `config/soulwake.properties`.

### Build from source

Clone the repository and run the Gradle wrapper with **JDK 25**:

```bash
git clone https://github.com/GDDuong/Soulwake.git
cd Soulwake
./gradlew build
```

On Windows PowerShell or Command Prompt:

```powershell
.\gradlew.bat build
```

Build outputs are placed under `build/libs/`. Use the remapped mod JAR rather than the sources JAR.

The checked-in project declares Minecraft `26.3`, Fabric Loader `0.19.5`, Fabric API `0.164.0+26.3`, and Java source/target compatibility `25`. The Gradle project version currently says `1.0-SNAPSHOT`; this is **not** a claim that Soulwake v1.0 is released.

## The road ahead

The proposed middle phase of the ritual may eventually become a genuine test of the living:

- **Echoes** — memorize a sequence of lanterns and touch the corresponding stones.
- **Undertow** — navigate the gaps between closing rings of soul fire.
- **False Souls** — distinguish a true soul from approaching impostors.

These are **ideas**, not current gameplay. Future versions may also introduce rare generated altar structures, ways to track them, an optional time limit for solo ghosts, and consequences for failing a ritual. Difficulty, timing and balance are still open to playtesting.

Read the more detailed design notes in [`docs/mechanics.md`](docs/mechanics.md).

## Development, feedback and license

Soulwake is an evolving prototype. Expect breaking changes and unfinished mechanics. Bug reports should include the Minecraft version, Fabric Loader and API versions, reproduction steps, relevant `latest.log` output, and whether the issue occurs in singleplayer or on a dedicated server.

Source and issue tracking: [GDDuong/Soulwake](https://github.com/GDDuong/Soulwake)

Created by **GD Dương**. Licensed under the **[MIT License](LICENSE.txt)**.

---

<div align="center">

### The dead do not knock twice.

**SOULWAKE**

*One altar. One ritual. One more chance.*

</div>
