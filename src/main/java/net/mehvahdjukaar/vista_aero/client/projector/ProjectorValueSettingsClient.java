package net.mehvahdjukaar.vista_aero.client.projector;

import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsInputHandler;
import net.createmod.catnip.gui.ScreenOpener;
import net.mehvahdjukaar.vista.common.projector.ProjectorBlockEntity;
import net.mehvahdjukaar.vista_aero.common.projector.ProjectorScrollValueBehaviour;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

//our ValueSettingsClient
public class ProjectorValueSettingsClient {

    public static int interactHeldTicks = -1;
    public static BlockPos interactHeldPos = null;
    public static Direction interactHeldFace = null;

    public static void cancelIfWarmupAlreadyStarted(PlayerInteractEvent.RightClickBlock event) {
        if (interactHeldTicks != -1 && event.getPos()
                .equals(interactHeldPos)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    public static void startInteractionWith(BlockPos pos, Direction side) {
        interactHeldTicks = 0;
        interactHeldPos = pos;
        interactHeldFace = side;
    }

    public static void cancelInteraction() {
        interactHeldTicks = -1;
    }

    public static void tick() {
        if (interactHeldTicks == -1)
            return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (!ValueSettingsInputHandler.canInteract(player)) {
            cancelInteraction();
            return;
        }
        if (!(mc.hitResult instanceof BlockHitResult blockHitResult) || !blockHitResult.getBlockPos()
                .equals(interactHeldPos)) {
            cancelInteraction();
            return;
        }
        if (!(mc.level.getBlockEntity(interactHeldPos) instanceof ProjectorBlockEntity be)) {
            cancelInteraction();
            return;
        }
        ProjectorScrollValueBehaviour valueSettingBehaviour = ProjectorScrollValueBehaviour.get(be, interactHeldFace);
        if (valueSettingBehaviour == null || !valueSettingBehaviour.testHit(blockHitResult.getLocation())) {
            cancelInteraction();
            return;
        }
        if (!mc.options.keyUse.isDown()) {
            cancelInteraction();
            return;
        }

        if (interactHeldTicks > 3)
            player.swinging = false;
        if (interactHeldTicks++ < 5)
            return;

        ScreenOpener.open(new ProjectorValueSettingsScreen(interactHeldPos, valueSettingBehaviour.createBoard(player, blockHitResult),
                valueSettingBehaviour.getValueSettings(), valueSettingBehaviour::newSettingHovered, interactHeldFace));
        interactHeldTicks = -1;
    }

}
