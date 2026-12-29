package net.mehvahdjukaar.vista_aero.client.lens;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.api.equipment.goggles.IHaveHoveringInformation;
import com.simibubi.create.api.equipment.goggles.IProxyHoveringInformation;
import com.simibubi.create.content.equipment.goggles.GogglesItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GogglesLens extends RangefinderLens {

    public GogglesLens(int color) {
        super(color);
    }

    @Override
    public boolean isFor(ItemStack stack) {
        return stack.getItem() instanceof GogglesItem;
    }

    @Override
    protected void addInfo(List<Component> lines, Level level, @Nullable BlockPos pos, Component name, double dist) {
        if (pos == null) return;
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof IProxyHoveringInformation proxy) {
            pos = proxy.getInformationSource(level, pos, state);
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IHaveGoggleInformation goggle) goggle.addToGoggleTooltip(lines, false);
        if (be instanceof IHaveHoveringInformation hovering) hovering.addToTooltip(lines, false);
        //  lines.replaceAll(GogglesLens::removeIndent);
    }

}
