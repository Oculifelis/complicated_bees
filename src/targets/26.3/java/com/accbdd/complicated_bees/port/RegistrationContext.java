package com.accbdd.complicated_bees.port;
import java.util.function.*;
import net.minecraft.resources.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.*;

/** Supplies explicit registry keys to the upstream constructors during deferred creation. */
public final class RegistrationContext {
    private static final ThreadLocal<Identifier> CURRENT=new ThreadLocal<>();
    private static <T> T construct(Identifier id,Supplier<T> supplier){
        Identifier previous=CURRENT.get();CURRENT.set(id);
        try{return supplier.get();}finally{if(previous==null)CURRENT.remove();else CURRENT.set(previous);}
    }
    public static Item.Properties itemProperties(){
        Identifier id=java.util.Objects.requireNonNull(CURRENT.get(),"Item constructed outside registration");
        var properties=new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id));
        // Block items keep the description key supplied by their block on older targets.
        if(net.minecraft.core.registries.BuiltInRegistries.BLOCK.containsKey(id))properties.useBlockDescriptionPrefix();
        // Preserve the three members of the bundled bee composting tag at one layer per item.
        if(id.getNamespace().equals("complicated_bees")&&java.util.Set.of("princess","queen","drone").contains(id.getPath()))properties.compostable(net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE);
        // These items inherited vanilla wooden-item fuel times from their tags before fuel components.
        var fuel=switch(id.getPath()){
            case "honeyed_planks","honeyed_stairs","honeyed_fence","honeyed_fence_gate","honeyed_pressure_plate","honeyed_trapdoor" -> net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COOKING_TIME_WOOD_BLOCKS;
            case "honeyed_slab" -> net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COOKING_TIME_WOOD_SLABS;
            case "honeyed_button" -> net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL;
            case "honeyed_door","honeyed_sign" -> net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE;
            case "honeyed_hanging_sign" -> net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COOKING_TIME_HANGING_SIGNS;
            default -> null;
        };
        return fuel==null?properties:properties.cookingFuel(fuel);
    }
    public static BlockBehaviour.Properties blockProperties(){
        var properties=BlockBehaviour.Properties.of();
        return CURRENT.get()==null?properties:properties.setId(blockKey());
    }
    public static ResourceKey<Block> blockKey(){return ResourceKey.create(Registries.BLOCK,java.util.Objects.requireNonNull(CURRENT.get(),"Block constructed outside registration"));}
    public static final class Items extends DeferredRegister.Items {
        public Items(String namespace){super(namespace);}
        @Override public <I extends Item> DeferredItem<I> register(String name,Function<Identifier,? extends I> factory){return super.register(name,id->construct(id,()->factory.apply(id)));}
    }
    public static final class Blocks extends DeferredRegister.Blocks {
        public Blocks(String namespace){super(namespace);}
        @Override public <B extends Block> DeferredBlock<B> register(String name,Function<Identifier,? extends B> factory){return super.register(name,id->construct(id,()->factory.apply(id)));}
    }
}
