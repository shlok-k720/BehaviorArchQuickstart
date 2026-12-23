package org.firstinspires.ftc.teamcode.ftcutils;

import com.pedropathing.localization.Localizer;
import com.rmsftc.utils.estimation.KalmanPoseEstimator;
import com.rmsftc.utils.estimation.PoseEstimatorConfig;
import com.rmsftc.utils.estimation.PoseStdDevs;
import com.rmsftc.utils.estimation.VisionMeasurement;
import com.rmsftc.utils.estimation.VisionResult;
import com.rmsftc.utils.estimation.VisionSource;
import com.rmsftc.utils.ftc.localization.FusedLocalizer;
import com.rmsftc.utils.math.Pose;

/**
 * Pose estimator / sensor fusion (FTCUtils v0.4.0), Java.
 *
 * <p>Odometry (Pinpoint) drifts; vision fixes (AprilTag/Limelight) are
 * absolute but noisy and late. Feed odometry every loop and a vision
 * fix whenever a tag is seen, and drive on the fused pose: delayed
 * fixes are applied at their <b>capture time</b> from a timestamped
 * history buffer and odometry is replayed forward, an innovation gate
 * rejects outlier fixes, and each correction is clamped. That makes
 * capture-timestamp discipline the main thing to get right — stamp a
 * fix when the frame was captured, not when you finished processing
 * it. A NaN axis in a fix means "unmeasured" and is ignored.
 *
 * <p>One shared field frame: Pedro inches from the corner, heading
 * radians CCW from +x. Convert center-origin tag poses into that
 * frame <i>before</i> feeding them. Tuning knobs are the vision std
 * devs, the gate threshold, and the correction clamp;
 * {@code estimator.getStats()} (PoseEstimatorStats) shows what the
 * gate/clamp are doing. {@code setEnabled(false)} is the fallback:
 * pure odometry passthrough. {@code resetPose}/{@code resetToVision}
 * are hard resets that bypass gate and clamp.
 *
 * <p>With Pedro, you usually skip this class's plumbing:
 * {@link #fused(Localizer)} wraps any Pedro {@code Localizer} in a
 * {@link FusedLocalizer} so the follower drives on the fused pose
 * unchanged, and fixes go to {@code fused.addVisionMeasurement(...)}.
 */
public final class PoseEstimatorExample {

    private final KalmanPoseEstimator estimator = new KalmanPoseEstimator(
            PoseEstimatorConfig.builder()
                    .visionStdDevs(PoseStdDevs.inchesAndDegrees(0.75, 2.0))
                    .gateThreshold(3.0)
                    .maxCorrectionInches(4.0)
                    .build(),
            new Pose(72, 72, 0));

    /** Call every loop with the latest Pinpoint pose. */
    public Pose loop(Pose pinpointPose) {
        estimator.updateOdometry(pinpointPose);
        return estimator.getEstimatedPose();
    }

    /** Call whenever a tag fix arrives, with its capture time. */
    public String onTagFix(Pose tagPose, long captureTimeNanos,
                           double tagDistanceInches) {
        // Farther tags are noisier: trust them less.
        PoseStdDevs stdDevs = PoseStdDevs.inchesAndDegrees(
                0.5 + tagDistanceInches * 0.02, 2.0);
        VisionResult result = estimator.addVisionMeasurement(
                VisionMeasurement.builder(tagPose, captureTimeNanos)
                        .stdDevs(stdDevs)
                        .source(VisionSource.APRIL_TAG)
                        .build());
        return result.isAccepted()
                ? "vision fix accepted"
                : "vision fix ignored: " + result;
    }

    /** Fallback if vision misbehaves mid-match: pure odometry. */
    public void disableFusion() {
        estimator.setEnabled(false);
    }

    /** "I know where I am" button: snap to a known pose. */
    public void relocalize(Pose knownPose) {
        estimator.resetPose(knownPose);
    }

    /** Pedro form: wrap a localizer so the follower uses the fused pose. */
    public static FusedLocalizer fused(Localizer pinpoint) {
        return new FusedLocalizer(pinpoint,
                PoseEstimatorConfig.builder()
                        .visionStdDevs(PoseStdDevs.inchesAndDegrees(0.75, 2.0))
                        .build());
    }
}
