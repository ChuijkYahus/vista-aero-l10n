package net.mehvahdjukaar.vista_aero.client.ponder;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.mehvahdjukaar.vista.common.tv.PowerState;
import net.mehvahdjukaar.vista.common.tv.TVBlock;
import net.mehvahdjukaar.vista.common.tv.TVBlockEntity;
import net.mehvahdjukaar.vista.configs.CommonConfigs;
import net.mehvahdjukaar.vista.integration.CompatHandler;
import net.mehvahdjukaar.vista_aero.integration.CompatObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

public class TelevisionScenes {

    public static void intro(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("television_intro", "Watching videos on Televisions");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();

        BlockPos tv = util.grid().at(2, 1, 2);
        BlockPos lever = tv.above();
        BlockPos generatorPos = tv.south();
        BlockPos player = util.grid().at(1, 1, 2);
        Selection largeCog = util.select().position(3, 0, 5);
        Selection kinetics = util.select().fromTo(2, 1, 3, 2, 1, 5);
        CreateSceneBuilder.WorldInstructions world = scene.world();

        BlockState generator = getGenerator(Direction.SOUTH);
        if (generator != null) {
            world.setBlock(generatorPos, generator, false);
            world.setKineticSpeed(util.select().position(generatorPos), -32);
        }

        //standard start pattern
        scene.idle(10);
        world.showSection(util.select().position(tv), Direction.DOWN);

        scene.idle(10);
        if (hasShaft(generator)) {
            world.showSection(largeCog, Direction.UP);
            world.showSection(kinetics, Direction.NORTH);
        } else if (generator != null) {
            world.showSection(util.select().position(generatorPos), Direction.NORTH);
        }
        world.showSection(util.select().position(lever), Direction.DOWN);
        world.showSection(util.select().position(player), Direction.EAST);
        scene.idle(10);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Televisions show the output of any video source next to them")
                .pointAt(util.vector().blockSurface(player, Direction.NORTH))
                .placeNearTarget();
        scene.idle(20);

        world.toggleRedstonePower(util.select().position(lever));
        world.modifyBlock(tv, s -> s.setValue(TVBlock.POWER_STATE, PowerState.DIRECT), false);
        scene.effects().indicateRedstone(lever);
        scene.idle(70);
        scene.markAsFinished();
    }

    public static void tempGeneric(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("television", "Video System");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();

        BlockPos p = util.grid().at(6, 1, 1);
        Selection largeCog = util.select().position(7, 0, 2);
        Selection cog = util.select().position(7, 1, 1);
        BlockState generator = getGenerator(Direction.EAST);
        if (generator != null) {
            scene.world().setBlock(p, generator, false);
            scene.world().setKineticSpeed(util.select().position(p), 32);
            scene.world().modifyBlockEntity(util.grid().at(5, 1, 1), TVBlockEntity.class,
                    tv -> {
                        tv.setHasEnergy(true);
                        tv.clientSideUpdateWhenChanged(tv.getLevel().registryAccess());
                    });
        }
        scene.idle(10);
        scene.world().showSection(util.select().layersFrom(1).substract(cog), Direction.DOWN);
        if (hasShaft(generator)) {
            scene.world().showSection(largeCog, Direction.UP);
            scene.world().showSection(cog, Direction.DOWN);
        }
        scene.idle(60);
    }

    @Nullable
    private static BlockState getGenerator(Direction shaftSide) {
        return switch (CommonConfigs.getPowerSource()) {
            case TFMG ->
                    CompatObjects.TFMG_GENERATOR.get().defaultBlockState().setValue(BlockStateProperties.FACING, shaftSide);
            case FORGE_ENERGY -> getForgeEnergyGenerator(shaftSide);
            default -> null;
        };
    }

    @Nullable
    private static BlockState getForgeEnergyGenerator(Direction shaftSide) {
        if (CompatHandler.CREATE_ADDITION) {
            return CompatObjects.ALTERNATOR.get().defaultBlockState().setValue(BlockStateProperties.FACING, shaftSide);
        }
        //generrators of these are huge multiblocks..
        if (CompatHandler.POWER_GRID) return CompatObjects.POWER_GRID_BATTERY.get().defaultBlockState();
        if (CompatHandler.ELECTRO_ENERGETICS) {
            return CompatObjects.CREATIVE_BATTERY.get().defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP);
        }
        return null;
    }

    private static boolean hasShaft(@Nullable BlockState generator) {
        return generator != null && generator.getBlock() instanceof DirectionalKineticBlock;
    }
}
