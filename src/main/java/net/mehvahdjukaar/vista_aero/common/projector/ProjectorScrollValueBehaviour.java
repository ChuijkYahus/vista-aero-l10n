package net.mehvahdjukaar.vista_aero.common.projector;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.blockEntity.behaviour.*;
import com.simibubi.create.foundation.utility.CreateLang;
import net.mehvahdjukaar.vista.common.projector.ProjectorBlock;
import net.mehvahdjukaar.vista.common.projector.ProjectorBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

//copied from ScrollValueBehaviour
public class ProjectorScrollValueBehaviour implements ValueSettingsBehaviour {

    protected final ProjectorBlockEntity blockEntity;
    ValueBoxTransform slotPositioning;

    int min = 0;
    protected int max = 1;
    public int value;
    public Component label;
    Consumer<Integer> callback;

    public ProjectorScrollValueBehaviour(Component label, ProjectorBlockEntity be, ValueBoxTransform slot,
                                         int value, Consumer<Integer> callback) {
        this.blockEntity = be;
        this.label = label;
        this.slotPositioning = slot;
        this.value = value;
        this.callback = callback;
    }

    @Nullable
    public static ProjectorScrollValueBehaviour get(ProjectorBlockEntity be, Direction side) {
        FrontAndTop orientation = be.getBlockState().getValue(ProjectorBlock.ORIENTATION);
        if (side == orientation.front())
            return null;

        ValueBoxTransform slot = new CenteredSideValueBoxTransform().fromSide(side);
        if (side == orientation.front().getOpposite())
            return new ProjectorScrollValueBehaviour(Component.translatable("vista_aero.gui.projector.fov"), be, slot,
                    Math.round(be.getFov()), be::setFov)
                    .between(ProjectorBlockEntity.MIN_FOV, ProjectorBlockEntity.MAX_FOV);
        if (side.getAxis() == orientation.top().getAxis())
            return new Angle(Component.translatable("vista_aero.gui.projector.yaw"), be, slot,
                    be.getYaw(), be::setYaw, "\u2192", "\u2190");
        return new Angle(Component.translatable("vista_aero.gui.projector.pitch"), be, slot,
                be.getPitch(), be::setPitch, "\u2191", "\u2193");
    }

    public ProjectorScrollValueBehaviour between(int min, int max) {
        this.min = min;
        this.max = max;
        return this;
    }

    public void setValue(int value) {
        value = Mth.clamp(value, min, max);
        if (value == this.value)
            return;
        this.value = value;
        callback.accept(value);
    }

    public int getValue() {
        return value;
    }

    public String formatValue() {
        return getValue() + CreateLang.translateDirect("generic.unit.degrees")
                .getString();
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public boolean testHit(Vec3 hit) {
        BlockState state = blockEntity.getBlockState();
        Vec3 localHit = hit.subtract(Vec3.atLowerCornerOf(blockEntity.getBlockPos()));
        return slotPositioning.testHit(blockEntity.getLevel(), blockEntity.getBlockPos(), state, localHit);
    }

    @Override
    public ValueBoxTransform getSlotPositioning() {
        return slotPositioning;
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        return new ValueSettingsBoard(label, max, 15, ImmutableList.of(CreateLang.translateDirect("generic.unit.degrees")),
                new ValueSettingsFormatter(this::formatSettings));
    }

    public MutableComponent formatSettings(ValueSettings settings) {
        return CreateLang.number(Math.max(min, settings.value()))
                .add(CreateLang.translateDirect("generic.unit.degrees"))
                .component();
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlDown) {
        if (valueSetting.equals(getValueSettings()))
            return;
        setValue(valueSetting.value());
        playFeedbackSound();
    }

    @Override
    public ValueSettings getValueSettings() {
        return new ValueSettings(0, value);
    }

    protected void playFeedbackSound() {
        Level world = blockEntity.getLevel();
        world.playSound(null, blockEntity.getBlockPos(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.25f, 2f);
        world.playSound(null, blockEntity.getBlockPos(), SoundEvents.NOTE_BLOCK_IRON_XYLOPHONE.value(), SoundSource.BLOCKS, 0.03f, 1.125f);
    }

    //same as aero GimbalSensorScrollValueBehaviour
    public static class Angle extends ProjectorScrollValueBehaviour {

        private final String positive;
        private final String negative;

        public Angle(Component label, ProjectorBlockEntity be, ValueBoxTransform slot, int value,
                     Consumer<Integer> callback, String positive, String negative) {
            super(label, be, slot, value, callback);
            this.positive = positive;
            this.negative = negative;
            this.between(-ProjectorBlockEntity.MAX_SKEW, ProjectorBlockEntity.MAX_SKEW);
        }

        @Override
        public ValueSettingsBoard createBoard(final Player player, final BlockHitResult hitResult) {
            final ImmutableList<Component> rows = ImmutableList.of(Component.literal(positive)
                            .withStyle(ChatFormatting.BOLD),
                    Component.literal(negative)
                            .withStyle(ChatFormatting.BOLD));
            return new ValueSettingsBoard(this.label, this.max, 15, rows, new ValueSettingsFormatter(this::formatSettings));
        }

        @Override
        public void setValueSettings(final Player player, final ValueSettings valueSetting, final boolean ctrlHeld) {
            final int value = Math.max(0, valueSetting.value());
            if (!valueSetting.equals(this.getValueSettings()))
                this.playFeedbackSound();
            this.setValue(valueSetting.row() == 0 ? value : -value);
        }

        @Override
        public ValueSettings getValueSettings() {
            return new ValueSettings(this.getValue() < 0 ? 1 : 0, Math.abs(this.getValue()));
        }

        @Override
        public MutableComponent formatSettings(final ValueSettings settings) {
            return CreateLang.number(Math.max(0, Math.abs(settings.value())))
                    .add(CreateLang.translateDirect("generic.unit.degrees"))
                    .component();
        }
    }

}
