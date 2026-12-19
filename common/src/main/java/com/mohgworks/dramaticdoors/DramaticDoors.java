package com.mohgworks.dramaticdoors;

import com.mohgworks.dramaticdoors.registry.DDBlocks;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public final class DramaticDoors {
    public static final String MOD_ID = "dramaticdoors";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static boolean registered;

    private DramaticDoors() {}

    /**
     * Registers every door into the vanilla registries. Fabric calls this from its initializer;
     * NeoForge calls it from the first RegisterEvent, while the registries are open.
     */
    public static void register() {
        if (registered) return;
        registered = true;
        DDBlocks.register();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
