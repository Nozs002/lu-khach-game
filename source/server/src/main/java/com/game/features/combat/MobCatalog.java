package com.game.features.combat;

import java.util.Map;

/** Server-owned species stats, adjusted for the authored spawn zone's biome. */
public final class MobCatalog {
    public record Stats(int maxHp, int damage, int attackTicks, int moveTicks) {
        public Stats {
            if (maxHp <= 0 || damage <= 0 || attackTicks <= 0 || moveTicks <= 0) {
                throw new IllegalArgumentException("Mob stats must be positive");
            }
        }
    }

    public static final Stats DEFAULT = new Stats(40, 6, 10, 4);
    private static final Map<String, Stats> SPECIES = Map.ofEntries(
            Map.entry("slime", DEFAULT),
            Map.entry("mushroom", new Stats(55, 9, 12, 5)),
            Map.entry("snake", new Stats(45, 11, 8, 3)),
            Map.entry("bamboo", new Stats(70, 10, 12, 5)),
            Map.entry("bamboo_yellow", new Stats(85, 13, 10, 4)),
            Map.entry("panda", new Stats(120, 17, 14, 5)),
            Map.entry("kappa_green", new Stats(85, 13, 10, 4)),
            Map.entry("mollusc", new Stats(90, 10, 14, 6)),
            Map.entry("octopus", new Stats(100, 16, 10, 4)),
            Map.entry("lizard", new Stats(75, 14, 9, 3)),
            Map.entry("spider_yellow", new Stats(65, 15, 8, 3)),
            Map.entry("mole", new Stats(95, 13, 12, 5)),
            Map.entry("slime2", new Stats(100, 14, 11, 4)),
            Map.entry("owl2", new Stats(80, 16, 8, 3)),
            Map.entry("skull", new Stats(110, 18, 10, 4)),
            Map.entry("spirit", new Stats(95, 20, 8, 3)));

    private MobCatalog() {}

    public static Stats forSpawn(String kind, String zoneId) {
        Stats base = SPECIES.getOrDefault(kind, DEFAULT);
        String biome = zoneId == null ? "" : zoneId.split("_", 2)[0];
        int percent = switch (biome) {
            case "riverside", "coast" -> 110;
            case "desert", "rocky" -> 120;
            case "snow", "sea" -> 130;
            case "badlands", "ruins" -> 140;
            default -> 100;
        };
        return new Stats((base.maxHp() * percent + 50) / 100,
                (base.damage() * percent + 50) / 100, base.attackTicks(), base.moveTicks());
    }
}
