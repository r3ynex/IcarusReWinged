package com.r3x.icarusrewinged.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cammiescorner.icarus.client.renderers.WingsLayer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

public class PatchedWingsLayer<E extends LivingEntity, T extends LivingEntityPatch<E>, M extends EntityModel<E>>
        extends PatchedLayer<E, T, M, WingsLayer<E, M>> {

    private static final String CHEST_JOINT = "Chest";
    private static final int FALLBACK_CHEST_JOINT_ID = 8;
    private static final float MODEL_Y_OFFSET = 1.5F;
    private static final OpenMatrix4f MODEL_TO_PART = createModelToPartMatrix();

    private final Matrix4f poseMatrixBuffer = new Matrix4f();
    private final Matrix3f normalMatrixBuffer = new Matrix3f();

    private static OpenMatrix4f createModelToPartMatrix() {
        OpenMatrix4f matrix = new OpenMatrix4f();
        matrix.m00 = -1.0F;
        matrix.m11 = -1.0F;
        matrix.m22 = 1.0F;
        matrix.m31 = MODEL_Y_OFFSET;
        return matrix;
    }

    @Override
    protected void renderLayer(
            T entitypatch,
            E livingEntity,
            WingsLayer<E, M> vanillaLayer,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            OpenMatrix4f[] poses,
            float bob,
            float yRot,
            float xRot,
            float partialTicks
    ) {
        if (vanillaLayer == null) {
            return;
        }

        OpenMatrix4f attachMatrix = buildAttachMatrix(entitypatch.getArmature(), poses);
        if (attachMatrix == null) {
            return;
        }

        poseStack.pushPose();
        // Apply both pose and normal matrices directly because Epic Fight 1.21.1 MathUtils.mulStack leaves BUFFER3F unset.
        OpenMatrix4f.exportToMojangMatrix(attachMatrix, this.poseMatrixBuffer);
        this.normalMatrixBuffer.set(this.poseMatrixBuffer);
        poseStack.last().pose().mul(this.poseMatrixBuffer);
        poseStack.last().normal().mul(this.normalMatrixBuffer);

        vanillaLayer.render(
                poseStack,
                buffer,
                packedLight,
                livingEntity,
                livingEntity.walkAnimation.position(),
                livingEntity.walkAnimation.speed(),
                partialTicks,
                bob,
                yRot,
                xRot
        );
        poseStack.popPose();
    }

    private static OpenMatrix4f buildAttachMatrix(Armature armature, OpenMatrix4f[] poses) {
        if (poses == null) {
            return null;
        }

        if (armature != null && armature.hasJoint(CHEST_JOINT)) {
            Joint chest = armature.searchJointByName(CHEST_JOINT);
            int jointId = chest.getId();

            if (jointId >= 0 && jointId < poses.length && poses[jointId] != null) {
                OpenMatrix4f matrix = new OpenMatrix4f(MODEL_TO_PART);
                matrix.mulFront(chest.getToOrigin());
                matrix.mulFront(poses[jointId]);
                return matrix;
            }
        }

        if (poses.length > FALLBACK_CHEST_JOINT_ID && poses[FALLBACK_CHEST_JOINT_ID] != null) {
            OpenMatrix4f matrix = new OpenMatrix4f();
            matrix.scale(new Vec3f(-1.0F, -1.0F, 1.0F))
                    .translate(new Vec3f(0.0F, -0.4F, 0.0F))
                    .mulFront(poses[FALLBACK_CHEST_JOINT_ID]);
            return matrix;
        }

        return null;
    }
}
