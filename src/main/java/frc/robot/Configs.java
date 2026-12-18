package frc.robot;

import com.revrobotics.spark.config.SparkFlexConfig;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.FeedbackSensor;
import com.revrobotics.spark.config.AbsoluteEncoderConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;

import frc.robot.Constants.ModuleConstants;

/**
 * STUDENT NOTE: This file holds the settings we send to the SPARK MAX motor controllers.
 *
 * <p>A SPARK MAX or SPARK Flex is a small computer that controls one motor. Instead of us telling the motor
 * "use 30% power" every loop, we can give the SPARK MAX a goal ("spin at 2000 RPM" or
 * "point at 90 degrees") and it runs its own PID control loop very fast to reach it.
 *
 * <p>Each swerve module has two motors, so there are two configs: one for driving (SPARK Flex,
 * NEO Vortex) and one for turning (SPARK MAX, NEO 550).
 */
public final class Configs {
    public static final class MAXSwerveModule {
        public static final SparkFlexConfig drivingConfig = new SparkFlexConfig();
        public static final SparkMaxConfig turningConfig = new SparkMaxConfig();

        // A "static" block runs once, the first time this class is used. It fills in the
        // two configs above.
        static {
            // Use module constants to calculate the feed forward gain. The SPARK closed
            // loop runs in native units (RPM), so kV is volts per motor RPM.
            // Feed forward is our best guess of the voltage needed for a speed, BEFORE any
            // error correction. Example: if 12 V gives free speed, half of free speed needs about 6 V.
            double nominalVoltage = 12.0;
            double drivingVelocityFeedForward = nominalVoltage / (ModuleConstants.kDrivingMotorFreeSpeedRps * 60.0);

            // ---------- Driving motor (NEO Vortex on SPARK Flex) ----------
            drivingConfig
                    // Brake mode: the motor resists turning when stopped, so the robot doesn't coast.
                    .idleMode(IdleMode.kBrake)
                    // Limit current to 40 amps (same as our 2026 robot) to protect the motor
                    // and the battery, and to reduce wheel slip.
                    .smartCurrentLimit(40);
            drivingConfig.closedLoop
                    // Use the motor's built-in encoder to measure how fast the wheel is spinning.
                    .feedbackSensor(FeedbackSensor.kPrimaryEncoder)
                    // These are example gains you may need to them for your own robot!
                    // PID = Proportional, Integral, Derivative. P is the main one: the bigger
                    // the speed error, the more extra power is added. Tune P if the robot is
                    // sluggish (too low) or jittery (too high).
                    .pid(0.04, 0, 0)
                    // Allow full power in both directions (-100% to +100%).
                    .outputRange(-1, 1)
                    .feedForward.kV(drivingVelocityFeedForward);

            // ---------- Turning motor (NEO 550 on SPARK MAX) ----------
            turningConfig
                    .idleMode(IdleMode.kBrake)
                    // NEO 550s are small motors, so they get a lower current limit (20 amps).
                    .smartCurrentLimit(20);

            // The absolute encoder knows which way the wheel points even right after power-on.
            turningConfig.absoluteEncoder
                    // This applies to REV Through Bore Encoder V2 (use REV_ThroughBoreEncoder for V1):
                    .apply(AbsoluteEncoderConfig.Presets.REV_ThroughBoreEncoderV2)
                    // Invert the turning encoder, since the output shaft rotates in the opposite
                    // direction of the steering motor in the MAXSwerve Module.
                    .inverted(true);

            turningConfig.closedLoop
                    // Steer using the absolute encoder, so the wheel angle is always correct.
                    .feedbackSensor(FeedbackSensor.kAbsoluteEncoder)
                    // These are example gains you may need to them for your own robot!
                    // If the wheels wobble back and forth when steering, lower P.
                    // If they are slow to reach their angle, raise P.
                    .pid(1, 0, 0)
                    .outputRange(-1, 1)
                    // Enable PID wrap around for the turning motor. This will allow the PID
                    // controller to go through 0 to get to the setpoint i.e. going from 350 degrees
                    // to 10 degrees will go through 0 rather than the other direction which is a
                    // longer route. The range is in native units (rotations).
                    .positionWrappingEnabled(true)
                    .positionWrappingInputRange(0, 1);
        }
    }
}
