// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import org.wpilib.hardware.bus.CANPort;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.SwerveDriveKinematics;
import org.wpilib.math.trajectory.TrapezoidProfile;
import org.wpilib.math.util.Units;

/**
 * The Constants class provides a convenient place for teams to hold robot-wide
 * numerical or boolean
 * constants. This class should not be used for any other purpose. All constants
 * should be declared
 * globally (i.e. public static). Do not put anything functional in this class.
 *
 * <p>
 * It is advised to statically import this class (or one of its inner classes)
 * wherever the
 * constants are needed, to reduce verbosity.
 *
 * <p>
 * STUDENT NOTE: If a number describes OUR robot (a CAN ID, a gear ratio, a size, a speed
 * limit), it belongs here. Then you only change it in one place.
 * <ul>
 * <li>"public static final" means: anyone can read it, it belongs to the class (not an object),
 * and it can never change while the robot runs.
 * <li>The "k" at the start of each name (kTrackWidth) is a habit that means "constant".
 * <li>WPILib uses METERS, SECONDS, and RADIANS. Use Units.inchesToMeters() to convert inches.
 * <li>Values marked "CHECK" below must be measured or set for our robot before driving.
 * </ul>
 */
public final class Constants {
  // Constants for the whole drivetrain (all four swerve modules together).
  public static final class DriveConstants {
    // Driving Parameters - Note that these are not the maximum capable speeds of
    // the robot, rather the allowed maximum speeds
    // STUDENT NOTE: Lower these to make the robot slower and safer while learning to drive.
    // 7.22 m/s is the theoretical top speed of our gearing (NEO Vortex, 16T pinion, 20T spur),
    // carried over from the 2026 robot. Use about 85% of this for PathPlanner.
    public static final double kMaxVelocityMetersPerSecond = 7.22;
    public static final double kMaxAngularVelocity = 2 * Math.PI; // radians per second (2*PI = one full spin per second)

    // Chassis configuration
    // TODO (2027): UPDATE WHEN THE NEW FRAME SIZE IS DECIDED!
    // These 22.5 in values are from our 2026 robot (a 22.5 in square, wheel center to wheel
    // center). This year's drivetrain may be a different size, and if these numbers are wrong
    // the robot will turn and track its position incorrectly.
    // How to measure: center of the left wheel to center of the right wheel = kTrackWidth;
    // center of the front wheel to center of the back wheel = kWheelBase. Measure in inches.
    // If the frame is not square, these two numbers will be different.
    public static final double kTrackWidth = Units.inchesToMeters(22.5);
    // Distance between centers of right and left wheels on robot
    public static final double kWheelBase = Units.inchesToMeters(22.5);
    // Distance between front and back wheels on robot

    // Kinematics turns "how should the whole robot move" into "what should each wheel do".
    // It needs to know where each module is, measured from the center of the robot.
    // +X is toward the front of the robot and +Y is toward the left side.
    // The order here (front left, front right, rear left, rear right) must match the
    // order used everywhere else in DriveSubsystem.
    public static final SwerveDriveKinematics kDriveKinematics = new SwerveDriveKinematics(
        new Translation2d(kWheelBase / 2, kTrackWidth / 2), // front left
        new Translation2d(kWheelBase / 2, -kTrackWidth / 2), // front right
        new Translation2d(-kWheelBase / 2, kTrackWidth / 2), // rear left
        new Translation2d(-kWheelBase / 2, -kTrackWidth / 2)); // rear right

    // Angular offsets of the modules relative to the chassis in radians
    // Each MAXSwerve module's encoder is zeroed in REV Hardware Client with the module
    // turned a certain way. These offsets account for how each module is rotated when
    // it is mounted on the frame. (PI radians = 180 degrees, PI/2 = 90 degrees.)
    // CHECK: these match REV's recommended mounting. Only change them if we mount modules differently.
    public static final double kFrontLeftChassisAngularOffset = -Math.PI / 2;
    public static final double kFrontRightChassisAngularOffset = 0;
    public static final double kBackLeftChassisAngularOffset = Math.PI;
    public static final double kBackRightChassisAngularOffset = Math.PI / 2;

    // SPARK Flex / SPARK MAX CAN bus ports
    // SystemCore has more than one CAN bus. CAN_S0 is the first one. If we wire some
    // motor controllers to a different CAN port, change it here.
    public static final CANPort kFrontLeftBusId = CANPort.CAN_S0;
    public static final CANPort kRearLeftBusId = CANPort.CAN_S0;
    public static final CANPort kFrontRightBusId = CANPort.CAN_S0;
    public static final CANPort kRearRightBusId = CANPort.CAN_S0;

    // SPARK Flex / SPARK MAX CAN IDs
    // CHECK: every motor controller has an ID number, set in REV Hardware Client.
    // These numbers MUST match what is set on each SPARK Flex / SPARK MAX, and no two devices on
    // the same CAN bus can share an ID. These are the IDs from our 2026 robot
    // (CAN ID 2 is the Pneumatic Hub, so the drivetrain starts at 3).
    // Driving motors (NEO Vortex on SPARK Flex) make the wheels roll:
    public static final int kFrontLeftDrivingCanId = 3;
    public static final int kRearLeftDrivingCanId = 7;
    public static final int kFrontRightDrivingCanId = 5;
    public static final int kRearRightDrivingCanId = 9;

    // Turning motors (NEO 550 on SPARK MAX) point the wheels in a direction:
    public static final int kFrontLeftTurningCanId = 4;
    public static final int kRearLeftTurningCanId = 8;
    public static final int kFrontRightTurningCanId = 6;
    public static final int kRearRightTurningCanId = 10;

    // Set to true if the gyro reports turning the wrong way (turning left reads as right).
    public static final boolean kGyroReversed = false;
  }

  // Constants for ONE swerve module (gears, wheel size, encoder math).
  public static final class ModuleConstants {
    // The MAXSwerve module can be configured with one of three pinion gears: 12T,
    // 13T, or 14T. This changes the drive speed of the module (a pinion gear with
    // more teeth will result in a robot that drives faster).
    // Our modules use the Gear Ratio Upgrade Kit: a 16T motor pinion (REV-21-3005-P35) with a
    // 20T spur gear (REV-21-3005-P30). That is REV's 7.22 m/s option for the NEO Vortex.
    // (The standard kit is a 12-14T pinion with a 22T spur gear.)
    public static final int kDrivingMotorPinionTeeth = 16;
    public static final int kDrivingSpurGearTeeth = 20;

    // Calculations required for driving motor conversion factors and feed forward
    // "Free speed" is how fast the motor spins with nothing attached. RPM / 60 = rotations per second.
    // Our driving motors are NEO Vortex, so we use the Vortex free speed.
    public static final double kDrivingMotorFreeSpeedRps = VortexMotorConstants.kFreeSpeedRpm / 60;
    public static final double kWheelDiameterMeters = 0.0762; // 3 inch wheels
    // Distance the robot moves for one full turn of the wheel (circumference = diameter * PI).
    public static final double kWheelCircumferenceMeters = kWheelDiameterMeters * Math.PI;
    // The drive has two gear stages:
    //   Stage 1: 16T motor pinion  ->  20T spur gear        (the gears we chose)
    //   Stage 2: 15T bevel pinion  ->  45T wheel bevel gear (fixed, part of every MAXSwerve)
    // The gear reduction: how many times the motor turns for ONE turn of the wheel.
    // (20 / 16) * (45 / 15) = (45 * 20) / (16 * 15) = 3.75 : 1
    // Note: the 15 below is the BEVEL pinion, not the motor pinion. Don't change it.
    public static final double kDrivingMotorReduction =
        (45.0 * kDrivingSpurGearTeeth) / (kDrivingMotorPinionTeeth * 15);
    // Top wheel speed in meters per second if the motor ran at free speed.
    public static final double kDriveWheelFreeSpeedRps = (kDrivingMotorFreeSpeedRps * kWheelCircumferenceMeters)
        / kDrivingMotorReduction;

    // SPARK encoders report native units (rotations and RPM), so these factors
    // convert them to mechanism units.
    // Multiply an encoder reading by one of these to get meters, meters/second, or radians.
    // Divide by them to go the other way (from meters to motor rotations).
    public static final double kDrivingEncoderPositionFactor =
        kWheelCircumferenceMeters / kDrivingMotorReduction; // meters per rotation
    public static final double kDrivingEncoderVelocityFactor =
        kDrivingEncoderPositionFactor / 60.0; // meters per second per RPM
    public static final double kTurningEncoderPositionFactor = 2 * Math.PI; // radians per rotation
  }

  // OI = "Operator Interface": settings for the drive team's controllers.
  public static final class OIConstants {
    // Which USB slot the driver's controller is in, in the Driver Station.
    public static final int kDriverControllerPort = 0;
    // Stick movements smaller than this (5%) are ignored, so the robot doesn't drift.
    public static final double kDriveDeadband = 0.05;
  }

  // Speed limits and tuning for autonomous driving.
  // Not used yet: the 2027 template's autonomous just stops the robot. Kept here for when
  // we write our own autonomous routines.
  public static final class AutoConstants {
    public static final double kMaxVelocityMetersPerSecond = 3;
    public static final double kMaxAccelerationMetersPerSecondSquared = 3;
    public static final double kMaxAngularVelocityRadiansPerSecond = Math.PI;
    public static final double kMaxAngularAccelerationRadiansPerSecondSquared = Math.PI;

    // "P" gains for following a path: how hard to correct when the robot is off course
    // in X (forward), Y (sideways), and Theta (rotation).
    public static final double kPXController = 1;
    public static final double kPYController = 1;
    public static final double kPThetaController = 1;

    // Constraint for the motion profiled robot angle controller
    public static final TrapezoidProfile.Constraints kThetaControllerConstraints = new TrapezoidProfile.Constraints(
        kMaxAngularVelocityRadiansPerSecond, kMaxAngularAccelerationRadiansPerSecondSquared);
  }

  // Facts about the REV NEO motor, from its datasheet.
  public static final class NeoMotorConstants {
    public static final double kFreeSpeedRpm = 5676;
  }

  // Facts about the REV NEO Vortex motor (our swerve driving motor), from its datasheet.
  public static final class VortexMotorConstants {
    public static final double kFreeSpeedRpm = 6784;
  }
}
