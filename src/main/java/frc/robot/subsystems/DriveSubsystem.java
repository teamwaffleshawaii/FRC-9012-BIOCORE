// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.wpilib.command2.SubsystemBase;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.hardware.imu.OnboardIMU;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.math.kinematics.SwerveDriveKinematics;
import org.wpilib.math.kinematics.SwerveDriveOdometry;
import org.wpilib.math.kinematics.SwerveModulePosition;
import org.wpilib.math.kinematics.SwerveModuleVelocity;
import org.wpilib.math.util.Units;
import frc.robot.Constants.DriveConstants;

/**
 * STUDENT NOTE: The drivetrain subsystem. It owns the four swerve modules and the gyro.
 *
 * <p>What is swerve? Each of the four wheels can roll AND point in any direction on its own.
 * That lets the robot drive in any direction (even sideways) while turning at the same time.
 *
 * <p>Words used in this file:
 * <ul>
 *   <li><b>Gyro / IMU</b> - a sensor that measures which way the robot is facing (its "heading").
 *       SystemCore has one built in, so we don't need an extra gyro.
 *   <li><b>Pose</b> - where the robot is on the field: X, Y (meters) and its rotation.
 *   <li><b>Odometry</b> - estimating the robot's pose by adding up how far each wheel has
 *       rolled, plus the gyro heading.
 *   <li><b>Field-relative</b> - pushing the stick "up" always drives away from the driver,
 *       no matter which way the robot is facing.
 * </ul>
 *
 * <p>"extends SubsystemBase" makes this a Command-based subsystem: the scheduler calls
 * periodic() every loop, and only one command at a time can use it.
 */
public class DriveSubsystem extends SubsystemBase {
  // Create MAXSwerveModules
  // One module per corner. Each gets its CAN bus, two CAN IDs, and its mounting offset.
  private final MAXSwerveModule m_frontLeft = new MAXSwerveModule(
      DriveConstants.kFrontLeftBusId,
      DriveConstants.kFrontLeftDrivingCanId,
      DriveConstants.kFrontLeftTurningCanId,
      DriveConstants.kFrontLeftChassisAngularOffset);

  private final MAXSwerveModule m_frontRight = new MAXSwerveModule(
      DriveConstants.kFrontRightBusId,
      DriveConstants.kFrontRightDrivingCanId,
      DriveConstants.kFrontRightTurningCanId,
      DriveConstants.kFrontRightChassisAngularOffset);

  private final MAXSwerveModule m_rearLeft = new MAXSwerveModule(
      DriveConstants.kRearLeftBusId,
      DriveConstants.kRearLeftDrivingCanId,
      DriveConstants.kRearLeftTurningCanId,
      DriveConstants.kBackLeftChassisAngularOffset);

  private final MAXSwerveModule m_rearRight = new MAXSwerveModule(
      DriveConstants.kRearRightBusId,
      DriveConstants.kRearRightDrivingCanId,
      DriveConstants.kRearRightTurningCanId,
      DriveConstants.kBackRightChassisAngularOffset);

  // The gyro sensor
  // OnboardIMU is the gyro built into SystemCore. FLAT means SystemCore is mounted lying flat.
  // If we mount SystemCore on its side, this setting must change.
  private final OnboardIMU m_gyro = new OnboardIMU(OnboardIMU.MountOrientation.FLAT);

  // Odometry class for tracking robot pose
  // It starts with the current gyro angle and wheel positions. The robot starts at (0, 0).
  // The module order (FL, FR, RL, RR) must match the order in Constants.kDriveKinematics.
  SwerveDriveOdometry m_odometry = new SwerveDriveOdometry(
      DriveConstants.kDriveKinematics,
      m_gyro.getRotation2d(),
      new SwerveModulePosition[] {
          m_frontLeft.getPosition(),
          m_frontRight.getPosition(),
          m_rearLeft.getPosition(),
          m_rearRight.getPosition()
      });

  /** Creates a new DriveSubsystem. */
  public DriveSubsystem() {
    // Whatever way the robot faces when the code starts becomes "forward" (0 degrees).
    m_gyro.resetYaw();

    // Usage reporting for MAXSwerve template
    // (Tells FIRST/WPILib anonymously that this template is being used. Harmless.)
    HAL.reportUsage("RobotDrive", "REV_MaxSwerve");
  }

  // periodic() runs every 20 ms, in every mode, even when no command is using the drivetrain.
  @Override
  public void periodic() {
    // Update the odometry in the periodic block
    // Give odometry the latest gyro angle and wheel distances so it can update the robot's pose.
    m_odometry.update(
        m_gyro.getRotation2d(),
        new SwerveModulePosition[] {
            m_frontLeft.getPosition(),
            m_frontRight.getPosition(),
            m_rearLeft.getPosition(),
            m_rearRight.getPosition()
        });
  }

  /**
   * Returns the currently-estimated pose of the robot.
   *
   * @return The pose.
   */
  public Pose2d getPose() {
    return m_odometry.getPose();
  }

  /**
   * Resets the odometry to the specified pose.
   * Use this at the start of autonomous to tell the robot where it is starting on the field.
   *
   * @param pose The pose to which to set the odometry.
   */
  public void resetOdometry(Pose2d pose) {
    m_odometry.resetPosition(
        m_gyro.getRotation2d(),
        new SwerveModulePosition[] {
            m_frontLeft.getPosition(),
            m_frontRight.getPosition(),
            m_rearLeft.getPosition(),
            m_rearRight.getPosition()
        },
        pose);
  }

  /**
   * Method to drive the robot using joystick info.
   *
   * <p>STUDENT NOTE: The inputs are fractions from -1.0 to 1.0 (like joystick values),
   * NOT meters per second. 1.0 means "full allowed speed" from Constants.
   *
   * @param xVelocity     Velocity of the robot in the x direction (forward).
   * @param yVelocity     Velocity of the robot in the y direction (sideways).
   * @param rot           Angular rate of the robot.
   * @param fieldRelative Whether the provided x and y velocities are relative to the
   *                      field.
   * @param period        The duration of the timestep the velocities should be applied
   *                      for, in seconds.
   */
  public void drive(double xVelocity, double yVelocity, double rot, boolean fieldRelative, double period) {
    // Convert the commanded velocities into the correct units for the drivetrain
    // Step 1: turn -1..1 fractions into real speeds (meters/second and radians/second).
    double xVelocityDelivered = xVelocity * DriveConstants.kMaxVelocityMetersPerSecond;
    double yVelocityDelivered = yVelocity * DriveConstants.kMaxVelocityMetersPerSecond;
    double rotDelivered = rot * DriveConstants.kMaxAngularVelocity;

    // Step 2: describe how the WHOLE robot should move ("chassis velocities").
    var chassisVelocities = new ChassisVelocities(xVelocityDelivered, yVelocityDelivered, rotDelivered);
    if (fieldRelative) {
      // Use the gyro to turn "away from the driver" into "the robot's own forward".
      chassisVelocities = chassisVelocities.toRobotRelative(m_gyro.getRotation2d());
    }
    // Small correction so the robot doesn't drift sideways when driving and turning at once.
    chassisVelocities = chassisVelocities.discretize(period);

    // Step 3: kinematics works out a speed and angle for each of the four wheels.
    // desaturate: if any wheel would need to go faster than allowed, slow ALL wheels down
    // by the same amount so the robot still moves in the right direction.
    var swerveModuleVelocities = SwerveDriveKinematics.desaturateWheelVelocities(
        DriveConstants.kDriveKinematics.toWheelVelocities(chassisVelocities),
        DriveConstants.kMaxVelocityMetersPerSecond);
    // Step 4: send each wheel its target. Index order: 0=FL, 1=FR, 2=RL, 3=RR.
    m_frontLeft.setDesiredVelocity(swerveModuleVelocities[0]);
    m_frontRight.setDesiredVelocity(swerveModuleVelocities[1]);
    m_rearLeft.setDesiredVelocity(swerveModuleVelocities[2]);
    m_rearRight.setDesiredVelocity(swerveModuleVelocities[3]);
  }

  /**
   * Sets the wheels into an X formation to prevent movement.
   * (All wheels point toward the center of the robot, so it is very hard to push.)
   */
  public void setX() {
    m_frontLeft.setDesiredVelocity(new SwerveModuleVelocity(0, Rotation2d.fromDegrees(45)));
    m_frontRight.setDesiredVelocity(new SwerveModuleVelocity(0, Rotation2d.fromDegrees(-45)));
    m_rearLeft.setDesiredVelocity(new SwerveModuleVelocity(0, Rotation2d.fromDegrees(-45)));
    m_rearRight.setDesiredVelocity(new SwerveModuleVelocity(0, Rotation2d.fromDegrees(45)));
  }

  /**
   * Sets the swerve module velocities.
   * Useful for autonomous code that already computed a target for every wheel.
   *
   * @param desiredVelocities The desired SwerveModule velocities.
   */
  public void setModuleVelocities(SwerveModuleVelocity[] desiredVelocities) {
    var velocities = SwerveDriveKinematics.desaturateWheelVelocities(
        desiredVelocities, DriveConstants.kMaxVelocityMetersPerSecond);
    m_frontLeft.setDesiredVelocity(velocities[0]);
    m_frontRight.setDesiredVelocity(velocities[1]);
    m_rearLeft.setDesiredVelocity(velocities[2]);
    m_rearRight.setDesiredVelocity(velocities[3]);
  }

  /** Resets the drive encoders to currently read a position of 0. */
  public void resetEncoders() {
    m_frontLeft.resetEncoders();
    m_rearLeft.resetEncoders();
    m_frontRight.resetEncoders();
    m_rearRight.resetEncoders();
  }

  /** Zeroes the heading of the robot. */
  // Called by the START button (see RobotContainer). The way the robot faces now becomes "forward".
  public void zeroHeading() {
    m_gyro.resetYaw();
  }

  /**
   * Returns the heading of the robot.
   *
   * @return the robot's heading in degrees, from -180 to 180
   */
  public double getHeading() {
    return m_gyro.getRotation2d().getDegrees();
  }

  /**
   * Returns the turn rate of the robot.
   *
   * @return The turn rate of the robot, in degrees per second
   */
  public double getTurnRate() {
    // "condition ? a : b" means "if condition then a, else b". Here it flips the sign if
    // the gyro is mounted reversed.
    return Units.radiansToDegrees(m_gyro.getGyroRateZ()) * (DriveConstants.kGyroReversed ? -1.0 : 1.0);
  }
}
