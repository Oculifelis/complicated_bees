package com.accbdd.complicated_bees.registry;

import com.accbdd.complicated_bees.bees.BeeHousingModifier;
import com.accbdd.complicated_bees.bees.MachineModifier;
import com.accbdd.complicated_bees.bees.gene.enums.EnumTolerance;
import com.accbdd.complicated_bees.config.CommonConfig;
import com.accbdd.complicated_bees.item.ArmorMaterials;
import com.accbdd.complicated_bees.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static com.accbdd.complicated_bees.ComplicatedBees.MODID;

public class ItemsRegistration {
    public static final DeferredRegister.Items ITEMS = new com.accbdd.complicated_bees.port.RegistrationContext.Items(MODID);
    public static final List<DeferredItem<? extends Item>> CREATIVE_TAB_ITEMS = new ArrayList<>();

    //no creative tab for these :)
    public static final DeferredItem<DroneItem> DRONE = ITEMS.register("drone", () -> new DroneItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    public static final DeferredItem<PrincessItem> PRINCESS = ITEMS.register("princess", () -> new PrincessItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    public static final DeferredItem<QueenItem> QUEEN = ITEMS.register("queen", () -> new QueenItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    public static final DeferredItem<CombItem> COMB = ITEMS.register("comb", () -> new CombItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    public static final DeferredItem<Item> BEE_NEST = ITEMS.register("bee_nest", () -> new BeeNestBlockItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties())); //no tab for this :)

    public static final DeferredItem<ScoopItem> SCOOP = register("scoop", () -> new ScoopItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    public static final DeferredItem<MeterItem> METER = register("meter", () -> new MeterItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    public static final DeferredItem<AnalyzerItem> ANALYZER = register("analyzer", () -> new AnalyzerItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)));
    public static final DeferredItem<ExpDropItem> EXP_DROP = register("exp_drop", () -> new ExpDropItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    public static final DeferredItem<BeeswaxItem> BEESWAX = register("beeswax", () -> new BeeswaxItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));

    public static final DeferredItem<Item> HONEY_DROPLET = registerSimpleItem("honey_droplet");
    public static final DeferredItem<Item> ROYAL_JELLY = registerSimpleItem("royal_jelly");
    public static final DeferredItem<Item> POLLEN = register("pollen", () -> new BoneMealItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    public static final DeferredItem<Item> PROPOLIS = registerSimpleItem("propolis");
    public static final DeferredItem<Item> SILK_WISP = registerSimpleItem("silk_wisp");
    public static final DeferredItem<Item> WOVEN_MESH = registerSimpleItem("woven_mesh");
    public static final DeferredItem<Item> PEARL_SHARD = registerSimpleItem("pearl_shard");
    public static final DeferredItem<Item> WAXED_STICK = registerSimpleItem("waxed_stick");
    public static final DeferredItem<Item> HONEYED_STICK = registerSimpleItem("honeyed_stick");
    public static final DeferredItem<Item> MELLARIUM_PANEL = registerSimpleItem("mellarium_panel");
    public static final DeferredItem<Item> GYROFUGE_PANEL = registerSimpleItem("gyrofuge_panel");
    public static final DeferredItem<Item> BASIC_UPGRADE = register("basic_upgrade", () -> new UpgradeItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties(), new MachineModifier(1.1f, 1.1f, 1f, 0)));
    public static final DeferredItem<Item> WAXED_UPGRADE = register("waxed_upgrade", () -> new UpgradeItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties(), new MachineModifier(1f, 1.25f, 1f, 0)));
    public static final DeferredItem<Item> HONEYED_UPGRADE = register("honeyed_upgrade", () -> new UpgradeItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties(), new MachineModifier(1.25f, 1f, 1f, 0)));
    public static final DeferredItem<Item> TWISTED_UPGRADE = register("twisted_upgrade", () -> new UpgradeItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties(), new MachineModifier(2f, 0.85f, 1f, 0)));
    public static final DeferredItem<Item> SILKY_UPGRADE = register("silky_upgrade", () -> new UpgradeItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties(), new MachineModifier(0.85f, 2f, 1f, 0)));
    public static final DeferredItem<Item> ROYAL_UPGRADE = register("royal_upgrade", () -> new UpgradeItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties(), new MachineModifier(1.5f, 1.5f, 1f, 0)));
    public static final DeferredItem<Item> ENDENIC_UPGRADE = register("endenic_upgrade", () -> new UpgradeItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().rarity(Rarity.UNCOMMON), new MachineModifier(0.5f, 4f, 1f, 0)));
    public static final DeferredItem<Item> WITHERED_UPGRADE = register("withered_upgrade", () -> new UpgradeItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().rarity(Rarity.UNCOMMON), new MachineModifier(4f, 0.5f, 1f, 0)));
    public static final DeferredItem<Item> BEE_STAFF = register("bee_staff", () -> new BeeStaffItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties(), CommonConfig.COMMON_CONFIG.beeStaff));
    public static final DeferredItem<Item> HONEY_BREAD = register("honey_bread", () -> new DisableableItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.4f).build()), CommonConfig.COMMON_CONFIG.honeyBread));
    public static final DeferredItem<Item> HONEY_PORKCHOP = register("honey_porkchop", () -> new DisableableItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(0.5f).build()), CommonConfig.COMMON_CONFIG.honeyPorkchop));
    public static final DeferredItem<Item> AMBROSIA = register("ambrosia", () -> new DisableableItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().food(new FoodProperties.Builder()
            .nutrition(6)
            .saturationModifier(1.2F)
            .alwaysEdible()
            .build()).component(DataComponents.CONSUMABLE, net.minecraft.world.item.component.Consumables.defaultFood().onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.REGENERATION,400,1),new MobEffectInstance(MobEffects.JUMP_BOOST,1200,2),new MobEffectInstance(MobEffects.ABSORPTION,2400,1)),1.0f)).build()).rarity(Rarity.RARE), CommonConfig.COMMON_CONFIG.ambrosia) {
        @Override
        public boolean isFoil(ItemStack pStack) {
            return true;
        }
    });

    public static final DeferredItem<FrameItem> FRAME = register("frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(80), new BeeHousingModifier.Builder().productivity(1.25f).build(), CommonConfig.COMMON_CONFIG.frame));
    public static final DeferredItem<FrameItem> WAXED_FRAME = register("waxed_frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(240), new BeeHousingModifier.Builder().productivity(1.5f).build(), CommonConfig.COMMON_CONFIG.waxedFrame));
    public static final DeferredItem<FrameItem> HONEYED_FRAME = register("honeyed_frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(80), new BeeHousingModifier.Builder().productivity(1.75f).lifespan(0.9f).build(), CommonConfig.COMMON_CONFIG.honeyFrame));
    public static final DeferredItem<FrameItem> TWISTING_FRAME = register("twisting_frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(80), new BeeHousingModifier.Builder().productivity(0.6f).lifespan(0.75f).mutation(1.25f).build(), CommonConfig.COMMON_CONFIG.twistingFrame));
    public static final DeferredItem<FrameItem> SOOTHING_FRAME = register("soothing_frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(80), new BeeHousingModifier.Builder().productivity(0.75f).lifespan(1.5f).mutation(0.8f).build(), CommonConfig.COMMON_CONFIG.soothingFrame));
    public static final DeferredItem<FrameItem> COLD_FRAME = register("cold_frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(60), new BeeHousingModifier.Builder().temperature(EnumTolerance.DOWN_1).lifespan(0.6f).build(), CommonConfig.COMMON_CONFIG.coldFrame));
    public static final DeferredItem<FrameItem> HOT_FRAME = register("hot_frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(60), new BeeHousingModifier.Builder().temperature(EnumTolerance.UP_1).lifespan(0.6f).build(), CommonConfig.COMMON_CONFIG.hotFrame));
    public static final DeferredItem<FrameItem> DRY_FRAME = register("dry_frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(60), new BeeHousingModifier.Builder().humidity(EnumTolerance.DOWN_1).lifespan(0.8f).build(), CommonConfig.COMMON_CONFIG.dryFrame));
    public static final DeferredItem<FrameItem> WET_FRAME = register("wet_frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(60), new BeeHousingModifier.Builder().humidity(EnumTolerance.UP_1).lifespan(0.8f).build(), CommonConfig.COMMON_CONFIG.wetFrame));
    public static final DeferredItem<FrameItem> DEADLY_FRAME = register("deadly_frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(80), new BeeHousingModifier.Builder().lifespan(0.1f).build(), CommonConfig.COMMON_CONFIG.deadlyFrame));
    public static final DeferredItem<FrameItem> RESTRICTIVE_FRAME = register("restrictive_frame",
            () -> new FrameItem(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().durability(80), new BeeHousingModifier.Builder().territory(0.5f).lifespan(0.75f).productivity(0.75f).build(), CommonConfig.COMMON_CONFIG.restrictiveFrame));

    public static final DeferredItem<Item> APIARIST_HELMET = register("apiarist_helmet",
            () -> new Item(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().humanoidArmor(ArmorMaterials.APIARIST, net.minecraft.world.item.equipment.ArmorType.HELMET)));
    public static final DeferredItem<Item> APIARIST_CHESTPLATE = register("apiarist_chestplate",
            () -> new Item(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().humanoidArmor(ArmorMaterials.APIARIST, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE)));
    public static final DeferredItem<Item> APIARIST_LEGGINGS = register("apiarist_leggings",
            () -> new Item(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().humanoidArmor(ArmorMaterials.APIARIST, net.minecraft.world.item.equipment.ArmorType.LEGGINGS)));
    public static final DeferredItem<Item> APIARIST_BOOTS = register("apiarist_boots",
            () -> new Item(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().humanoidArmor(ArmorMaterials.APIARIST, net.minecraft.world.item.equipment.ArmorType.BOOTS)));

    public static final DeferredItem<Item> APIARY = registerSimpleBlockItem("apiary", BlocksRegistration.APIARY);
    public static final DeferredItem<Item> CENTRIFUGE = registerSimpleBlockItem("centrifuge", BlocksRegistration.CENTRIFUGE);
    public static final DeferredItem<Item> FURNACE_GENERATOR = registerSimpleBlockItem("furnace_generator", BlocksRegistration.FURNACE_GENERATOR);
    public static final DeferredItem<Item> HONEY_GENERATOR = registerSimpleBlockItem("honey_generator", BlocksRegistration.HONEY_GENERATOR);
    public static final DeferredItem<Item> MICROSCOPE = registerSimpleBlockItem("microscope", BlocksRegistration.MICROSCOPE);
    public static final DeferredItem<Item> BEE_SORTER = registerSimpleBlockItem("bee_sorter", BlocksRegistration.BEE_SORTER);
    public static final DeferredItem<Item> AUTOLYZER = registerSimpleBlockItem("autolyzer", BlocksRegistration.AUTOLYZER);
    public static final DeferredItem<Item> MELLARIUM_BASE = registerSimpleBlockItem("mellarium_base", BlocksRegistration.MELLARIUM_BASE);
    public static final DeferredItem<Item> MELLARIUM_TEMP_UNIT = registerSimpleBlockItem("mellarium_temp_unit", BlocksRegistration.MELLARIUM_TEMP_UNIT);
    public static final DeferredItem<Item> MELLARIUM_RAIN_SHIELD = registerSimpleBlockItem("mellarium_rain_shield", BlocksRegistration.MELLARIUM_RAIN_SHIELD);
    public static final DeferredItem<Item> MELLARIUM_FRAME_HOUSING_1 = registerSimpleBlockItem("mellarium_frame_housing_1", BlocksRegistration.MELLARIUM_FRAME_HOUSING_1);
    public static final DeferredItem<Item> MELLARIUM_FRAME_HOUSING_2 = registerSimpleBlockItem("mellarium_frame_housing_2", BlocksRegistration.MELLARIUM_FRAME_HOUSING_2);
    public static final DeferredItem<Item> MELLARIUM_FRAME_HOUSING_3 = registerSimpleBlockItem("mellarium_frame_housing_3", BlocksRegistration.MELLARIUM_FRAME_HOUSING_3);
    public static final DeferredItem<Item> MELLARIUM_MUTATOR = registerSimpleBlockItem("mellarium_mutator", BlocksRegistration.MELLARIUM_MUTATOR);
    public static final DeferredItem<Item> MELLARIUM_HYDROREGULATOR = registerSimpleBlockItem("mellarium_hydroregulator", BlocksRegistration.MELLARIUM_HYDROREGULATOR);
    public static final DeferredItem<Item> MELLARIUM_ENERGY_CELL = register("mellarium_energy_cell", MellariumEnergyCellBlockItem::new);
    public static final DeferredItem<Item> MELLARIUM_SKYBOX = registerSimpleBlockItem("mellarium_skybox", BlocksRegistration.MELLARIUM_SKYBOX);
    public static final DeferredItem<Item> MELLARIUM_TEMPORAL_SIMULATOR = registerSimpleBlockItem("mellarium_temporal_simulator", BlocksRegistration.MELLARIUM_TEMPORAL_SIMULATOR);
    public static final DeferredItem<Item> MELLARIUM_OUTPUT_HATCH = registerSimpleBlockItem("mellarium_output_hatch", BlocksRegistration.MELLARIUM_OUTPUT_HATCH);
    public static final DeferredItem<Item> GYROFUGE_BASE = registerSimpleBlockItem("gyrofuge_base", BlocksRegistration.GYROFUGE_BASE);
    public static final DeferredItem<Item> GYROFUGE_ENERGY_CELL = register("gyrofuge_energy_cell", GyrofugeEnergyCellBlockItem::new);
    public static final DeferredItem<Item> GYROFUGE_BASIC_PROCESSING_UNIT = register("gyrofuge_basic_processing_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_BASIC_PROCESSING_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_PROCESSING_UNIT = register("gyrofuge_processing_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_PROCESSING_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_ADVANCED_PROCESSING_UNIT = register("gyrofuge_advanced_processing_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_ADVANCED_PROCESSING_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_OUTPUT_HATCH = registerSimpleBlockItem("gyrofuge_output_hatch", BlocksRegistration.GYROFUGE_OUTPUT_HATCH);
    public static final DeferredItem<Item> GYROFUGE_INPUT_HATCH = registerSimpleBlockItem("gyrofuge_input_hatch", BlocksRegistration.GYROFUGE_INPUT_HATCH);
    public static final DeferredItem<Item> GYROFUGE_BASIC_SPEED_UNIT = register("gyrofuge_basic_speed_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_BASIC_SPEED_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_SPEED_UNIT = register("gyrofuge_speed_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_SPEED_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_ADVANCED_SPEED_UNIT = register("gyrofuge_advanced_speed_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_ADVANCED_SPEED_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_BASIC_EFFICIENCY_UNIT = register("gyrofuge_basic_efficiency_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_BASIC_EFFICIENCY_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_EFFICIENCY_UNIT = register("gyrofuge_efficiency_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_EFFICIENCY_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_ADVANCED_EFFICIENCY_UNIT = register("gyrofuge_advanced_efficiency_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_ADVANCED_EFFICIENCY_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_BASIC_EXTRACTION_UNIT = register("gyrofuge_basic_extraction_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_BASIC_EXTRACTION_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_EXTRACTION_UNIT = register("gyrofuge_extraction_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_EXTRACTION_UNIT.get()));
    public static final DeferredItem<Item> GYROFUGE_ADVANCED_EXTRACTION_UNIT = register("gyrofuge_advanced_extraction_unit", () -> new GyrofugeUpgradeBlockItem(BlocksRegistration.GYROFUGE_ADVANCED_EXTRACTION_UNIT.get()));
    public static final DeferredItem<Item> APID_LIBRARY = registerSimpleBlockItem("apid_library", BlocksRegistration.APID_LIBRARY);
    public static final DeferredItem<Item> WAX_BLOCK = registerSimpleBlockItem("wax_block", BlocksRegistration.WAX_BLOCK);
    public static final DeferredItem<Item> WAX_BLOCK_STAIRS = registerSimpleBlockItem("wax_block_stairs", BlocksRegistration.WAX_BLOCK_STAIRS);
    public static final DeferredItem<Item> WAX_BLOCK_SLAB = registerSimpleBlockItem("wax_block_slab", BlocksRegistration.WAX_BLOCK_SLAB);
    public static final DeferredItem<Item> WAX_BLOCK_WALL = registerSimpleBlockItem("wax_block_wall", BlocksRegistration.WAX_BLOCK_WALL);
    public static final DeferredItem<Item> SMOOTH_WAX = registerSimpleBlockItem("smooth_wax", BlocksRegistration.SMOOTH_WAX);
    public static final DeferredItem<Item> SMOOTH_WAX_STAIRS = registerSimpleBlockItem("smooth_wax_stairs", BlocksRegistration.SMOOTH_WAX_STAIRS);
    public static final DeferredItem<Item> SMOOTH_WAX_SLAB = registerSimpleBlockItem("smooth_wax_slab", BlocksRegistration.SMOOTH_WAX_SLAB);
    public static final DeferredItem<Item> SMOOTH_WAX_WALL = registerSimpleBlockItem("smooth_wax_wall", BlocksRegistration.SMOOTH_WAX_WALL);
    public static final DeferredItem<Item> WAX_BRICKS = registerSimpleBlockItem("wax_bricks", BlocksRegistration.WAX_BRICKS);
    public static final DeferredItem<Item> WAX_BRICK_STAIRS = registerSimpleBlockItem("wax_brick_stairs", BlocksRegistration.WAX_BRICK_STAIRS);
    public static final DeferredItem<Item> WAX_BRICK_SLAB = registerSimpleBlockItem("wax_brick_slab", BlocksRegistration.WAX_BRICK_SLAB);
    public static final DeferredItem<Item> WAX_BRICK_WALL = registerSimpleBlockItem("wax_brick_wall", BlocksRegistration.WAX_BRICK_WALL);
    public static final DeferredItem<Item> CHISELED_WAX = registerSimpleBlockItem("chiseled_wax", BlocksRegistration.CHISELED_WAX);
    public static final DeferredItem<Item> HONEYED_PLANKS = registerSimpleBlockItem("honeyed_planks", BlocksRegistration.HONEYED_PLANKS);
    public static final DeferredItem<Item> HONEYED_STAIRS = registerSimpleBlockItem("honeyed_stairs", BlocksRegistration.HONEYED_STAIRS);
    public static final DeferredItem<Item> HONEYED_SLAB = registerSimpleBlockItem("honeyed_slab", BlocksRegistration.HONEYED_SLAB);
    public static final DeferredItem<Item> HONEYED_FENCE = registerSimpleBlockItem("honeyed_fence", BlocksRegistration.HONEYED_FENCE);
    public static final DeferredItem<Item> HONEYED_FENCE_GATE = registerSimpleBlockItem("honeyed_fence_gate", BlocksRegistration.HONEYED_FENCE_GATE);
    public static final DeferredItem<Item> HONEYED_BUTTON = registerSimpleBlockItem("honeyed_button", BlocksRegistration.HONEYED_BUTTON);
    public static final DeferredItem<Item> HONEYED_PRESSURE_PLATE = registerSimpleBlockItem("honeyed_pressure_plate", BlocksRegistration.HONEYED_PRESSURE_PLATE);
    public static final DeferredItem<BlockItem> HONEYED_DOOR = register("honeyed_door", () -> new DoubleHighBlockItem(BlocksRegistration.HONEYED_DOOR.get(), com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    public static final DeferredItem<Item> HONEYED_TRAPDOOR = registerSimpleBlockItem("honeyed_trapdoor", BlocksRegistration.HONEYED_TRAPDOOR);
    public static final DeferredItem<Item> HONEYED_SIGN = register("honeyed_sign",
            () -> new StandingAndWallBlockItem(BlocksRegistration.HONEYED_SIGN.get(), BlocksRegistration.HONEYED_WALL_SIGN.get(), net.minecraft.core.Direction.DOWN, com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().stacksTo(16).signText()));
    public static final DeferredItem<Item> HONEYED_HANGING_SIGN = register("honeyed_hanging_sign",
            () -> new HangingSignItem(BlocksRegistration.HONEYED_HANGING_SIGN.get(), BlocksRegistration.HONEYED_WALL_HANGING_SIGN.get(), com.accbdd.complicated_bees.port.RegistrationContext.itemProperties().stacksTo(16).signText()));

    private static <T extends Item> DeferredItem<T> register(String name, Supplier<T> itemSupplier) {
        var register = ITEMS.register(name, itemSupplier);
        CREATIVE_TAB_ITEMS.add(register);
        return register;
    }

    private static DeferredItem<Item> registerSimpleItem(String name) {
        return register(name, () -> new Item(com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    }

    private static <T extends Block> DeferredItem<Item> registerSimpleBlockItem(String name, DeferredBlock<T> block) {
        return register(name, () -> new BlockItem(block.get(), com.accbdd.complicated_bees.port.RegistrationContext.itemProperties()));
    }
}
