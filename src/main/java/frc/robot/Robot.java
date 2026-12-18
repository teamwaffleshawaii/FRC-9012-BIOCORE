// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

// Command: one action the robot can do (drive, shoot, raise an arm...).
import org.wpilib.command2.Command;
// CommandScheduler: the "manager" that decides which commands run each loop.
import org.wpilib.command2.CommandScheduler;
// TimedRobot: a WPILib base class that calls our methods every 20 milliseconds.
import org.wpilib.framework.TimedRobot;

/**
 * STUDENT NOTE: How this file works
 *
 * <p>The robot is always in one of four modes, chosen in the Driver Station:
 *
 * <ul>
 *   <li><b>Disabled</b> - robot is on but motors are not allowed to move.
 *   <li><b>Autonomous</b> - the first part of a match; the robot drives itself.
 *   <li><b>Teleop</b> - drivers control the robot with controllers.
 *   <li><b>Utility</b> - for testing (called "Test" mode before 2027).
 * </ul>
 *
 * <p>For each mode there are two methods:
 *
 * <ul>
 *   <li><b>xxxInit()</b> runs ONCE when the robot enters that mode.
 *   <li><b>xxxPeriodic()</b> runs over and over, every 20 ms (50 times a second), while in that mode.
 * </ul>
 *
 * <p>We use the "Command-based" style, so this file stays small. The robot's parts
 * (subsystems) and button mappings are set up in {@link RobotContainer} instead.
 *
 * <p>The VM is configured to automatically run this class, and to call the functions corresponding to
 * each mode, as described in the TimedRobot documentation. If you change the name of this class or
 * the package after creating this project, you must also update the build.gradle file in the
 * project.
 */
public class Robot extends TimedRobot {
  // The command we will run during autonomous. It is chosen when autonomous starts.
  // (The "m_" prefix is a naming habit meaning "member variable" of this class.)
  private Command m_autonomousCommand;

  // RobotContainer holds all of our subsystems, controllers, and button bindings.
  // "final" means this variable is set once and never pointed at a different object.
  private final RobotContainer m_robotContainer;

  /**
   * This function is run when the robot is first started up and should be used for any
   * initialization code.
   */
  public Robot() {
    // Instantiate our RobotContainer.  This will perform all our button bindings, and put our
    // autonomous chooser on the dashboard.
    // getPeriod() is the loop time in seconds (0.02 s = 20 ms). The drive code uses it
    // to make driving smoother.
    m_robotContainer = new RobotContainer(getPeriod());
  }

  /**
   * This function is called every 20 ms, no matter the mode. Use this for items like diagnostics
   * that you want ran during disabled, autonomous, teleoperated and utility.
   *
   * <p>This runs after the mode specific periodic functions, but before LiveWindow and
   * SmartDashboard integrated updating.
   */
  @Override // "@Override" means we are replacing a method that TimedRobot already has.
  public void robotPeriodic() {
    // Runs the Scheduler.  This is responsible for polling buttons, adding newly-scheduled
    // commands, running already-scheduled commands, removing finished or interrupted commands,
    // and running subsystem periodic() methods.  This must be called from the robot's periodic
    // block in order for anything in the Command-based framework to work.
    // STUDENT NOTE: Never remove this line, or no commands or buttons will work!
    CommandScheduler.getInstance().run();
  }

  /** This function is called once each time the robot enters Disabled mode. */
  @Override
  public void disabledInit() {}

  // Called every 20 ms while disabled. Empty for now.
  @Override
  public void disabledPeriodic() {}

  /** This autonomous runs the autonomous command selected by your {@link RobotContainer} class. */
  @Override
  public void autonomousInit() {
    // Ask RobotContainer which command to run in autonomous.
    m_autonomousCommand = m_robotContainer.getAutonomousCommand();

    // schedule the autonomous command (example)
    // "null" means "nothing". We only schedule it if a command was actually returned.
    if (m_autonomousCommand != null) {
      CommandScheduler.getInstance().schedule(m_autonomousCommand);
    }
  }

  /** This function is called periodically during autonomous. */
  // Empty because the scheduler (in robotPeriodic) already runs our autonomous command.
  @Override
  public void autonomousPeriodic() {}

  // Runs once when the drivers take control (teleop starts).
  @Override
  public void teleopInit() {
    // This makes sure that the autonomous stops running when
    // teleop starts running. If you want the autonomous to
    // continue until interrupted by another command, remove
    // this line or comment it out.
    if (m_autonomousCommand != null) {
      m_autonomousCommand.cancel();
    }
  }

  /** This function is called periodically during operator control. */
  // Empty because driving is handled by the drive subsystem's default command
  // (see RobotContainer), which the scheduler runs for us.
  @Override
  public void teleopPeriodic() {}

  // Runs once when Utility mode starts.
  @Override
  public void utilityInit() {
    // Cancels all running commands at the start of utility mode.
    CommandScheduler.getInstance().cancelAll();
  }

  /** This function is called periodically during utility mode. */
  @Override
  public void utilityPeriodic() {}
}
