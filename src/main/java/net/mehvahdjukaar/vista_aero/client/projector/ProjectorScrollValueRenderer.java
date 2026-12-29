package net.mehvahdjukaar.vista_aero.client.projector;

import com.simibubi.create.CreateClient;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBox;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.outliner.Outliner;
import net.mehvahdjukaar.vista.common.projector.ProjectorBlockEntity;
import net.mehvahdjukaar.vista_aero.common.projector.ProjectorScrollValueBehaviour;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class ProjectorScrollValueRenderer {

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        HitResult target = mc.hitResult;
        if (target == null || !(target instanceof BlockHitResult result))
            return;

        ClientLevel world = mc.level;
        BlockPos pos = result.getBlockPos();
        Direction face = result.getDirection();

        if (world == null || !(world.getBlockEntity(pos) instanceof ProjectorBlockEntity be))
            return;

        ProjectorScrollValueBehaviour behaviour = ProjectorScrollValueBehaviour.get(be, face);
        if (behaviour == null)
            return;

        boolean highlight = behaviour.testHit(target.getLocation());
        addBox(pos, face, behaviour, highlight);

        if (!highlight)
            return;

        List<MutableComponent> tip = new ArrayList<>();
        tip.add(behaviour.label.copy());
        tip.add(CreateLang.translateDirect("gui.value_settings.hold_to_edit"));
        CreateClient.VALUE_SETTINGS_HANDLER.showHoverTip(tip);
    }

    protected static void addBox(BlockPos pos, Direction face, ProjectorScrollValueBehaviour behaviour,
                                 boolean highlight) {
        AABB bb = new AABB(Vec3.ZERO, Vec3.ZERO).inflate(.5f)
                .contract(0, 0, -.5f)
                .move(0, 0, -.125f);
        Component label = behaviour.label;
        ValueBox box = new ValueBox.TextValueBox(label, bb, pos, Component.literal(behaviour.formatValue()));

        box.passive(!highlight)
                .wideOutline();

        Outliner.getInstance().showOutline(Pair.of("projector", pos), box.transform(behaviour.getSlotPositioning()))
                .highlightFace(face);
    }

}
