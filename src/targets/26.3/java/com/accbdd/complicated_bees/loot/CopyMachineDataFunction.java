package com.accbdd.complicated_bees.loot;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import com.accbdd.complicated_bees.port.PortData;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** Copies the existing portable machine fields into the native typed block data component. */
public final class CopyMachineDataFunction extends LootItemConditionalFunction {
    public static final MapCodec<CopyMachineDataFunction> CODEC=RecordCodecBuilder.mapCodec(i->commonFields(i).and(Codec.STRING.listOf().fieldOf("fields").forGetter(f->f.fields)).apply(i,CopyMachineDataFunction::new));
    private final List<String> fields;
    private CopyMachineDataFunction(Optional<Holder<LootItemCondition>> condition,List<String> fields){super(condition);this.fields=List.copyOf(fields);}
    @Override public MapCodec<CopyMachineDataFunction> codec(){return CODEC;}
    @Override public Set<ContextKey<?>> getReferencedContextParams(){return Set.of(LootContextParams.BLOCK_ENTITY);}
    @Override protected ItemStack run(ItemStack stack,LootContext context){
        var entity=context.getOptional(LootContextParams.BLOCK_ENTITY);
        if(entity!=null){
            var source=entity.saveWithoutMetadata(context.getLevel().registryAccess());
            PortData.updateBlock(stack,entity.getType(),target->{for(var field:fields){var value=source.get(field);if(value!=null)target.put(field,value.copy());}});
        }
        return stack;
    }
}
