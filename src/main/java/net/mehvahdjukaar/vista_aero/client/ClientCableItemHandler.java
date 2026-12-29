package net.mehvahdjukaar.vista_aero.client;

import dev.ryanhcode.sable.Sable;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.theme.Color;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.vista_aero.VistaAero;
import net.mehvahdjukaar.vista_aero.common.cable.CablePlugBlockEntity;
import net.mehvahdjukaar.vista_aero.common.cable.VideoCableItem;
import net.mehvahdjukaar.vista_aero.network.ServerBoundLinkCablePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

//aero rope coupling one
public class ClientCableItemHandler {

    //uff awt colors might give issues on mac
    public static int SUCCESS_LIME = new Color(158, 222, 115).getRGB();
    public static int NUH_UH_RED = new Color(255, 113, 113).getRGB();
    public static int PERCHANCE_ORANGE = new Color(255, 201, 102).getRGB();

    //client side last clickedpos
    @Nullable
    private static BlockPos pendingPos;
    private static Direction pendingSide;

    public static void clearPendingPos() {
        pendingPos = null;
        pendingSide = Direction.UP;
    }

    public static void onUse(UseOnContext context, CablePlugBlockEntity be) {
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        Direction side = be.getPlugSideAt(context.getClickLocation());

        if (pendingPos == null) {
            if (be.getFreePlug(side) == -1) {
                VideoCableItem.fail(player, "full");
            } else {
                pendingPos = pos;
                pendingSide = side;
                player.playSound(VistaAero.CABLE_CONNECT_SOUND.get(), 1f, 1f);
            }
            return;
        }
        if (pendingPos.equals(pos)) {
            pendingPos = null;
            return;
        }

        String error = VideoCableItem.getLinkError(context.getLevel(), pendingPos, pendingSide, pos, side);
        if (error != null) {
            VideoCableItem.fail(player, error);
            return;
        }

        NetworkHelper.sendToServer(new ServerBoundLinkCablePacket(pendingPos, pendingSide, pos, side, context.getHand()));
        pendingPos = null;
    }

    public static void tick() {

        final Player player = Minecraft.getInstance().player;
        final Level level = Minecraft.getInstance().level;

        if (player == null || level == null)
            return;
        if (Minecraft.getInstance().screen != null)
            return;

        for (final InteractionHand hand : InteractionHand.values()) {
            final ItemStack heldItem = player.getItemInHand(hand);

            if (!heldItem.is(VistaAero.VIDEO_CABLE.get()))
                continue;

            final BlockPos firstBlock = pendingPos;
            if (firstBlock == null)
                continue;
            //why create doesnt do this?
            if (!(level.getBlockEntity(firstBlock) instanceof CablePlugBlockEntity s) ||
                    s.getFreePlug(pendingSide) == -1) {
                pendingPos = null;
                continue;
            }

            final HitResult rayTrace = Minecraft.getInstance().hitResult;

            if (rayTrace instanceof final BlockHitResult hitResult) {
                final BlockPos hitBlock =  hitResult.getBlockPos();
                final Vec3 firstPoint = s.getPreviewPoint(pendingSide);

                Vec3 target = hitResult.getLocation();
                double dist = VideoCableItem.getCableLength(level, firstPoint, target);
                boolean inRange = dist < VideoCableItem.MAX_LENGTH;
                boolean valid = false;

                if (inRange && !hitBlock.equals(firstBlock) && level.getBlockEntity(hitBlock) instanceof CablePlugBlockEntity other) {
                    Direction side = other.getPlugSideAt(target);
                    valid = VideoCableItem.getLinkError(level, firstBlock, pendingSide, hitBlock, side) == null;
                    if (valid) target = other.getPreviewPoint(side);
                }

                int rgb = inRange ? PERCHANCE_ORANGE : NUH_UH_RED;
                final Color color = new Color(valid ? SUCCESS_LIME : rgb);
                showPoint("FirstCableAttachmentPoint", firstPoint, color, 1 / 3f);

                final Vec3 globalFirstPoint = Sable.HELPER.projectOutOfSubLevel(level, firstPoint);
                Vec3 globalTarget = Sable.HELPER.projectOutOfSubLevel(level, target);

                if (valid) {
                    showPoint("SecondCableAttachmentPoint", target, color, 1 / 3f);

                    final double points = Math.floor(globalFirstPoint.distanceTo(globalTarget));
                    final Vec3 backwardsDiff = globalFirstPoint.subtract(globalTarget).normalize();
                    for (int i = 0; i < points; i++) {
                        showPoint("CablePoint" + i, globalTarget.add(backwardsDiff.scale(i)), color, 1 / 8f);
                    }
                } else if (!inRange) {
                    globalTarget = globalFirstPoint.lerp(globalTarget, (VideoCableItem.MAX_LENGTH - 0.5) / dist);
                    showPoint("SecondCableAttachmentPoint", globalTarget, color, 1 / 3f);
                }

                final DustParticleOptions data = new DustParticleOptions(color.asVectorF(), 1);
                for (int i = 0; i < 4; i++) {
                    final Vec3 vec = globalFirstPoint.lerp(globalTarget, level.random.nextFloat());
                    level.addParticle(data, vec.x, vec.y, vec.z, 0, 0, 0);
                }
            }
            return;
        }
        pendingPos = null;
    }

    private static void showPoint(String key, Vec3 pos, Color color, float width) {
        Outliner.getInstance().chaseAABB(key, new AABB(pos, pos))
                .colored(color)
                .lineWidth(width)
                .disableLineNormals();
    }

}
