// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.wpilib.hardware.bus.CANPort;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.SwerveModulePosition;
import org.wpilib.math.kinematics.SwerveModuleVelocity;

import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkFlex;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.ControlType;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.AbsoluteEncoder;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;

import frc.robot.Configs;
import frc.robot.Constants.ModuleConstants;

/**
 * STUDENT NOTE: This class controls ONE swerve module (one corner of the robot).
 * DriveSubsystem creates four of these.
 *
 * <p>Each module has:
 * <ul>
 *   <li>a <b>driving motor</b> (NEO Vortex on a SPARK Flex) that spins the wheel to roll the robot, and
 *   <li>a <b>turning motor</b> (NEO 550 on a SPARK MAX) that rotates the wheel to point it in a direction.
 * </ul>
 *
 * <p>Two important words used below:
 * <ul>
 *   <li><b>Velocity</b> (SwerveModuleVelocity) = how fast the wheel should roll + which way it should point.
 *   <li><b>Position</b> (SwerveModulePosition) = how far the wheel has rolled in total + which way it points.
 *       Odometry uses this to track where the robot is on the field.
 * </ul>
 */
public class MAXSwerveModule {
  // The two motor controllers in this module.
  // Driving uses a SPARK Flex (made for the NEO Vortex); turning uses a SPARK MAX.
  private final SparkFlex m_drivingSpark;
  private final SparkMax m_turningSpark;

  // Encoders measure rotation.
  // The driving encoder is built into the NEO and counts how far/fast the wheel spins.
  private final RelativeEncoder m_drivingEncoder;
  // The turning encoder (REV Through Bore) knows the wheel's angle, even right after power-on.
  private final AbsoluteEncoder m_turningEncoder;

  // These run PID control ON the SPARK MAX. We give them a goal (setpoint) and they do the rest.
  private final SparkClosedLoopController m_drivingClosedLoopController;
  private final SparkClosedLoopController m_turningClosedLoopController;

  // How much this module is rotated on the frame (see Constants.DriveConstants).
  private double m_chassisAngularOffset = 0;
  // The last velocity we asked this module to go. Starts at 0 speed, 0 angle.
  private SwerveModuleVelocity m_desiredVelocity = new SwerveModuleVelocity(0.0, new Rotation2d());

  /**
   * Constructs a MAXSwerveModule and configures the driving and turning motor,
   * encoder, and PID controller. This configuration is specific to the REV
   * MAXSwerve Module built with a NEO Vortex on a SPARK Flex for driving, a NEO 550 on a
   * SPARK MAX for turning, and a Through Bore Encoder.
   *
   * @param busCANId             Which CAN bus the SPARK MAXes are wired to.
   * @param drivingCANId         CAN ID of the driving SPARK MAX.
   * @param turningCANId         CAN ID of the turning SPARK MAX.
   * @param chassisAngularOffset How this module is rotated on the frame, in radians.
   */
  public MAXSwerveModule(CANPort busCANId, int drivingCANId, int turningCANId, double chassisAngularOffset) {
    // Create the motor controller objects. kBrushless because NEO and NEO 550 are brushless motors.
    m_drivingSpark = new SparkFlex(busCANId, drivingCANId, MotorType.kBrushless);
    m_turningSpark = new SparkMax(busCANId, turningCANId, MotorType.kBrushless);

    // Get the encoders and PID controllers that belong to each motor controller.
    m_drivingEncoder = m_drivingSpark.getEncoder();
    m_turningEncoder = m_turningSpark.getAbsoluteEncoder();

    m_drivingClosedLoopController = m_drivingSpark.getClosedLoopController();
    m_turningClosedLoopController = m_turningSpark.getClosedLoopController();

    // Apply the respective configurations to the SPARKS. Reset parameters before
    // applying the configuration to bring the SPARK to a known good state. Persist
    // the settings to the SPARK to avoid losing them on a power cycle.
    // (The configs themselves are in Configs.java.)
    m_drivingSpark.configure(Configs.MAXSwerveModule.drivingConfig, ResetMode.kResetSafeParameters,
        PersistMode.kPersistParameters);
    m_turningSpark.configure(Configs.MAXSwerveModule.turningConfig, ResetMode.kResetSafeParameters,
        PersistMode.kPersistParameters);

    m_chassisAngularOffset = chassisAngularOffset;
    // Start by "wanting" the angle the wheel is already at, so it doesn't snap on startup.
    m_desiredVelocity.angle = Rotation2d.fromRadians(getTurningAngle());
    // Start counting driven distance from zero.
    m_drivingEncoder.setPosition(0);
  }

  /**
   * Returns the turning encoder angle in radians, without the chassis offset.
   */
  private double getTurningAngle() {
    // The encoder reads in rotations (0 to 1). Multiply by 2*PI to get radians.
    return m_turningEncoder.getPosition().get() * ModuleConstants.kTurningEncoderPositionFactor;
  }

  /**
   * Returns the current velocity of the module.
   *
   * @return The current velocity of the module.
   */
  public SwerveModuleVelocity getVelocity() {
    // Apply chassis angular offset to the encoder position to get the position
    // relative to the chassis.
    return new SwerveModuleVelocity(
        // Motor RPM converted to wheel speed in meters per second.
        m_drivingEncoder.getVelocity().get() * ModuleConstants.kDrivingEncoderVelocityFactor,
        Rotation2d.fromRadians(getTurningAngle() - m_chassisAngularOffset));
  }

  /**
   * Returns the current position of the module.
   *
   * @return The current position of the module.
   */
  public SwerveModulePosition getPosition() {
    // Apply chassis angular offset to the encoder position to get the position
    // relative to the chassis.
    return new SwerveModulePosition(
        // Motor rotations converted to meters the wheel has rolled.
        m_drivingEncoder.getPosition().get() * ModuleConstants.kDrivingEncoderPositionFactor,
        Rotation2d.fromRadians(getTurningAngle() - m_chassisAngularOffset));
  }

  /**
   * Sets the desired velocity for the module.
   * This is called every loop (50 times a second) by DriveSubsystem.
   *
   * @param desiredVelocity Desired velocity with velocity and angle.
   */
  public void setDesiredVelocity(SwerveModuleVelocity desiredVelocity) {
    // Apply chassis angular offset to the desired velocity.
    // (Turn "angle relative to the robot" into "angle the encoder should read".)
    SwerveModuleVelocity correctedDesiredVelocity = new SwerveModuleVelocity(
        desiredVelocity.velocity,
        desiredVelocity.angle.plus(Rotation2d.fromRadians(m_chassisAngularOffset)));

    // Where the wheel is pointing right now.
    Rotation2d encoderRotation = Rotation2d.fromRadians(getTurningAngle());

    // Optimize the desired velocity to avoid spinning further than 90 degrees, then scale velocity
    // by cosine of angle error. This scales down movement perpendicular to the desired direction of
    // travel that can occur when modules change directions. This results in smoother driving.
    // Example of "optimize": instead of turning the wheel 180 degrees, just spin it backwards!
    SwerveModuleVelocity velocity =
        correctedDesiredVelocity.optimize(encoderRotation).cosineScale(encoderRotation);

    // Command driving and turning SPARKS towards their respective setpoints. The SPARK closed
    // loop runs in native units (RPM and rotations).
    // Driving: meters per second -> motor RPM, then "hold this speed".
    m_drivingClosedLoopController.setSetpoint(
        velocity.velocity / ModuleConstants.kDrivingEncoderVelocityFactor, ControlType.kVelocity);
    // Turning: radians -> rotations, then "go to this angle".
    m_turningClosedLoopController.setSetpoint(
        velocity.angle.getRadians() / ModuleConstants.kTurningEncoderPositionFactor,
        ControlType.kPosition);

    // Remember what we asked for (useful for debugging/dashboards).
    m_desiredVelocity = desiredVelocity;
  }

  /** Zeroes all the SwerveModule encoders. */
  // Only the driving encoder is reset. The turning encoder is absolute and must never be reset here.
  public void resetEncoders() {
    m_drivingEncoder.setPosition(0);
  }
}
