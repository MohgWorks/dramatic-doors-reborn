package com.mohgworks.dramaticdoors.neoforge;

import com.mohgworks.dramaticdoors.Common;
import com.mohgworks.dramaticdoors.DramaticDoors;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(DramaticDoors.MOD_ID)
public class DramaticDoorsNeoForge {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DramaticDoors.MOD_ID);

    public DramaticDoorsNeoForge(IEventBus modBus) {
        // The shared code registers straight into the vanilla registries, which are open while RegisterEvent runs.
        modBus.addListener(EventPriority.HIGHEST, (RegisterEvent event) -> DramaticDoors.register());
        TABS.register(Common.TAB_KEY.identifier().getPath(), () -> CreativeModeTab.builder()
                .title(Common.TAB_TITLE)
                .icon(Common::tabIcon)
                .displayItems((parameters, output) -> Common.fillTab(output::accept))
                .build());
        TABS.register(modBus);
    }
}
