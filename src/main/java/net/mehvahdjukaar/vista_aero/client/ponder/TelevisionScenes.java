package net.mehvahdjukaar.vista_aero.client.ponder;

import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.WorldInstructions;
import net.mehvahdjukaar.vista.common.tv.PowerState;
import net.mehvahdjukaar.vista.common.tv.TVBlock;
import net.mehvahdjukaar.vista.common.tv.TVBlockEntity;
import net.mehvahdjukaar.vista.configs.CommonConfigs;
import net.mehvahdjukaar.vista_aero.integration.CompatObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class TelevisionScenes {

    public static void intro(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("television_intro", "Watching videos on Televisions");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();

        BlockPos tv = util.grid().at(2, 1, 2);
        BlockPos lever = tv.above();
        BlockPos generatorPos = tv.south();
        BlockPos player = util.grid().at(1, 1, 2);
        WorldInstructions world = scene.world();

        //standard start pattern
        scene.idle(10);
        world.showSection(util.select().position(tv), Direction.DOWN);

        scene.idle(10);
        Block generator = getGenerator();
        if (generator != null) {
            world.setBlock(generatorPos, generator.defaultBlockState(), false);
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

    public static void tempGeneric(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("television", "Video System");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();

        Block generator = getGenerator();
        if (generator != null) {
            scene.world().setBlock(util.grid().at(6, 1, 1), generator.defaultBlockState(), false);
            scene.world().modifyBlockEntity(util.grid().at(5, 1, 1), TVBlockEntity.class,
                    tv -> {
                        tv.setHasEnergy(true);
                        tv.clientSideUpdateWhenChanged(tv.getLevel().registryAccess());
                    });
        }
        scene.idle(10);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(60);
    }

    @Nullable
    private static Block getGenerator() {
        return switch (CommonConfigs.getPowerSource()) {
            case TFMG -> CompatObjects.TFMG_CREATIVE_GENERATOR.get();
            case FORGE_ENERGY -> CompatObjects.CREATIVE_ENERGY.get();
            default -> null;
        };
    }
}
