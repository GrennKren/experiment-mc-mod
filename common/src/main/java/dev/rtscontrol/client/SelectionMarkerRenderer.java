package dev.rtscontrol.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Client-side renderer for:
 * 1. Selection markers above selected entities (colored circle/ring overhead)
 * 2. Move target indicator on the ground (pulsing green circle)
 *
 * This is called from the Fabric/NeoForge client render event handlers.
 */
public class SelectionMarkerRenderer {

    // Selection marker colors (RGBA)
    private static final float MARKER_R = 0.2f;
    private static final float MARKER_G = 0.6f;
    private static final float MARKER_B = 1.0f;
    private static final float MARKER_A = 0.85f;

    // Move target colors
    private static final float TARGET_R = 0.1f;
    private static final float TARGET_G = 1.0f;
    private static final float TARGET_B = 0.3f;

    /**
     * Renders selection markers above all selected entities.
     * Called during the world render level stage.
     */
    public static void renderSelectionMarkers(PoseStack poseStack, MultiBufferSource bufferSource,
                                               float partialTick, Vec3 cameraPos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        var entities = ClientSelectionManager.getValidEntities(mc.level);
        if (entities.isEmpty()) return;

        // Render each selected entity's marker
        for (Entity entity : entities) {
            renderEntityMarker(poseStack, bufferSource, entity, cameraPos, partialTick);
        }
    }

    /**
     * Renders a marker above a single entity.
     */
    private static void renderEntityMarker(PoseStack poseStack, MultiBufferSource bufferSource,
                                            Entity entity, Vec3 cameraPos, float partialTick) {
        double x = entity.getX() - cameraPos.x;
        double y = entity.getY() - cameraPos.y + entity.getBbHeight() + 0.4;
        double z = entity.getZ() - cameraPos.z;

        // Bobbing animation
        float bobOffset = (float) Math.sin((System.currentTimeMillis() % 2000) / 2000.0 * Math.PI * 2) * 0.1f;
        y += bobOffset;

        poseStack.pushPose();
        poseStack.translate(x, y, z);

        // Rotate to face the camera
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Quaternionf cameraRotation = camera.rotation();
        poseStack.mulPose(cameraRotation);

        float size = 0.35f;
        float halfSize = size / 2.0f;

        Matrix4f matrix = poseStack.last().pose();

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());

        // Draw a diamond shape (rotated square)
        // Top
        consumer.addVertex(matrix, 0, halfSize, 0).setColor(MARKER_R, MARKER_G, MARKER_B, MARKER_A);
        // Right
        consumer.addVertex(matrix, halfSize, 0, 0).setColor(MARKER_R, MARKER_G, MARKER_B, MARKER_A);
        // Bottom
        consumer.addVertex(matrix, 0, halfSize, 0).setColor(MARKER_R, MARKER_G, MARKER_B, MARKER_A);
        consumer.addVertex(matrix, -halfSize, 0, 0).setColor(MARKER_R, MARKER_G, MARKER_B, MARKER_A);
        // Left to bottom
        consumer.addVertex(matrix, halfSize, 0, 0).setColor(MARKER_R, MARKER_G, MARKER_B, MARKER_A);
        consumer.addVertex(matrix, 0, -halfSize, 0).setColor(MARKER_R, MARKER_G, MARKER_B, MARKER_A);
        // Bottom to right
        consumer.addVertex(matrix, -halfSize, 0, 0).setColor(MARKER_R, MARKER_G, MARKER_B, MARKER_A);
        consumer.addVertex(matrix, 0, -halfSize, 0).setColor(MARKER_R, MARKER_G, MARKER_B, MARKER_A);

        poseStack.popPose();
    }

    /**
     * Renders the move target indicator on the ground.
     * A pulsing green circle that fades out over time.
     */
    public static void renderMoveTarget(PoseStack poseStack, MultiBufferSource bufferSource,
                                         float partialTick, Vec3 cameraPos) {
        if (!ClientMoveIndicator.isVisible()) return;

        float alpha = ClientMoveIndicator.getAnimProgress();
        if (alpha <= 0) return;

        double x = ClientMoveIndicator.getTargetX() - cameraPos.x;
        double y = ClientMoveIndicator.getTargetY() - cameraPos.y + 0.01; // Slightly above ground
        double z = ClientMoveIndicator.getTargetZ() - cameraPos.z;

        // Pulsing effect
        float pulse = (float) Math.sin((System.currentTimeMillis() % 1000) / 1000.0 * Math.PI * 2) * 0.15f + 0.85f;
        float radius = 1.5f * pulse;
        int segments = 32;

        poseStack.pushPose();
        poseStack.translate(x, y, z);

        Matrix4f matrix = poseStack.last().pose();

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());

        // Draw circle on the ground
        for (int i = 0; i < segments; i++) {
            float angle1 = (float) (2 * Math.PI * i / segments);
            float angle2 = (float) (2 * Math.PI * (i + 1) / segments);

            float x1 = (float) Math.cos(angle1) * radius;
            float z1 = (float) Math.sin(angle1) * radius;
            float x2 = (float) Math.cos(angle2) * radius;
            float z2 = (float) Math.sin(angle2) * radius;

            consumer.addVertex(matrix, x1, 0, z1).setColor(TARGET_R, TARGET_G, TARGET_B, alpha);
            consumer.addVertex(matrix, x2, 0, z2).setColor(TARGET_R, TARGET_G, TARGET_B, alpha);
        }

        // Draw crosshair in the center
        float crossSize = 0.3f;
        consumer.addVertex(matrix, -crossSize, 0, 0).setColor(TARGET_R, TARGET_G, TARGET_B, alpha);
        consumer.addVertex(matrix, crossSize, 0, 0).setColor(TARGET_R, TARGET_G, TARGET_B, alpha);
        consumer.addVertex(matrix, 0, 0, -crossSize).setColor(TARGET_R, TARGET_G, TARGET_B, alpha);
        consumer.addVertex(matrix, 0, 0, crossSize).setColor(TARGET_R, TARGET_G, TARGET_B, alpha);

        poseStack.popPose();
    }
}
