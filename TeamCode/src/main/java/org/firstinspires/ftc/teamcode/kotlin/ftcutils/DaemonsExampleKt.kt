package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.rmsftc.utils.ftc.daemons.Clock
import com.rmsftc.utils.ftc.daemons.Daemons
import com.rmsftc.utils.ftc.daemons.registerDaemon

/** Example: see the class body and the README inventory. */
class DaemonsExampleKt {
    @Volatile private var ticks = 0L

    fun init() {
        registerDaemon("counter") { ticks++ }
        Daemons.start()
    }

    fun loop() {
        val now = Clock.instance.nowSeconds()
        val daemonDt = Clock.instance.dtSeconds() // daemon interval, not loop dt
    }

    fun stop() = Daemons.stop()
}
