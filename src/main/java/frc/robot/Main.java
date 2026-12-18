// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

// A "package" is like a folder name for Java code. Every file in
// src/main/java/frc/robot starts with "package frc.robot;".
package frc.robot;

// "import" lets this file use a class that lives in another package.
// RobotBase is the WPILib class that knows how to start a robot program.
import org.wpilib.framework.RobotBase;

/**
 * STUDENT NOTE: This is the very first code that runs when the robot program starts.
 * You will almost never need to change this file. All it does is hand control to our
 * {@link Robot} class. The real robot code starts in Robot.java.
 *
 * <p>Do NOT add any static variables to this class, or any initialization at all. Unless you know what
 * you are doing, do not modify this file except to change the parameter class to the startRobot
 * call.
 */
public final class Main {
  // A private constructor means nobody can create a "Main" object. We only use main() below.
  private Main() {}

  /**
   * Main initialization function. Do not perform any initialization here.
   *
   * <p>If you change your main robot class, change the parameter type.
   */
  public static void main(String... args) {
    // "Robot::new" means "create a new Robot object". WPILib creates it and then
    // calls its methods (robotPeriodic, teleopInit, ...) at the right times.
    RobotBase.startRobot(Robot::new);
  }
}
