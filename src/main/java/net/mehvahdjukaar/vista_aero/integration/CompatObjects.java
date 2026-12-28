package net.mehvahdjukaar.vista_aero.integration;

import net.mehvahdjukaar.moonlight.api.misc.OptRegSupplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class CompatObjects {
    public static final OptRegSupplier<Block> TFMG_GENERATOR = builtin("tfmg:generator", Registries.BLOCK);
    public static final OptRegSupplier<Block> ALTERNATOR = builtin("createaddition:alternator", Registries.BLOCK);
    public static final OptRegSupplier<Block> POWER_GRID_BATTERY = builtin("powergrid:battery", Registries.BLOCK);
    public static final OptRegSupplier<Block> CREATIVE_BATTERY = builtin("electroenergetics:creative_battery", Registries.BLOCK);
    public static final OptRegSupplier<Item> GOGGLES = builtin("create:goggles", Registries.ITEM);
    public static final OptRegSupplier<Item> ENDERMAN_HEAD = builtin("supplementaries:enderman_head", Registries.ITEM);

    private static <T> OptRegSupplier<@Nullable T> builtin(String name, ResourceKey<Registry<T>> registry) {
        return OptRegSupplier.of(ResourceLocation.tryParse(name), registry);
    }

}
