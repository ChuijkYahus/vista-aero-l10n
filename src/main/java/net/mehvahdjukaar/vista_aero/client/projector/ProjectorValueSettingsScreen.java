package net.mehvahdjukaar.vista_aero.client.projector;

import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour.ValueSettings;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsScreen;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.vista_aero.network.ServerBoundProjectorValueSettingsPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.function.Consumer;

public class ProjectorValueSettingsScreen extends ValueSettingsScreen {

    private final BlockPos pos;
    private final Direction side;

    public ProjectorValueSettingsScreen(BlockPos pos, ValueSettingsBoard board, ValueSettings valueSettings,
                                        Consumer<ValueSettings> onHover, Direction side) {
        super(pos, board, valueSettings, onHover, 0);
        this.pos = pos;
        this.side = side;
    }

    @Override
    protected void saveAndClose(double pMouseX, double pMouseY) {
        ValueSettings closest = getClosestCoordinate((int) pMouseX, (int) pMouseY);
        NetworkHelper.sendToServer(new ServerBoundProjectorValueSettingsPacket(pos, closest.row(), closest.value(), side,
                AllKeys.ctrlDown()));
        onClose();
    }

}
