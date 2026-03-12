/**
 * AdaptiveCruiseController.java
 * AI-Generated Module — Phase 1: Agentic Generation
 * Workshop: The Agentic Guardrail — LKW Structural Testing
 *
 * Agent Prompt Used:
 * "Generate a Java class AdaptiveCruiseController that takes radarDist,
 * v2xSpeedLimit, and isObstacleDetected as inputs. The class should calculate
 * targetVelocity.
 * Logic Requirements:
 * 1. If an obstacle is detected, set the velocity to 0.
 * 2. Otherwise, the velocity should match the lower of the current speed
 *    or the V2X speed limit."
 */
public class AdaptiveCruiseController {

    // Input fields
    private double radarDist;
    private double v2xSpeedLimit;
    private boolean isObstacleDetected;

    // Output field
    private double targetVelocity;

    /**
     * Constructor: initializes the controller with sensor and network inputs.
     *
     * @param radarDist          Distance to the nearest object detected by radar (meters)
     * @param v2xSpeedLimit      Speed limit received via V2X network communication (km/h)
     * @param isObstacleDetected Boolean flag from obstacle detection subsystem
     */
    public AdaptiveCruiseController(double radarDist, double v2xSpeedLimit, boolean isObstacleDetected) {
        this.radarDist = radarDist;
        this.v2xSpeedLimit = v2xSpeedLimit;         // DEF 1 — v2xSpeedLimit
        this.isObstacleDetected = isObstacleDetected;
        this.targetVelocity = 0.0;
    }

    /**
     * calculateVelocity: Core ACC logic method.
     *
     * Logic:
     * - If obstacle detected → targetVelocity = 0 (emergency stop)
     * - Otherwise           → targetVelocity = min(currentSpeed, v2xSpeedLimit)
     *
     * @param currentSpeed Current vehicle speed (km/h)
     * @return targetVelocity The computed safe target velocity
     */
    public double calculateVelocity(double currentSpeed) {

        double safetyBuffer = 0.5;                  // DEF — safetyBuffer (potential dead definition)

        if (isObstacleDetected) {                   // P-USE — isObstacleDetected
            targetVelocity = 0.0;                   // C-USE — targetVelocity assigned
        } else {
            // Use the lower of current speed or V2X speed limit
            if (currentSpeed < v2xSpeedLimit) {     // P-USE — currentSpeed, v2xSpeedLimit (USE 1)
                targetVelocity = currentSpeed;      // C-USE — currentSpeed
            } else {
                targetVelocity = v2xSpeedLimit;     // C-USE — v2xSpeedLimit (USE 2)
            }
        }

        return targetVelocity;                      // C-USE — targetVelocity
    }

    /**
     * Overloaded version to support integration testing (Phase 4).
     * Accepts radarDist, v2xSpeedLimit, and isObstacleDetected directly.
     *
     * @param radarDist          Radar distance input
     * @param v2xSpeedLimit      V2X speed limit input
     * @param isObstacleDetected Obstacle detection flag
     * @return targetVelocity
     */
    public double calculateVelocity(double radarDist, double v2xSpeedLimit, boolean isObstacleDetected) {
        this.radarDist = radarDist;
        this.v2xSpeedLimit = v2xSpeedLimit;         // DEF 2 — v2xSpeedLimit (re-definition)
        this.isObstacleDetected = isObstacleDetected;
        return calculateVelocity(radarDist);        // delegates to primary method
    }

    // --- Getters ---

    public double getTargetVelocity() {
        return targetVelocity;
    }

    public double getRadarDist() {
        return radarDist;
    }

    public double getV2xSpeedLimit() {
        return v2xSpeedLimit;
    }

    public boolean isObstacleDetected() {
        return isObstacleDetected;
    }
}