package com.oculifelis.checks.complicated_bees;

import com.accbdd.complicated_bees.bees.tracking.BreedingTracker;
import com.accbdd.complicated_bees.registry.ItemsRegistration;
import com.accbdd.complicated_bees.registry.SpeciesRegistration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Bees picked up by a player, with and without a species. */
final class DiscoveryChecks {
    private DiscoveryChecks() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("bee_without_species_is_not_discovered", h -> discovers(h, new ItemStack(ItemsRegistration.DRONE.get()), Set.of()));
        tests.put("forest_bee_is_discovered", h -> {
            var forest = Identifier.fromNamespaceAndPath("complicated_bees", "forest");
            discovers(h, SpeciesRegistration.getFromIdentifier(forest).toStack(ItemsRegistration.DRONE.get()), Set.of(forest));
        });
        return tests;
    }

    private static void discovers(GameTestHelper h, ItemStack bee, Set<Identifier> wanted) {
        var tracker = new BreedingTracker(UUID.randomUUID());
        tracker.discoverIndividual(bee);
        h.assertTrue(tracker.getDiscoveredSpecies().equals(wanted), "expected " + wanted + ", discovered " + tracker.getDiscoveredSpecies());
        h.succeed();
    }
}
