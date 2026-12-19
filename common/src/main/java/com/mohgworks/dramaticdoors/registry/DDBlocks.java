package com.mohgworks.dramaticdoors.registry;

import com.mohgworks.dramaticdoors.DramaticDoors;
import com.mohgworks.dramaticdoors.block.CopperDoors;
import com.mohgworks.dramaticdoors.block.ShortDoorBlock;
import com.mohgworks.dramaticdoors.block.ShortWeatheringDoorBlock;
import com.mohgworks.dramaticdoors.block.TallDoorBlock;
import com.mohgworks.dramaticdoors.block.TallWeatheringDoorBlock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Registers a tall and a short version of every vanilla door. */
public final class DDBlocks {
    /** Vanilla door names (without "_door"), in creative-tab order. */
    public static final List<String> WOODS = List.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
            "mangrove", "cherry", "pale_oak", "poplar", "bamboo", "crimson", "warped");
    public static final List<String> METALS = List.of("iron",
            "copper", "exposed_copper", "weathered_copper", "oxidized_copper",
            "waxed_copper", "waxed_exposed_copper", "waxed_weathered_copper", "waxed_oxidized_copper");
    private static final List<WeatheringCopper.WeatherState> AGES = List.of(WeatheringCopper.WeatherState.UNAFFECTED,
            WeatheringCopper.WeatherState.EXPOSED, WeatheringCopper.WeatherState.WEATHERED, WeatheringCopper.WeatherState.OXIDIZED);
    private static final List<String> COPPER = List.of("copper", "exposed_copper", "weathered_copper", "oxidized_copper");

    public static final Map<String, Block> TALL_DOORS = new LinkedHashMap<>();
    public static final Map<String, Block> SHORT_DOORS = new LinkedHashMap<>();
    public static final Map<String, Item> TALL_DOOR_ITEMS = new LinkedHashMap<>();
    public static final Map<String, Item> SHORT_DOOR_ITEMS = new LinkedHashMap<>();
    public static final List<Item> ALL_ITEMS = new ArrayList<>();

    private DDBlocks() {}

    public static List<String> allTypes() {
        List<String> all = new ArrayList<>(WOODS);
        all.addAll(METALS);
        return all;
    }

    public static void register() {
        for (String type : allTypes()) {
            DoorBlock vanilla = (DoorBlock) BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(type + "_door"));
            int age = COPPER.indexOf(type);
            if (age >= 0) {
                WeatheringCopper.WeatherState state = AGES.get(age);
                TALL_DOORS.put(type, block("tall_" + type + "_door", vanilla, p -> new TallWeatheringDoorBlock(vanilla.type(), state, p)));
                SHORT_DOORS.put(type, block("short_" + type + "_door", vanilla, p -> new ShortWeatheringDoorBlock(vanilla.type(), state, p)));
            } else {
                TALL_DOORS.put(type, block("tall_" + type + "_door", vanilla, p -> new TallDoorBlock(vanilla.type(), p)));
                SHORT_DOORS.put(type, block("short_" + type + "_door", vanilla, p -> new ShortDoorBlock(vanilla.type(), p)));
            }
        }
        for (int i = 0; i < COPPER.size(); i++) {
            String type = COPPER.get(i);
            if (i + 1 < COPPER.size()) {
                CopperDoors.NEXT.put(TALL_DOORS.get(type), TALL_DOORS.get(COPPER.get(i + 1)));
                CopperDoors.NEXT.put(SHORT_DOORS.get(type), SHORT_DOORS.get(COPPER.get(i + 1)));
            }
            CopperDoors.WAXED.put(TALL_DOORS.get(type), TALL_DOORS.get("waxed_" + type));
            CopperDoors.WAXED.put(SHORT_DOORS.get(type), SHORT_DOORS.get("waxed_" + type));
        }
        // Tall doors first, then short ones, so the creative tab reads in two neat runs.
        TALL_DOORS.forEach((type, block) -> TALL_DOOR_ITEMS.put(type, item(type, block)));
        SHORT_DOORS.forEach((type, block) -> SHORT_DOOR_ITEMS.put(type, item(type, block)));
    }

    private interface Factory {
        Block create(BlockBehaviour.Properties properties);
    }

    @SuppressWarnings("deprecation")
    private static Block block(String name, Block copyFrom, Factory factory) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DramaticDoors.id(name));
        // Legacy copy: strength, map colour, sound, push reaction and so on, but not the
        // vanilla door's loot table or name.
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofLegacyCopy(copyFrom).setId(key);
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.create(properties));
    }

    /** Nether woods do not burn; every other wooden door is furnace fuel like the vanilla ones. */
    public static boolean burns(String type) {
        return WOODS.contains(type) && !type.equals("crimson") && !type.equals("warped");
    }

    private static Item item(String type, Block block) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BuiltInRegistries.BLOCK.getKey(block));
        Item.Properties properties = new Item.Properties().setId(key).useBlockDescriptionPrefix();
        if (burns(type)) {
            properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE);
        }
        Item item = Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(block, properties));
        ALL_ITEMS.add(item);
        return item;
    }
}
