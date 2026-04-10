package dev.rtscontrol.client;

/**
 * Manages the visual move target indicator on the client side.
 * When the server commands entities to move, it sends the target position
 * and this class tracks it for rendering a ground marker (e.g., a pulsing circle).
 */
public class ClientMoveIndicator {

    private static double targetX;
    private static double targetY;
    private static double targetZ;
    private static int entityCount;
    private static long showTime;
    private static boolean visible = false;

    /**
     * Duration in milliseconds to show the move target indicator.
     */
    private static final long DISPLAY_DURATION_MS = 3000;

    /**
     * Called when the server sends a move target sync packet.
     */
    public static void showMoveTarget(double x, double y, double z, int count) {
        targetX = x;
        targetY = y;
        targetZ = z;
        entityCount = count;
        showTime = System.currentTimeMillis();
        visible = true;
    }

    /**
     * Returns true if the indicator should currently be rendered.
     */
    public static boolean isVisible() {
        if (!visible) return false;
        // Auto-hide after duration
        if (System.currentTimeMillis() - showTime > DISPLAY_DURATION_MS) {
            visible = false;
            return false;
        }
        return true;
    }

    /**
     * Gets the animation progress (0.0 to 1.0) for fade-out effect.
     */
    public static float getAnimProgress() {
        long elapsed = System.currentTimeMillis() - showTime;
        return Math.max(0.0f, 1.0f - (float) elapsed / DISPLAY_DURATION_MS);
    }

    public static double getTargetX() { return targetX; }
    public static double getTargetY() { return targetY; }
    public static double getTargetZ() { return targetZ; }
    public static int getEntityCount() { return entityCount; }
}
