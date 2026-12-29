package net.mehvahdjukaar.vista_aero.common.antenna;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

//stonel aero TorsionSpringScrollValueBehaviour
public class AntennaScrollValueBehaviour extends ScrollValueBehaviour {

    private final BroadcastAntennaBlockEntity antenna;

    public AntennaScrollValueBehaviour(final BroadcastAntennaBlockEntity be) {
        super(Component.translatable("vista_aero.gui.antenna.frequency"), be, new AntennaFrequencySlot());
        this.antenna = be;
    }

    @Override
    public ValueSettingsBoard createBoard(final Player player, final BlockHitResult hitResult) {
        return new ValueSettingsBoard(this.label, this.max, 32, ImmutableList.of(Component.literal("MHz")), new ValueSettingsFormatter(ValueSettings::format));
    }

    @Override
    public void setValue(int value) {
        //hack
        antenna.markLinkedChanged();
        super.setValue(value);
        antenna.markLinkedChanged();
    }

}
