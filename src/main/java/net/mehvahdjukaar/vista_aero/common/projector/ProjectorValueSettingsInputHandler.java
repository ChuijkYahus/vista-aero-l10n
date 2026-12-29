package net.mehvahdjukaar.vista_aero.common.projector;

import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsInputHandler;
import net.mehvahdjukaar.vista.common.projector.ProjectorBlockEntity;
import net.mehvahdjukaar.vista_aero.client.projector.ProjectorValueSettingsClient;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class ProjectorValueSettingsInputHandler {

    public static void onBlockActivated(PlayerInteractEvent.RightClickBlock event) {
        Level world = event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getEntity();

        if (!ValueSettingsInputHandler.canInteract(player) || player instanceof FakePlayer)
            return;
        if (!(world.getBlockEntity(pos) instanceof ProjectorBlockEntity be))
            return;

        if (event.getSide() == LogicalSide.CLIENT)
            ProjectorValueSettingsClient.cancelIfWarmupAlreadyStarted(event);

        if (event.isCanceled())
            return;

        BlockHitResult ray = event.getHitVec();
        if (ray == null)
            return;

        ProjectorScrollValueBehaviour behaviour = ProjectorScrollValueBehaviour.get(be, ray.getDirection());
        if (behaviour == null)
            return;
        if (!behaviour.testHit(ray.getLocation()))
            return;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (event.getSide() == LogicalSide.CLIENT)
            ProjectorValueSettingsClient.startInteractionWith(pos, ray.getDirection());
    }

}
