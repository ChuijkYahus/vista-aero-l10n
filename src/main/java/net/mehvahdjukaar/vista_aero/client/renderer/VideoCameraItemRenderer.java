package net.mehvahdjukaar.vista_aero.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.ItemStackRenderer;
import net.mehvahdjukaar.vista.VistaModClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class VideoCameraItemRenderer extends ItemStackRenderer {

    private ModelPart model;

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext transformType, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (model == null) {
            model = Minecraft.getInstance().getEntityModels().bakeLayer(VistaModClient.VIEWFINDER_MODEL);
            model.getChild("legs").getChild("head_pivot").getChild("lens").visible = false;
        }
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        VertexConsumer v = VistaModClient.VIEW_FINDER_MATERIAL.buffer(buffer, RenderType::entitySolid);
        model.render(poseStack, v, packedLight, packedOverlay);
        poseStack.popPose();
    }
}