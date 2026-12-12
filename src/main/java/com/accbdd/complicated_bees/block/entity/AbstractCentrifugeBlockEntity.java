package com.accbdd.complicated_bees.block.entity;

import com.accbdd.complicated_bees.bees.Product;
import com.accbdd.complicated_bees.recipe.CentrifugeRecipe;
import com.accbdd.complicated_bees.registry.EsotericRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import com.accbdd.complicated_bees.port.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.Stack;

public abstract class AbstractCentrifugeBlockEntity extends com.accbdd.complicated_bees.port.PortBlockEntity implements ICentrifuge {
    public static final String ITEMS_INPUT_TAG = "input_items";
    public static final String ITEMS_OUTPUT_TAG = "output_items";
    public static final String ITEMS_UPGRADE_TAG = "upgrade_items";

    protected ItemStackHandler inputItems = createInputHandler();
    protected ItemStackHandler outputItems = createOutputHandler();
    protected ItemStackHandler upgradeItems = createUpgradeHandler();
    protected IEnergyStorage energyStorage = createEnergyStorage();

    public final Stack<ItemStack> outputBuffer = new Stack<>();
    public static final String OUTPUT_BUFFER_TAG = "output_buffer";

    private final ContainerData data;

    private final com.accbdd.complicated_bees.port.PortRecipes.Check<RecipeInput, CentrifugeRecipe> quickCheck;

    private int progress;
    private int maxProgress;
    private int activeUsage;
    private int idleUsage;
    private int energyUsage;
    private boolean isCrafting;

    public AbstractCentrifugeBlockEntity(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
        super(blockEntityType, pos, blockState);
        this.quickCheck = com.accbdd.complicated_bees.port.PortRecipes.createCheck(EsotericRegistration.CENTRIFUGE_RECIPE.get());
        this.activeUsage = getActiveEnergyUsage();
        this.idleUsage = getIdleEnergyUsage();
        this.maxProgress = getMaxProgress();
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> AbstractCentrifugeBlockEntity.this.progress;
                    case 1 -> getMaxProgress();
                    case 2 -> getEnergyUsage();
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> AbstractCentrifugeBlockEntity.this.progress = value;
                    case 1 -> setMaxProgress(value);
                    case 2 -> setEnergyUsage(value);
                }
            }

            @Override
            public int getCount() {
                return 3;
            }
        };
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(ITEMS_INPUT_TAG, inputItems.serializeNBT(registries));
        tag.put(ITEMS_OUTPUT_TAG, outputItems.serializeNBT(registries));
        tag.put(ITEMS_UPGRADE_TAG, upgradeItems.serializeNBT(registries));
        ListTag bufferTag = new ListTag();
        for (ItemStack stack : outputBuffer) {
            if (!stack.isEmpty()) {
                bufferTag.add(com.accbdd.complicated_bees.port.PortData.saveStack(stack,registries));
            }
        }
        tag.put(OUTPUT_BUFFER_TAG, bufferTag);
        tag.putInt("processing_progress", progress);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(ITEMS_INPUT_TAG)) {
            inputItems.deserializeNBT(registries, tag.getCompoundOrEmpty(ITEMS_INPUT_TAG));
        }
        if (tag.contains(ITEMS_OUTPUT_TAG)) {
            outputItems.deserializeNBT(registries, tag.getCompoundOrEmpty(ITEMS_OUTPUT_TAG));
        }
        progress = Math.max(0, tag.getIntOr("processing_progress", 0));
        outputBuffer.clear();
        if (tag.contains(OUTPUT_BUFFER_TAG)) {
            for (Tag itemCompound : tag.getListOrEmpty(OUTPUT_BUFFER_TAG)) {
                outputBuffer.add(com.accbdd.complicated_bees.port.PortData.loadStack(registries, (CompoundTag) itemCompound));
            }
        }
        if (tag.contains(ITEMS_UPGRADE_TAG)) {
            upgradeItems.deserializeNBT(registries, tag.getCompoundOrEmpty(ITEMS_UPGRADE_TAG));
        }
    }

    public void tickServer() {
        if (!outputBuffer.empty()) {
            tryEmptyBuffer();
        }

        if (energyStorage == null)
            return;

        energyStorage.extractEnergy(getIdleEnergyUsage(), false);

        if (!getCurrentlyProcessing().isEmpty() && outputBuffer.empty()) {
            if (energyStorage.getEnergyStored() >= getActiveEnergyUsage()) {
                isCrafting = true;
                energyStorage.extractEnergy(getActiveEnergyUsage(), false);
                progress++;
                setChanged();
                if (progress >= getMaxProgress()) {
                    for (ItemStack stack : getCurrentlyProcessing()) {
                        craftItem(stack);
                    }
                    setProgress(0);
                }
            } else {
                lowerProgress();
            }
        } else { //no stacks being processed or output buffer has stuff in it
            lowerProgress();
        }
    }

    private void lowerProgress() {
        isCrafting = false;
        if (progress > 0) {
            progress--;
            setChanged();
        }
    }

    private void tryEmptyBuffer() {
        while (!outputBuffer.empty()) {
            ItemStack next = outputBuffer.pop();
            next = ItemHandlerHelper.insertItem(outputItems, next, false);
            if (next.isEmpty()) {
                setChanged();
            } else {
                addToOutputBuffer(next);
                break;
            }
        }
    }

    @Nullable
    public CentrifugeRecipe getRecipe(ItemStack stack) {
        Optional<RecipeHolder<CentrifugeRecipe>> recipeCheck = quickCheck.getRecipeFor(getWrapper(stack), getLevel());
        return recipeCheck.map(RecipeHolder::value).orElse(null);
    }

    /**
     * @param stack shrinks the given stack and adds its recipe output to the output buffer
     */
    private void craftItem(ItemStack stack) {
        CentrifugeRecipe recipe = getRecipe(stack);
        if (recipe == null)
            return;
        List<Product> products = getRecipe(stack).outputs();
        stack.shrink(1);

        for (Product product : products) {
            addToOutputBuffer(product.getStackResult(getOutputMod()));
        }
    }


    /**
     * @param stack a stack to add to the output buffer
     */
    private void addToOutputBuffer(@Nullable ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            outputBuffer.push(stack);
        }
    }

    public RecipeWrapper getWrapper(ItemStack stack) {
        return new RecipeWrapper(new ItemStackHandler(NonNullList.of(ItemStack.EMPTY, stack)));
    }

    /**
     * @return the internal handler for input items
     */
    protected abstract ItemStackHandler createInputHandler();

    /**
     * @return the internal handler for output items
     */
    protected abstract ItemStackHandler createOutputHandler();

    /**
     * @return the internal handler for upgrade items
     */
    protected abstract ItemStackHandler createUpgradeHandler();

    /**
     * @return the internal handler for energy storage
     */
    protected abstract IEnergyStorage createEnergyStorage();

    /**
     * @return a list of stacks this centrifuge is currently processing. should be empty if there are no recipes found
     */
    public abstract List<ItemStack> getCurrentlyProcessing();

    /**
     * @return a modifier to product chances
     */
    public abstract float getOutputMod();

    @Override
    public int getMaxProgress() {
        return maxProgress;
    }

    @Override
    public void setMaxProgress(int maxProgress) {
        this.maxProgress = maxProgress;
    }

    @Override
    public int getProgress() {
        return progress;
    }

    @Override
    public void setProgress(int progress) {
        this.progress = progress;
    }

    @Override
    public int getActiveEnergyUsage() {
        return activeUsage;
    }

    @Override
    public int getIdleEnergyUsage() {
        return idleUsage;
    }

    @Override
    public int getEnergyUsage() {
        return energyUsage;
    }

    @Override
    public boolean isCrafting() {
        return isCrafting;
    }

    @Override
    public void setActiveEnergyUsage(int value) {
        this.activeUsage = value;
    }

    @Override
    public void setIdleEnergyUsage(int value) {
        this.idleUsage = value;
    }

    @Override
    public void setEnergyUsage(int value) {
        this.energyUsage = value;
    }

    public ContainerData getData() {
        return data;
    }
}
