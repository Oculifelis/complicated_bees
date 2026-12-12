package com.oculifelis.checks.complicated_bees;

import com.accbdd.complicated_bees.block.entity.AdaptedItemHandler;
import com.accbdd.complicated_bees.block.entity.CombinedEnergyStorage;
import com.accbdd.complicated_bees.block.entity.CentrifugeBlockEntity;
import com.accbdd.complicated_bees.block.entity.FurnaceGeneratorBlockEntity;
import com.accbdd.complicated_bees.port.*;
import com.accbdd.complicated_bees.registry.BlocksRegistration;
import com.accbdd.complicated_bees.registry.ItemsRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** Native transaction boundaries, persistence and menu conservation for the port. */
public final class TransferChecks {
    private TransferChecks() {}
    public static void items(GameTestHelper h) {
        var first=new ItemStackHandler(1);var second=new ItemStackHandler(1);
        first.setStackInSlot(0,new ItemStack(Items.STONE,8));
        var view=PortCapabilities.toNativeItems(new CombinedItems(first,second));
        try(var tx=Transaction.openRoot()){
            h.assertTrue(view.extract(0,ItemResource.of(Items.STONE),3,tx)==3,"native extraction");
            h.assertTrue(view.insert(1,ItemResource.of(Items.DIAMOND),5,tx)==5,"native insertion");
        }
        h.assertTrue(first.getStackInSlot(0).getCount()==8&&second.getStackInSlot(0).isEmpty(),"abort restores every inventory");
        try(var tx=Transaction.openRoot()){
            view.extract(0,ItemResource.of(Items.STONE),3,tx);view.insert(1,ItemResource.of(Items.DIAMOND),5,tx);tx.commit();
        }
        h.assertTrue(first.getStackInSlot(0).getCount()==5&&second.getStackInSlot(0).getCount()==5,"commit moves exactly once");
        h.succeed();
    }
    public static void filters(GameTestHelper h) {
        var contents=new ItemStackHandler(1){@Override public int getSlotLimit(int slot){return 1;}};
        var output=new AdaptedItemHandler(contents){
            @Override public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){return stack;}
            @Override public boolean isItemValid(int slot,ItemStack stack){return false;}
        };
        var blocked=PortCapabilities.toNativeItems(output);
        try(var tx=Transaction.openRoot()){
            h.assertTrue(blocked.insert(0,ItemResource.of(Items.STONE),5,tx)==0,"output filter blocks native insertion");tx.commit();
        }
        var nativeView=PortCapabilities.toNativeItems(contents);var synchronous=ItemAccess.of(nativeView);
        try(var parent=Transaction.openRoot()){
            h.assertTrue(synchronous.insertItem(0,new ItemStack(Items.STONE,5),false).getCount()==4,"nested view keeps slot limit");
        }
        h.assertTrue(contents.getStackInSlot(0).isEmpty(),"parent abort rolls back committed child");
        synchronous.insertItem(0,new ItemStack(Items.STONE,5),true);
        h.assertTrue(contents.getStackInSlot(0).isEmpty(),"simulation leaves storage unchanged");
        h.succeed();
    }
    public static void persistence(GameTestHelper h) {
        var contents=new ItemStackHandler(2);var named=new ItemStack(Items.DIAMOND,7);
        named.set(DataComponents.CUSTOM_NAME,Component.literal("Kept name"));contents.setStackInSlot(1,named);
        var tag=contents.serializeNBT(h.getLevel().registryAccess());
        h.assertTrue(tag.contains("Items")&&tag.contains("Size"),"existing inventory save keys retained");
        var restored=new ItemStackHandler(1);restored.deserializeNBT(h.getLevel().registryAccess(),tag);
        h.assertTrue(restored.getSlots()==2&&restored.getStackInSlot(0).isEmpty(),"saved size and empty slots retained");
        h.assertTrue(restored.getStackInSlot(1).getCount()==7&&ItemStack.isSameItemSameComponents(restored.getStackInSlot(1),named),"count and components retained");
        checkCentrifuge(h);
        h.succeed();
    }

    private static void checkCentrifuge(GameTestHelper h) {
        var pos = new BlockPos(2, 1, 2);
        h.setBlock(pos, BlocksRegistration.CENTRIFUGE.get());
        var level = h.getLevel();
        var machine = (CentrifugeBlockEntity) level.getBlockEntity(h.absolutePos(pos));
        machine.getInputItems().setStackInSlot(0, new ItemStack(Items.HONEY_BOTTLE));
        int cost = machine.getIdleEnergyUsage() + machine.getActiveEnergyUsage();
        machine.getEnergyHandler().receiveEnergy(cost, false);
        machine.tickServer();
        h.assertTrue(machine.getProgress() == 1 && machine.getStoredPower() == 0, "exact FE advances one tick");
        machine.outputBuffer.push(new ItemStack(Items.HONEYCOMB, 3));
        var registries = level.registryAccess();
        var saved = machine.saveWithoutMetadata(registries);
        machine.setProgress(0);
        for (int pass = 0; pass < 2; pass++) {
            machine.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, saved));
            h.assertTrue(machine.getProgress() == 1, "in-flight progress survives load");
            h.assertTrue(machine.outputBuffer.size() == 1 && machine.outputBuffer.peek().getCount() == 3,
                    "reloading the same save replaces buffered output");
        }
    }

    public static void energy(GameTestHelper h) {
        var first=new EnergyStorage(100,20,10,30);var second=new EnergyStorage(100,15,12,20);
        var view=PortCapabilities.toNativeEnergy(new CombinedEnergyStorage(first,second));
        try(var tx=Transaction.openRoot()){
            h.assertTrue(view.insert(50,tx)==35,"combined receive limits retained");
        }
        h.assertTrue(first.getEnergyStored()==30&&second.getEnergyStored()==20,"energy abort restores all cells");
        try(var tx=Transaction.openRoot()){
            h.assertTrue(view.extract(50,tx)==22,"combined extract limits retained");tx.commit();
        }
        h.assertTrue(first.getEnergyStored()==20&&second.getEnergyStored()==8,"energy committed once");
        var tag=first.serializeNBT(h.getLevel().registryAccess());var restored=new EnergyStorage(100);restored.deserializeNBT(h.getLevel().registryAccess(),tag);
        h.assertTrue(restored.getEnergyStored()==20,"integer energy save retained");h.succeed();
    }
    public static void menu(GameTestHelper h) {
        var contents=new ItemStackHandler(1);var slot=new MachineSlot(contents,0,0,0);
        slot.set(new ItemStack(Items.STONE,9));var held=slot.getItem();held.shrink(4);slot.setChanged();
        h.assertTrue(contents.getStackInSlot(0).getCount()==5,"native copied slot writes the remaining count through");
        h.succeed();
    }
    public static void fuel(GameTestHelper h) {
        BlockPos rel=new BlockPos(2,1,2);h.setBlock(rel,BlocksRegistration.FURNACE_GENERATOR.get());
        var block=h.getLevel().getBlockEntity(h.absolutePos(rel));
        h.assertTrue(block instanceof FurnaceGeneratorBlockEntity,"real furnace generator exists");
        var generator=(FurnaceGeneratorBlockEntity)block;
        h.assertTrue(generator.getBurnTime(new ItemStack(Items.COAL))==1600,"coal retains burn time");
        h.assertTrue(generator.getBurnTime(new ItemStack(ItemsRegistration.HONEYED_PLANKS.get()))==generator.getBurnTime(new ItemStack(Items.OAK_PLANKS)),"tag-derived plank fuel retained");
        h.assertTrue(generator.getBurnTime(new ItemStack(ItemsRegistration.HONEYED_SLAB.get()))==generator.getBurnTime(new ItemStack(Items.OAK_SLAB)),"tag-derived slab fuel retained");
        h.assertTrue(generator.getBurnTime(new ItemStack(ItemsRegistration.HONEYED_SIGN.get()))==generator.getBurnTime(new ItemStack(Items.OAK_SIGN)),"tag-derived sign fuel retained");
        h.assertTrue(NativeFuel.remainder(new ItemStack(Items.COAL)).isEmpty(),"ordinary fuel has no null remainder failure");
        h.succeed();
    }
    public static void drops(GameTestHelper h) {
        var level=h.getLevel();var pos=h.absolutePos(new BlockPos(2,1,2));
        var slab=BlocksRegistration.HONEYED_SLAB.get().defaultBlockState();
        var single=net.minecraft.world.level.block.Block.getDrops(slab,level,pos,null);
        var doubled=net.minecraft.world.level.block.Block.getDrops(slab.setValue(net.minecraft.world.level.block.SlabBlock.TYPE,net.minecraft.world.level.block.state.properties.SlabType.DOUBLE),level,pos,null);
        h.assertTrue(single.size()==1&&single.getFirst().getCount()==1,"single slab drops one");
        h.assertTrue(doubled.size()==1&&doubled.getFirst().getCount()==2,"double slab modifier retains count two");
        h.succeed();
    }
    public static void nest(GameTestHelper h) {
        var level=h.getLevel();var pos=h.absolutePos(new BlockPos(2,1,2));
        var key=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.FEATURE,net.minecraft.resources.Identifier.parse("complicated_bees:plains_bee_nest"));
        var feature=level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.FEATURE).getValue(key);
        h.assertTrue(feature!=null&&feature.place(level,level.getChunkSource().getGenerator(),level.getRandom(),pos),"decoded nest feature places");
        var be=level.getBlockEntity(pos);
        var species=com.accbdd.complicated_bees.registry.SpeciesRegistration.getFromIdentifier(net.minecraft.resources.Identifier.parse("complicated_bees:plains"));
        h.assertTrue(be instanceof com.accbdd.complicated_bees.block.entity.BeeNestBlockEntity nest&&nest.getSpecies()==species,"native feature retains configured species");
        var plain=net.minecraft.world.level.block.Block.getDrops(level.getBlockState(pos),level,pos,be,null,new ItemStack(Items.DIAMOND_PICKAXE));
        h.assertTrue(plain.stream().noneMatch(s->s.is(ItemsRegistration.BEE_NEST.get()))&&plain.stream().anyMatch(s->s.is(ItemsRegistration.PRINCESS.get())),"ordinary nest drops bees");
        var silk=new ItemStack(Items.DIAMOND_PICKAXE);silk.enchant(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH),1);
        var preserved=net.minecraft.world.level.block.Block.getDrops(level.getBlockState(pos),level,pos,be,null,silk);
        h.assertTrue(preserved.size()==1&&preserved.getFirst().is(ItemsRegistration.BEE_NEST.get()),"silk touch returns one nest and no bees");
        h.assertTrue(com.accbdd.complicated_bees.port.PortData.blockTag(preserved.getFirst()).getStringOr("species","").equals("complicated_bees:plains"),"silk touch retains nest species");
        h.succeed();
    }
    public static void compost(GameTestHelper h) {
        var level=h.getLevel();var pos=h.absolutePos(new BlockPos(2,1,2));
        for(var item:java.util.List.of(ItemsRegistration.PRINCESS.get(),ItemsRegistration.QUEEN.get(),ItemsRegistration.DRONE.get())){
            var state=net.minecraft.world.level.block.Blocks.COMPOSTER.defaultBlockState();level.setBlockAndUpdate(pos,state);
            var stack=new ItemStack(item,2);var result=net.minecraft.world.level.block.ComposterBlock.insertItem(null,state,level,stack,pos);
            h.assertTrue(result.getValue(net.minecraft.world.level.block.ComposterBlock.LEVEL)==1&&stack.getCount()==1,"bee composting adds exactly one layer and consumes one item");
        }
        h.succeed();
    }
    public static void cells(GameTestHelper h) {
        var level=h.getLevel();var pos=h.absolutePos(new BlockPos(2,1,2));
        for(var block:java.util.List.of(BlocksRegistration.MELLARIUM_ENERGY_CELL.get(),BlocksRegistration.GYROFUGE_ENERGY_CELL.get())){
            level.setBlockAndUpdate(pos,block.defaultBlockState());var entity=level.getBlockEntity(pos);
            var energy=entity instanceof com.accbdd.complicated_bees.block.entity.mellarium.MellariumEnergyCellBlockEntity m?m.getEnergy():((com.accbdd.complicated_bees.block.entity.gyrofuge.GyrofugeEnergyCellBlockEntity)entity).getEnergy();
            energy.restoreStored(1234);
            var drops=net.minecraft.world.level.block.Block.getDrops(level.getBlockState(pos),level,pos,entity);
            h.assertTrue(drops.size()==1&&drops.getFirst().is(block.asItem()),"charged cell drops its item");
            h.assertTrue(PortData.blockTag(drops.getFirst()).getIntOr("energy",-1)==1234,"charged cell retains stored energy in typed block data");
        }
        h.succeed();
    }
}
