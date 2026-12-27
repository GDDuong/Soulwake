# Soulwake gameplay plans

These are design goals. The current prototype implements only part of the revival loop.

## Finding the altar

The Revival Altar cannot be crafted. It generates in a rare structure. Players can stumble across one while exploring, but a blind search may take too long to be worthwhile. Possible ways to guide the search include a map or an item that points toward the structure when used, like an Eye of Ender. The discovery method is still open.

## Choosing a mode

The server creates `config/soulwake.properties` on first launch. Set `mode=AUTO`, `mode=SINGLEPLAYER` or `mode=MULTIPLAYER` and restart the game or server. The server decides the mode when the player respawns after a death. Changing the setting does not convert existing ghosts.

| Mode | After death |
| --- | --- |
| AUTO | Private integrated worlds use singleplayer rules. Published worlds and dedicated servers use multiplayer rules. |
| SINGLEPLAYER | Recover your own head in Survival with one HP. This also works on a server. |
| MULTIPLAYER | Respawn as a spectator, even outside Hardcore. Another player must revive you. Avoid this setting when playing alone. |

Both ghost modes add a pale blue vignette and gentle lens distortion. Ordinary spectators are unaffected. In singleplayer mode, a temporary attribute modifier caps health at one HP and absorption at zero. The ritual removes the cap without changing base attributes.

## Revival ritual

Right-click the altar with the head from the current death. The ritual takes six seconds. Hold the head and stay within eight blocks while three spirals of soul fire converge. The opening camera move lasts 2.5 seconds. Success consumes the head and starts a three-second rebirth shot for the revived player and the person who performed the ritual. Soul Essence is no longer required.

Starting a self-revival restores health temporarily. Interruption restores the cap, and success lifts it for that life. In multiplayer, the fallen player must be online and spectating with a matching death record. Each successful revival sends one announcement to all players. The two camera shots hide the HUD and hands and animate black bars at the top and bottom.

Each altar supports one successful revival. Its crying obsidian surface becomes ordinary obsidian on success. A spent altar remains an altar and rejects further offerings. Failed or interrupted attempts leave it charged. Older worlds have no record of past altar use, so existing altars start charged.

### Challenge proposal (not implemented)

The current 3.5 seconds between camera shots are a placeholder. Replace that timer with two or three randomly ordered events, drawn without replacement. Return control before the first warning. Trigger the rebirth shot only after the final event succeeds.

- **Echoes.** Three lanterns flare in sequence. Touch the corresponding stones in order. A nearby ghost can see the pattern repeated and guide the caster.
- **Undertow.** Rings of soul fire close in. Move through the gaps as they cross the platform. Keep a clear route within eight blocks of the altar.
- **False souls.** Several wisps approach the altar. Let the one matching the opening flame pass and strike the impostors. Use shape and movement as well as color.

Keep every event solvable alone while holding the head. Start with a forgiving warning, then let mistakes cost health and eventually kill the caster. Decide whether failure should carry any cost beyond that during playtesting.

## Longer-term singleplayer plans

1. On death, the player briefly becomes a ghost during a cutscene.
2. The player returns to Survival at their spawn point with half a heart. They can continue normal survival activities, but must recover their head and find an altar before time runs out.
3. Outside the structure, health stays capped at half a heart. Absorption, Health Boost, Regeneration and Instant Health must never grant extra usable health. Taking lethal damage must still be possible.
4. Entering the altar area grants normal health for the ritual and pauses the countdown. Leaving before success restores the half-heart limit and resumes the remaining time without resetting it.
5. Completing the ritual ends the countdown and restores normal health permanently for that life. Running out of time means permanent death.

Two hours is a candidate time limit. Playtesting should establish whether players can reasonably recover their head and locate a rare structure in time. The area boundary, head despawn rules, what happens on another death during the countdown, and how permanent death works are still undecided.
