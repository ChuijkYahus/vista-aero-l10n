package net.mehvahdjukaar.vista_aero.network;

import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour.ValueSettings;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.vista.common.projector.ProjectorBlockEntity;
import net.mehvahdjukaar.vista_aero.VistaAero;
import net.mehvahdjukaar.vista_aero.common.projector.ProjectorScrollValueBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public record ServerBoundProjectorValueSettingsPacket(
        BlockPos pos, int row, int value, Direction side,
        boolean ctrlDown) implements Message {

    public static final TypeAndCodec<RegistryFriendlyByteBuf, ServerBoundProjectorValueSettingsPacket> CODEC = Message.makeType(
            VistaAero.res("c2s_projector_value_settings"), ServerBoundProjectorValueSettingsPacket::new);

    public ServerBoundProjectorValueSettingsPacket(FriendlyByteBuf buf) {
        this(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(), buf.readEnum(Direction.class), buf.readBoolean());
    }


    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeVarInt(this.row);
        buf.writeVarInt(this.value);
        buf.writeEnum(this.side);
        buf.writeBoolean(ctrlDown);
    }

    @Override
    public void handle(Context context) {
        if (context.getPlayer() instanceof ServerPlayer player) {
            if (player.isSpectator() || !player.mayBuild() || !player.canInteractWithBlock(pos, 20)) {
                return;
            }

            if (player.level().getBlockEntity(pos) instanceof ProjectorBlockEntity be) {
                ProjectorScrollValueBehaviour behaviour = ProjectorScrollValueBehaviour.get(be, side);
                if (behaviour != null) {
                    behaviour.setValueSettings(player, new ValueSettings(row, value), ctrlDown);
                }
            }
        }
    }


    @Override
    public Type<? extends CustomPacketPayload> type() {
        return CODEC.type();
    }

}
