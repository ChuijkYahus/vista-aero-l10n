package net.mehvahdjukaar.vista_aero.client;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.mehvahdjukaar.vista.VistaMod;
import net.mehvahdjukaar.vista.common.tv.TVBlockEntity;
import net.mehvahdjukaar.vista.configs.CommonConfigs;
import net.mehvahdjukaar.vista_aero.VistaAero;
import net.mehvahdjukaar.vista_aero.integration.CompatObjects;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public class VistaAeroPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VistaAero.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(VistaMod.TV.getId(), VistaAero.CASSETTE_PLAYER.getId(), VistaAero.BROADCAST_ANTENNA.getId(),
                        VistaAero.VIDEO_CABLE_CONNECTOR.getId(), VistaAero.VIDEO_CABLE.getId())
                .addStoryBoard("television", VistaAeroPonderPlugin::television);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.addToTag(AllCreatePonderTags.DISPLAY_TARGETS)
                .add(VistaMod.TV.getId())
                .add(VistaMod.PROJECTOR.getId());
    }

    private static void television(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("television", "Television");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        Block generator = switch (CommonConfigs.getPowerSource()) {
            case TFMG -> CompatObjects.TFMG_CREATIVE_GENERATOR.get();
            case FORGE_ENERGY -> CompatObjects.CREATIVE_ENERGY.get();
            default -> null;
        };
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

}
