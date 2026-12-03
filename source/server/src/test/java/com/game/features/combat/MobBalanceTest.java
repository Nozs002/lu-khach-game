package com.game.features.combat;

import com.game.model.Mob;
import com.game.model.Player;
import com.game.world.WorldMap;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MobBalanceTest {
    @Test
    void actualWorldSpawnsUseSpeciesAndBiomeStatsAndKeepThemAfterRespawn() {
        Gson gson = new Gson();
        String resource = "/maps/world.generated.json";
        WorldMap world = WorldMap.loadFromResource(resource, gson);
        var mobs = MobSpawnSystem.load(resource, world, gson, new Random(7));
        Mob meadow = mobs.values().stream().filter(m -> m.getKind().equals("slime")).findFirst().orElseThrow();
        assertEquals(40, meadow.getMaxHp());
        Mob desert = mobs.values().stream().filter(m -> m.getSpawnZoneId().startsWith("desert_spider")).findFirst().orElseThrow();
        Mob badlands = mobs.values().stream().filter(m -> m.getSpawnZoneId().startsWith("badlands_spider")).findFirst().orElseThrow();
        assertTrue(badlands.getMaxHp() > desert.getMaxHp());
        assertTrue(badlands.getDamage() > desert.getDamage());
        assertTrue(desert.getMoveTicks() < meadow.getMoveTicks());
        for (Mob mob : mobs.values()) {
            int hp = mob.getMaxHp(), damage = mob.getDamage();
            mob.receiveDamage(hp);
            mob.respawn();
            assertEquals(hp, mob.getHp());
            assertEquals(damage, mob.getDamage());
            assertEquals(2, mob.getSpawnGeneration());
        }
    }

    @Test
    void combatUsesMobDamageAndAttackSpeedAndMovementUsesSpeciesCooldown() {
        WorldMap world = WorldMap.loadFromResource("/maps/combat-test.json", new Gson());
        CombatSystem combat = new CombatSystem(new CombatNavigation(world));
        Mob mob = new Mob("m-1", "spirit", "ruins_spirit_67", 7, 3, 7, 14, 35);
        Player player = new Player("p-1", "Test", "knight", 6, 3);
        mob.setTargetId(player.getId());
        mob.setState("ATTACK");
        int incoming = mob.getDamage() - player.getArmor();
        var players = Map.of(player.getId(), player);
        var mobs = Map.of(mob.getId(), mob);
        combat.update(players, mobs, 0, (t, p) -> {}, event -> fail());
        assertEquals(player.getMaxHp() - incoming, player.getHp());
        combat.update(players, mobs, mob.getAttackTicks() - 1, (t, p) -> fail(), event -> fail());
        combat.update(players, mobs, mob.getAttackTicks(), (t, p) -> {}, event -> fail());
        assertEquals(player.getMaxHp() - 2 * incoming, player.getHp());
        mob.consumeMoveCooldown(10);
        assertFalse(mob.canMove(10 + mob.getMoveTicks() - 1));
        assertTrue(mob.canMove(10 + mob.getMoveTicks()));
    }
}
