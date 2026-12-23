package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.pedropathing.localization.Localizer
import com.rmsftc.utils.estimation.PoseStdDevs
import com.rmsftc.utils.estimation.VisionMeasurement
import com.rmsftc.utils.estimation.VisionSource
import com.rmsftc.utils.estimation.estimatedPose
import com.rmsftc.utils.estimation.kalmanPoseEstimator
import com.rmsftc.utils.estimation.plusAssign
import com.rmsftc.utils.ftc.localization.FusedLocalizer
import com.rmsftc.utils.ftc.localization.fused
import com.rmsftc.utils.math.Pose

/**
 * Pose estimator / sensor fusion (FTCUtils v0.4.0), Kotlin.
 *
 * Same wiring as the Java `PoseEstimatorExample`: odometry every
 * loop, vision fixes whenever a tag is seen, drive on the fused
 * pose. Delayed fixes apply at capture time (stamp fixes when the
 * frame was captured), the innovation gate rejects outliers, and
 * corrections are clamped. Poses are Pedro-frame inches from the
 * field corner, heading radians CCW from +x — convert center-origin
 * tag poses before feeding. `setEnabled(false)` falls back to pure
 * odometry; `resetPose` is a hard reset bypassing gate and clamp.
 */
class PoseEstimatorExampleKt {

    private val estimator = kalmanPoseEstimator(Pose(72.0, 72.0, 0.0)) {
        visionStdDevs(PoseStdDevs.inchesAndDegrees(0.75, 2.0))
        gateThreshold(3.0)
        maxCorrectionInches(4.0)
    }

    /** Call every loop with the latest Pinpoint pose. */
    fun loop(pinpointPose: Pose): Pose {
        estimator.updateOdometry(pinpointPose)
        return estimator.estimatedPose
    }

    /** Call whenever a tag fix arrives, with its capture time. */
    fun onTagFix(tagPose: Pose, captureTimeNanos: Long, tagDistanceInches: Double) {
        // Farther tags are noisier: trust them less.
        val stdDevs = PoseStdDevs.inchesAndDegrees(
            0.5 + tagDistanceInches * 0.02, 2.0)
        estimator += VisionMeasurement.builder(tagPose, captureTimeNanos)
            .stdDevs(stdDevs)
            .source(VisionSource.APRIL_TAG)
            .build()
    }

    /** Fallback if vision misbehaves mid-match: pure odometry. */
    fun disableFusion() = estimator.setEnabled(false)

    /** "I know where I am" button: snap to a known pose. */
    fun relocalize(knownPose: Pose) = estimator.resetPose(knownPose)

    companion object {
        /** Pedro form: wrap a localizer so the follower uses the fused pose. */
        fun fused(pinpoint: Localizer): FusedLocalizer = pinpoint.fused {
            visionStdDevs(PoseStdDevs.inchesAndDegrees(0.75, 2.0))
        }
    }
}
