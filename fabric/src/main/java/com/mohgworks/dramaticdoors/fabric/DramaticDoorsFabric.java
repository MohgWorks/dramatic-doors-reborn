package com.mohgworks.dramaticdoors.fabric;

import com.mohgworks.dramaticdoors.Common;
import com.mohgworks.dramaticdoors.DramaticDoors;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class DramaticDoorsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        DramaticDoors.register();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Common.TAB_KEY, FabricCreativeModeTab.builder()
                .title(Common.TAB_TITLE)
                .icon(Common::tabIcon)
                .displayItems((parameters, output) -> Common.fillTab(output::accept))
                .build());
    }
}
