package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.rmsftc.utils.config.vars.Variables
import com.rmsftc.utils.config.vars.kt.DoubleVar
import com.rmsftc.utils.config.vars.kt.fileVarStorage
import com.rmsftc.utils.config.vars.kt.inMemoryVarStorage
import com.rmsftc.utils.config.vars.kt.lastChange
import com.rmsftc.utils.config.vars.kt.setFromDashboard
import com.rmsftc.utils.config.vars.kt.withMatchLock

/**
 * Variables persistence, provenance, and the match lock
 * (FTCUtils v0.4.0), Kotlin.
 *
 * Same wiring as the Java `VariablesPersistenceExample`: named vars
 * persist through a `VarStorage` (file on the robot, in-memory in
 * ftcsim — the swap is the whole robot/sim difference), every set
 * records who/when/old/new/source, and the match lock blocks all
 * sets while held. Names are suffixed so this example and its Java
 * twin can coexist.
 */
class VariablesPersistenceExampleKt {

    // Named vars register themselves and persist by name.
    private val maxSpeed: DoubleVar = DoubleVar("Max speed (Kotlin example)", 0.8)
    private val shooterKP: DoubleVar = DoubleVar("Shooter kP (Kotlin example)", 0.1)

    /** Call once at OpMode init, before anything reads the vars. */
    fun init(sim: Boolean) {
        val storage = if (sim) {
            inMemoryVarStorage().apply { seed("Max speed (Kotlin example)", 0.6, "ftcsim") }
        } else {
            fileVarStorage("/sdcard/FIRST/variables.txt")
        }
        Variables.setStorage(storage)
        Variables.setAutoSave(true) // tuning survives a restart
        Variables.load("boot") // stored values + history, if any
    }

    /** A dashboard tuning write, attributed to whoever made it. */
    fun onDashboardTune(newMaxSpeed: Double, who: String) {
        maxSpeed.setFromDashboard(newMaxSpeed, actor = who)
        // Auto-save already persisted it; no explicit save needed.
    }

    /** Who changed max speed last, and from what to what? */
    fun lastMaxSpeedChange(): String {
        val change = maxSpeed.lastChange ?: return "never changed"
        return "${change.actor} via ${change.source}: " +
            "${change.oldValue} -> ${change.newValue}"
    }

    /** Run the match with tuning frozen: every set inside throws. */
    fun runMatch(): String = withMatchLock(actor = "opmode", reason = "match") {
        val speed = maxSpeed.get() // reads are fine
        val gain = shooterKP.get()
        // maxSpeed.set(0.5) here would throw MatchLockException.
        "match at max speed $speed, kP $gain"
    }
    // Unlocked again: dashboard tuning works.
}
