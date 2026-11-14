package com.accbdd.complicated_bees.bees;

import com.accbdd.complicated_bees.ComplicatedBees;
import com.accbdd.complicated_bees.bees.gene.enums.EnumTolerance;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/**
 * Frame and upgrade stats as item data maps, so datapacks can change them
 * ({@code data/complicated_bees/data_maps/item/frame_modifier.json} and {@code upgrade_modifier.json}).
 * The values each item is registered with stay as the fallback when no map entry exists.
 */
public final class ItemModifierMaps {
    public static final Codec<BeeHousingModifier> FRAME_CODEC = RecordCodecBuilder.create(i -> i.group(
            EnumTolerance.CODEC.optionalFieldOf("temperature", EnumTolerance.NONE).forGetter(BeeHousingModifier::getTemperatureMod),
            EnumTolerance.CODEC.optionalFieldOf("humidity", EnumTolerance.NONE).forGetter(BeeHousingModifier::getHumidityMod),
            Codec.FLOAT.optionalFieldOf("lifespan", 1f).forGetter(BeeHousingModifier::getLifespanMod),
            Codec.FLOAT.optionalFieldOf("productivity", 1f).forGetter(BeeHousingModifier::getProductivityMod),
            Codec.FLOAT.optionalFieldOf("territory", 1f).forGetter(BeeHousingModifier::getTerritoryMod),
            Codec.FLOAT.optionalFieldOf("mutation", 1f).forGetter(BeeHousingModifier::getMutationMod),
            Codec.BOOL.optionalFieldOf("sky_override", false).forGetter(BeeHousingModifier::getSkyOverride),
            Codec.BOOL.optionalFieldOf("rain_override", false).forGetter(BeeHousingModifier::getRainOverride),
            Codec.BOOL.optionalFieldOf("sleep_override", false).forGetter(BeeHousingModifier::getSleepOverride)
    ).apply(i, BeeHousingModifier::new));

    public static final Codec<MachineModifier> UPGRADE_CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.optionalFieldOf("speed", 1f).forGetter(MachineModifier::getSpeedMod),
            Codec.FLOAT.optionalFieldOf("efficiency", 1f).forGetter(MachineModifier::getEfficiencyMod),
            Codec.FLOAT.optionalFieldOf("output", 1f).forGetter(MachineModifier::getOutputMod),
            Codec.INT.optionalFieldOf("processing", 0).forGetter(MachineModifier::getProcessingMod)
    ).apply(i, MachineModifier::new));

    public static final DataMapType<Item, BeeHousingModifier> FRAME = DataMapType.builder(
            Identifier.fromNamespaceAndPath(ComplicatedBees.MODID, "frame_modifier"), Registries.ITEM, FRAME_CODEC)
            .synced(FRAME_CODEC, false).build();

    public static final DataMapType<Item, MachineModifier> UPGRADE = DataMapType.builder(
            Identifier.fromNamespaceAndPath(ComplicatedBees.MODID, "upgrade_modifier"), Registries.ITEM, UPGRADE_CODEC)
            .synced(UPGRADE_CODEC, false).build();

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterDataMapTypesEvent event) -> {
            event.register(FRAME);
            event.register(UPGRADE);
        });
    }

    private ItemModifierMaps() {
    }
}
