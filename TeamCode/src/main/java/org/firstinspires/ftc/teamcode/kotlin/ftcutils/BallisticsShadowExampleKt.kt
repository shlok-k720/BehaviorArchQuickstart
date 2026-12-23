package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.rmsftc.utils.ballistics.CurrentShot
import com.rmsftc.utils.ballistics.degrees
import com.rmsftc.utils.ballistics.feet
import com.rmsftc.utils.ballistics.inches
import com.rmsftc.utils.ballistics.isMatch
import com.rmsftc.utils.ballistics.shadowShooter
import com.rmsftc.utils.estimation.PoseVelocity
import com.rmsftc.utils.math.Pose

/**
 * Ballistics in shadow mode (FTCUtils v0.4.0, core), Kotlin.
 *
 * Same pattern as the Java `BallisticsShadowExample`: existing shot
 * code keeps driving, the physics solver (moving-robot lead, typed
 * infeasibility when no shot exists) only observes and logs the
 * delta. Shadow mode deliberately cannot drive hardware. Placeholder
 * numbers — measure yours; 64 degrees is a model launch angle, not
 * necessarily a physical part angle.
 */
class BallisticsShadowExampleKt {

    private val shadow = shadowShooter {
        config {
            launchHeight(1.0.feet)
            targetHeight(38.0.inches)
            fixedLaunchAngle(64.0.degrees)
            launchOffsetInches(6.0, 0.0)
            velocityScale(1.0) // calibrate from shadow logs
            commandedVelocityBoundsInchesPerSecond(0.0, 420.0)
        }
        velocityToleranceInchesPerSecond(5.0)
        headingToleranceDegrees(1.0)
        logIntervalMillis(250)
    }

    /**
     * Call every loop with what your existing code is commanding.
     * Returns a telemetry line; drives nothing.
     */
    fun loop(
        robotPose: Pose,
        robotVelocity: PoseVelocity,
        currentCommandedInchesPerSecond: Double,
    ): String {
        val current = CurrentShot.velocityAndHeading(
            currentCommandedInchesPerSecond, robotPose.heading(),
        )
        val comparison = shadow.observe(robotPose, robotVelocity, 132.0, 132.0, current)
        // Existing aim/spin code goes here, untouched.
        return if (comparison.isMatch) {
            "shadow: solver agrees (${comparison.summary()})"
        } else {
            "shadow: solver differs (${comparison.summary()})"
        }
    }

    /** End-of-session evidence: did the solver agree with trusted shots? */
    fun sessionSummary(): String = shadow.stats().toString()
}
