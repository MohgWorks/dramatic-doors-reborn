package com.mohgworks.dramaticdoors;

import com.mohgworks.dramaticdoors.registry.DDBlocks;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Shared bits the loader entrypoints hook up. */
public final class Common {
    public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, DramaticDoors.id("dramaticdoors"));
    public static final Component TAB_TITLE = Component.translatable("itemGroup.dramaticdoors");

    private Common() {}

    public static ItemStack tabIcon() {
        return new ItemStack(DDBlocks.TALL_DOOR_ITEMS.get("oak"));
    }

    public static void fillTab(Consumer<Item> output) {
        DDBlocks.ALL_ITEMS.forEach(output);
    }
}
