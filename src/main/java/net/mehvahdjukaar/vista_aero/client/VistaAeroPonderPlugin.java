package net.mehvahdjukaar.vista_aero.client;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.vista.VistaMod;
import net.mehvahdjukaar.vista_aero.VistaAero;
import net.minecraft.resources.ResourceLocation;

public class VistaAeroPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VistaAero.MOD_ID;
    }


    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.addToTag(AllCreatePonderTags.DISPLAY_TARGETS)
                .add(Utils.getID(VistaMod.TV.get()))
                .add(Utils.getID(VistaMod.PROJECTOR.get()));
    }

}
