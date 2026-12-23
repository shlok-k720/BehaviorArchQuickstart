package org.firstinspires.ftc.teamcode.ftcutils;

import com.rmsftc.utils.config.vars.InMemoryVarStorage;
import com.rmsftc.utils.config.vars.MatchLockScope;
import com.rmsftc.utils.config.vars.Validator;
import com.rmsftc.utils.config.vars.Var;
import com.rmsftc.utils.config.vars.VarChange;
import com.rmsftc.utils.config.vars.VarChangeSource;
import com.rmsftc.utils.config.vars.VarStorage;
import com.rmsftc.utils.config.vars.VarStorages;
import com.rmsftc.utils.config.vars.Variables;

import java.io.IOException;

/**
 * Variables persistence, provenance, and the match lock
 * (FTCUtils v0.4.0), Java. Builds on {@code RobotConfig}'s
 * {@link Var}s: named vars now survive restarts.
 *
 * <p>Three additions:
 * <ul>
 *   <li><b>Persistence</b> through a {@link VarStorage} abstraction —
 *       a file on the robot, in-memory (seeded) in ftcsim. The
 *       one-line storage swap is the whole robot/sim difference;
 *       load at boot, auto-save, and locking are identical.</li>
 *   <li><b>Provenance</b> — every set records who/when/old/new/source,
 *       so "who changed max speed, and from what?" has an answer.</li>
 *   <li><b>Match lock</b> — while held, every set throws
 *       ({@code MatchLockException}); reads are fine. Tuning is
 *       frozen for the match, dashboard included.</li>
 * </ul>
 */
public final class VariablesPersistenceExample {

    // Named vars register themselves and persist by name. (Names are
    // suffixed so this example and its Kotlin twin can coexist.)
    private final Var<Double> maxSpeed =
            new Var<>("Max speed (Java example)", 0.8, Validator.inRange(0.0, 1.0));
    private final Var<Double> shooterKP = new Var<>("Shooter kP (Java example)", 0.1);

    /** Call once at OpMode init, before anything reads the vars. */
    public void init(boolean sim) throws IOException {
        VarStorage storage;
        if (sim) {
            InMemoryVarStorage memory = VarStorages.inMemory();
            memory.seed("Max speed (Java example)", 0.6, "ftcsim");
            storage = memory;
        } else {
            storage = VarStorages.file("/sdcard/FIRST/variables.txt");
        }
        Variables.setStorage(storage);
        Variables.setAutoSave(true); // tuning survives a restart
        Variables.load("boot");      // stored values + history, if any
    }

    /** A dashboard tuning write, attributed to whoever made it. */
    public void onDashboardTune(double newMaxSpeed, String who) {
        maxSpeed.set(newMaxSpeed, who, VarChangeSource.DASHBOARD);
        // Auto-save already persisted it; no explicit save needed.
    }

    /** Who changed max speed last, and from what to what? */
    public String lastMaxSpeedChange() {
        VarChange<Double> change = maxSpeed.getLastChange();
        if (change == null) {
            return "never changed";
        }
        return change.getActor() + " via " + change.getSource()
                + ": " + change.getOldValue() + " -> " + change.getNewValue();
    }

    /** Run the match with tuning frozen: every set inside throws. */
    public String runMatch() {
        try (MatchLockScope lock = Variables.acquireMatchLock("opmode", "match")) {
            double speed = maxSpeed.get(); // reads are fine
            double gain = shooterKP.get();
            // maxSpeed.set(0.5) here would throw MatchLockException.
            return "match at max speed " + speed + ", kP " + gain;
        }
        // Unlocked again: dashboard tuning works.
    }
}
