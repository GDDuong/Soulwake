package org.gdduong.soulwake.ritual;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.*;

public enum Trials {
    DOUBLE("doppelganger", "The Doppelgänger"),
    FORSAKEN("forsaken", "The Forsaken"),
    KING("kings-ground", "King's Ground"),
    STAND("last-stand", "The Last Stand"),
    CHAMPION("deaths-champion", "Death's Champion"),
    BOUNTY("bounty", "Bounty of the Dead"),
    DUEL("soul-duel", "A Soul for a Soul");

    final String key, title;
    Trials(String key, String title) {
        this.key = key;
        this.title = title;
    }

    public static final String DEFAULTS = """
            # AUTO, SINGLEPLAYER or MULTIPLAYER. Restart after editing.
            mode=AUTO
            trials-per-ritual=3
            doppelganger.enabled=true
            forsaken.enabled=true
            kings-ground.enabled=true
            last-stand.enabled=true
            deaths-champion.enabled=true
            soul-duel.enabled=false
            soul-duel.chance=0.10
            soul-duel.duration=90
            bounty.enabled=true
            bounty.chance=0.20
            bounty.radius=500
            bounty.duration=90
            bounty.reward=3
            bounty.minimum-players=3
            """;
    public static final Properties settings = new Properties();

    static int number(String key, int fallback, int min, int max) {
        try {
            return Math.clamp(Integer.parseInt(settings.getProperty(key, "").strip()), min, max);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    boolean enabled() {
        return Boolean.parseBoolean(settings.getProperty(key + ".enabled", this == DUEL ? "false" : "true").strip());
    }

    private boolean roll() {
        double chance = this == DUEL ? 0.1 : 0.2;
        try {
            chance = Double.parseDouble(settings.getProperty(key + ".chance", Double.toString(chance)));
        } catch (NumberFormatException ignored) {}
        return enabled() && Math.random() < chance;
    }

    static List<ServerPlayer> hunters(ServerPlayer caster) {
        int radius = number("bounty.radius", 500, 1, 10000);
        return caster.level().players().stream().filter(p -> p != caster && p.isAlive()
                && p.gameMode() == GameType.SURVIVAL && p.distanceToSqr(caster) <= radius * radius).toList();
    }

    public static List<Trials> choose(ServerPlayer caster, ServerPlayer target) {
        int count = number("trials-per-ritual", 3, 1, 6);
        List<Trials> pool = new ArrayList<>(List.of(DOUBLE, FORSAKEN, KING, STAND));
        pool.removeIf(event -> !event.enabled());
        Collections.shuffle(pool);
        boolean pvp = caster != target && caster.level().isPvpAllowed();
        Trials finale = pvp && DUEL.roll() ? DUEL : CHAMPION.enabled() ? CHAMPION : null;
        int slots = count - (finale == null ? 0 : 1);
        boolean bounty = slots > 0 && pvp && BOUNTY.roll()
                && caster.level().getServer().getPlayerList().getPlayerCount() >= number("bounty.minimum-players", 3, 3, 1000)
                && !hunters(caster).isEmpty();
        var plan = new ArrayList<>(pool.subList(0, Math.min(pool.size(), slots - (bounty ? 1 : 0))));
        if (bounty) plan.add(Math.min(1, plan.size()), BOUNTY);
        if (finale != null) plan.add(finale);
        return plan;
    }
}
