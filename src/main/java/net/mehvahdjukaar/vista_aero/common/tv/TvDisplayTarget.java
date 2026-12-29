package net.mehvahdjukaar.vista_aero.common.tv;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import net.mehvahdjukaar.vista.common.tv.TVBlock;
import net.mehvahdjukaar.vista.common.tv.TVBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class TvDisplayTarget extends DisplayTarget {

    @Override
    public void acceptText(int line, List<MutableComponent> text, DisplayLinkContext context) {
        BlockPos pos = context.getTargetPos();
        BlockState state = context.level().getBlockState(pos);
        Object be;
        if (state.getBlock() instanceof TVBlock b) {
            be = b.getCableDevice(context.level(), pos, state);
        } else {
            be = context.getTargetBlockEntity();
        }
        if (be instanceof TVBlockEntity tv) {
            tv.setLinkedContent(context.blockEntity().getBlockPos(), new DisplayTextContent(List.copyOf(text), line));
        }
    }

    @Override
    public DisplayTargetStats provideStats(DisplayLinkContext context) {
        int rows = 8;
        if (context.level().isClientSide()) {
            rows = 3;
        }
        return new DisplayTargetStats(rows, 32, this); //TODO: probably wrong check with big tv
    }

    @Override
    public AABB getMultiblockBounds(LevelAccessor level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof TVBlock b && level instanceof Level l
                && (b.getCableDevice(l, pos, state) instanceof TVBlockEntity tv)) {
            return tv.getScreenBlocksBox();
        }
        return super.getMultiblockBounds(level, pos);
    }

    @Override
    public Component getLineOptionText(int line) {
        return Component.translatable("vista_aero.display_target.align_" + line);
    }
}
