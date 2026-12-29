package net.mehvahdjukaar.vista_aero.common.antenna;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class AntennaFrequencySlot extends ValueBoxTransform.Sided {

    @Override
    protected Vec3 getSouthLocation() {
        return VecHelper.voxelSpace(8, 8, 15.5);
    }

    @Override
    public Vec3 getLocalOffset(final LevelAccessor level, final BlockPos pos, final BlockState state) {
        return super.getLocalOffset(level, pos, state)
                .add(Vec3.atLowerCornerOf(state.getValue(BroadcastAntennaBlock.FACING).getNormal()).scale(-6 / 16f));
    }

    @Override
    public void rotate(final LevelAccessor level, final BlockPos pos, final BlockState state, final PoseStack ms) {
        if (!this.getSide().getAxis().isHorizontal()) {
            TransformStack.of(ms)
                    .rotateYDegrees(AngleHelper.horizontalAngle(state.getValue(BroadcastAntennaBlock.FACING)) + 180);
        }
        super.rotate(level, pos, state, ms);
    }

    @Override
    public boolean testHit(final LevelAccessor level, final BlockPos pos, final BlockState state, final Vec3 localHit) {
        final Vec3 offset = this.getLocalOffset(level, pos, state);
        if (offset == null) {
            return false;
        }
        return localHit.distanceTo(offset) < this.scale / 1.5f;
    }

    @Override
    public float getScale() {
        return .35f;
    }

    @Override
    protected boolean isSideActive(final BlockState state, final Direction direction) {
        return direction.getAxis() != state.getValue(BroadcastAntennaBlock.FACING).getAxis();
    }

}
