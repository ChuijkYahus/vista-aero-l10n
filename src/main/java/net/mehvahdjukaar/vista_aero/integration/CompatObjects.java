package net.mehvahdjukaar.vista_aero.integration;

import net.mehvahdjukaar.moonlight.api.misc.OptRegSupplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class CompatObjects {
    public static final OptRegSupplier<Block> TFMG_CREATIVE_GENERATOR = builtin("tfmg:creative_generator", Registries.BLOCK);
    public static final OptRegSupplier<Block> CREATIVE_ENERGY = builtin("createaddition:creative_energy", Registries.BLOCK);

    private static <T> OptRegSupplier<@Nullable T> builtin(String name, ResourceKey<Registry<T>> registry) {
        return OptRegSupplier.of(ResourceLocation.tryParse(name), registry);
    }

}
