package net.mehvahdjukaar.vista_aero.client.ponder;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.vista.VistaMod;
import net.mehvahdjukaar.vista_aero.VistaAero;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public class VistaAeroPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VistaAero.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(VistaMod.TV.getId(), VistaAero.CASSETTE_PLAYER.getId())
                .addStoryBoard("television_intro", TelevisionScenes::intro);
        helper.forComponents(VistaMod.TV.getId(), VistaAero.CASSETTE_PLAYER.getId(), VistaAero.BROADCAST_ANTENNA.getId(),
                        VistaAero.VIDEO_CABLE_CONNECTOR.getId(), VistaAero.VIDEO_CABLE.getId())
                .addStoryBoard("television", TelevisionScenes::tempGeneric);
        helper.forComponents(((RegSupplier<Block>) VistaMod.VIEWFINDER).getId())
                .addStoryBoard("video_camera", TelevisionScenes::videoCamera);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.addToTag(AllCreatePonderTags.DISPLAY_TARGETS)
                .add(VistaMod.TV.getId())
                .add(VistaMod.PROJECTOR.getId());
    }

}
