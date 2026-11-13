package com.accbdd.complicated_bees.block.entity.mellarium;

import com.accbdd.complicated_bees.bees.BeeHousingModifier;
import com.accbdd.complicated_bees.block.entity.AdaptedItemHandler;
import com.accbdd.complicated_bees.recipe.TempUnitRecipe;
import com.accbdd.complicated_bees.registry.BlockEntitiesRegistration;
import com.accbdd.complicated_bees.registry.EsotericRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.state.BlockState;
import com.accbdd.complicated_bees.port.ItemAccess;
import com.accbdd.complicated_bees.port.ItemStackHandler;
import com.accbdd.complicated_bees.port.ContainerItems;
import com.accbdd.complicated_bees.port.MachineInput;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class MellariumTempUnitBlockEntity extends AbstractMellariumBlockEntity implements IMellariumModifier, IMellariumTickable {
    private static final String ITEMS_TAG = "Items";
    private final ItemStackHandler items;
    private final ItemAccess itemHandler;
    private final com.accbdd.complicated_bees.port.PortRecipes.Check<RecipeInput, TempUnitRecipe> quickCheck;

    public MellariumTempUnitBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BlockEntitiesRegistration.MELLARIUM_TEMP_UNIT_BLOCK_ENTITY.get(), pPos, pBlockState);
        items = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return hasRecipe(stack);
            }
        };
        itemHandler = new AdaptedItemHandler(items);
        this.quickCheck = com.accbdd.complicated_bees.port.PortRecipes.createCheck(EsotericRegistration.TEMP_UNIT_RECIPE.get());
    }

    private boolean hasRecipe(ItemStack stack) {
        Optional<RecipeHolder<TempUnitRecipe>> recipeCheck = quickCheck.getRecipeFor(new MachineInput(new ContainerItems(new SimpleContainer(stack))), getLevel());
        return recipeCheck.isPresent();
    }

    @Override
    protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider registries) {
        super.saveAdditional(pTag, registries);
        pTag.put(ITEMS_TAG, items.serializeNBT(registries));
    }

    @Override
    public void loadAdditional(CompoundTag pTag, HolderLookup.Provider registries) {
        super.loadAdditional(pTag, registries);
        if (pTag.contains(ITEMS_TAG))
            items.deserializeNBT(registries, pTag.getCompoundOrEmpty(ITEMS_TAG));
    }

    @Override
    public BeeHousingModifier getModifier() {
        ItemStack stack = items.getStackInSlot(0);
        if (hasRecipe(stack)) {
            return new BeeHousingModifier.Builder().temperature(quickCheck.getRecipeFor(new MachineInput(new ContainerItems(new SimpleContainer(stack))), getLevel()).get().value().tempChange()).build();
        }
        return new BeeHousingModifier();
    }

    @Override
    public void onBeeTick() {
        ItemStack stack = items.getStackInSlot(0);
        if (hasRecipe(stack)) {
            if (level.getRandom().nextFloat() < quickCheck.getRecipeFor(new MachineInput(new ContainerItems(new SimpleContainer(stack))), getLevel()).get().value().useChance()) {
                getLogic().getController().ifPresent(controller -> {
                    if (!com.accbdd.complicated_bees.port.NativeFuel.remainder(stack).isEmpty()) {
                        items.setStackInSlot(0, com.accbdd.complicated_bees.port.NativeFuel.remainder(stack));
                        controller.getLogic().clearConditionCache();
                        controller.getLogic().checkConditions();
                    } else {
                        stack.shrink(1);
                        if (stack.isEmpty()) {
                            controller.getLogic().clearConditionCache();
                            controller.getLogic().checkConditions();
                        }
                    }
                });
            }
        }
    }

    public ItemAccess getItemHandler() {
        return itemHandler;
    }
}
