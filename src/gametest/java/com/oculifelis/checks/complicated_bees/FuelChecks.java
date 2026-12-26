package com.oculifelis.checks.complicated_bees;

import com.accbdd.complicated_bees.block.entity.BaseGeneratorBlockEntity;
import com.accbdd.complicated_bees.block.entity.mellarium.MellariumTempUnitBlockEntity;
import com.accbdd.complicated_bees.multiblock.MellariumLogic;
import com.accbdd.complicated_bees.registry.BlocksRegistration;
import com.accbdd.complicated_bees.registry.ItemsRegistration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Fuel with and without a leftover, used up by the generators and the Mellarium temperature unit. */
final class FuelChecks {
    private static final BlockPos SPOT = new BlockPos(2, 1, 2);
    /** Lava has a one in a hundred chance per bee tick, so this many ticks always use it up. */
    private static final int BEE_TICKS = 10000;

    private FuelChecks() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("furnace_generator_burns_coal", h -> generator(h, BlocksRegistration.FURNACE_GENERATOR.get(), new ItemStack(Items.COAL, 2), new ItemStack(Items.COAL)));
        tests.put("furnace_generator_burns_last_coal", h -> generator(h, BlocksRegistration.FURNACE_GENERATOR.get(), new ItemStack(Items.COAL), ItemStack.EMPTY));
        tests.put("furnace_generator_returns_lava_bucket", h -> generator(h, BlocksRegistration.FURNACE_GENERATOR.get(), new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.BUCKET)));
        tests.put("honey_generator_burns_honey", h -> generator(h, BlocksRegistration.HONEY_GENERATOR.get(), new ItemStack(ItemsRegistration.HONEY_DROPLET.get(), 2), new ItemStack(ItemsRegistration.HONEY_DROPLET.get())));
        tests.put("temperature_unit_uses_coal", h -> temperatureUnit(h, new ItemStack(Items.COAL, 2), new ItemStack(Items.COAL)));
        tests.put("temperature_unit_uses_last_coal", h -> temperatureUnit(h, new ItemStack(Items.COAL), ItemStack.EMPTY));
        tests.put("temperature_unit_returns_lava_bucket", h -> temperatureUnit(h, new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.BUCKET)));
        return tests;
    }

    private static void generator(GameTestHelper h, Block block, ItemStack fuel, ItemStack left) {
        h.setBlock(SPOT, block);
        var generator = (BaseGeneratorBlockEntity) h.getLevel().getBlockEntity(h.absolutePos(SPOT));
        generator.getItems().setStackInSlot(BaseGeneratorBlockEntity.SLOT, fuel);
        generator.tickServer();
        same(h, generator.getItems().getStackInSlot(BaseGeneratorBlockEntity.SLOT), left);
        h.assertTrue(generator.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED), "the generator is burning");
        h.succeed();
    }

    /**
     * The coal recipe comes from this test mod: no recipe of the mod itself takes coal. The hive learns its level when its
     * block entity loads, a tick after it is placed, so the unit is only used after that.
     */
    private static void temperatureUnit(GameTestHelper h, ItemStack fuel, ItemStack left) {
        var level = h.getLevel();
        var center = h.absolutePos(SPOT);
        h.setBlock(SPOT, BlocksRegistration.MELLARIUM_CONTROLLER.get());
        h.setBlock(SPOT.above(), BlocksRegistration.MELLARIUM_TEMP_UNIT.get());
        h.runAfterDelay(5, () -> useTemperatureUnit(h, level, center, fuel, left));
    }

    private static void useTemperatureUnit(GameTestHelper h, ServerLevel level, BlockPos center, ItemStack fuel, ItemStack left) {
        new MellariumLogic(level, center, null);
        var unit = (MellariumTempUnitBlockEntity) level.getBlockEntity(center.above());
        h.assertTrue(unit.getLogic() != null && unit.getLogic().getController().isPresent(), "the temperature unit belongs to a Mellarium");
        h.assertTrue(unit.getItemHandler().insertItem(0, fuel.copy(), false).isEmpty(), "the temperature unit takes " + fuel);
        for (int i = 0; i < BEE_TICKS && ItemStack.matches(unit.getItemHandler().getStackInSlot(0), fuel); i++) unit.onBeeTick();
        same(h, unit.getItemHandler().getStackInSlot(0), left);
        h.succeed();
    }

    private static void same(GameTestHelper h, ItemStack found, ItemStack wanted) {
        h.assertTrue(ItemStack.matches(found, wanted), "expected " + wanted + " in the slot, found " + found);
    }
}
