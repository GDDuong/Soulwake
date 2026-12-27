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

The planned challenge can kill the person performing the ritual. Its mechanics and difficulty remain open.

## Longer-term singleplayer plans

1. On death, the player briefly becomes a ghost during a cutscene.
2. The player returns to Survival at their spawn point with half a heart. They can continue normal survival activities, but must recover their head and find an altar before time runs out.
3. Outside the structure, health stays capped at half a heart. Absorption, Health Boost, Regeneration and Instant Health must never grant extra usable health. Taking lethal damage must still be possible.
4. Entering the altar area grants normal health for the ritual and pauses the countdown. Leaving before success restores the half-heart limit and resumes the remaining time without resetting it.
5. Completing the ritual ends the countdown and restores normal health permanently for that life. Running out of time means permanent death.

Two hours is a candidate time limit. Playtesting should establish whether players can reasonably recover their head and locate a rare structure in time. The area boundary, head despawn rules, what happens on another death during the countdown, and how permanent death works are still undecided.
