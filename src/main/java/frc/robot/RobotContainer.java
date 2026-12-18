// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import frc.robot.Constants.OIConstants;
import frc.robot.subsystems.DriveSubsystem;
import org.wpilib.command2.Command;
// InstantCommand: a command that does one thing once and finishes right away.
import org.wpilib.command2.InstantCommand;
// RunCommand: a command that repeats the same action every loop until it is stopped.
import org.wpilib.command2.RunCommand;
// JoystickButton: lets us run a command when a controller button is pressed.
import org.wpilib.command2.button.JoystickButton;
// NiDsXboxController: an Xbox-style controller plugged into the Driver Station laptop.
import org.wpilib.driverstation.NiDsXboxController;
// MathUtil: helper math functions, like applyDeadband (see below).
import org.wpilib.math.util.MathUtil;

/*
 * This class is where the bulk of the robot should be declared.  Since Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in the {@link Robot}
 * periodic methods (other than the scheduler calls).  Instead, the structure of the robot
 * (including subsystems, commands, and button mappings) should be declared here.
 *
 * STUDENT NOTE: This is the file you will edit most when adding new robot features.
 *   1. Create new subsystems (intake, shooter, arm...) as fields here, next to m_robotDrive.
 *   2. Connect controller buttons to commands in configureButtonBindings().
 *   3. Choose what runs in autonomous in getAutonomousCommand().
 */
public class RobotContainer {
  // The robot's subsystems
  // A "subsystem" is one physical part of the robot. Right now we only have the drivetrain.
  private final DriveSubsystem m_robotDrive = new DriveSubsystem();

  // The driver's controller
  // The port number (0) matches the controller's slot in the Driver Station "USB" tab.
  NiDsXboxController m_driverController = new NiDsXboxController(OIConstants.kDriverControllerPort);

  // The robot's main loop period in seconds, used to discretize drive commands
  private final double m_period;

  /**
   * The container for the robot. Contains subsystems, OI devices, and commands.
   * ("OI" means Operator Interface: the controllers and buttons the drive team uses.)
   *
   * @param period The robot's main loop period in seconds.
   */
  public RobotContainer(double period) {
    m_period = period;

    // Configure the button bindings
    configureButtonBindings();

    // Configure default commands
    // A "default command" runs whenever no other command is using that subsystem.
    // So unless a button command takes over, the drivetrain always follows the joysticks.
    m_robotDrive.setDefaultCommand(
        // The left stick controls translation of the robot.
        // Turning is controlled by the X axis of the right stick.
        //
        // STUDENT NOTE: How the joystick math works
        //  - Joystick values go from -1.0 to 1.0.
        //  - applyDeadband() treats tiny stick movements (under 5%) as zero, so the robot
        //    does not creep when nobody is touching the controller.
        //  - The minus signs are there because pushing a stick forward (or left) gives a
        //    NEGATIVE number, but we want the robot to drive forward (or left).
        //  - "() -> ..." is a lambda: a tiny piece of code that the RunCommand runs every loop.
        new RunCommand(
            () -> m_robotDrive.drive(
                -MathUtil.applyDeadband(m_driverController.getLeftY(), OIConstants.kDriveDeadband), // forward/back
                -MathUtil.applyDeadband(m_driverController.getLeftX(), OIConstants.kDriveDeadband), // left/right
                -MathUtil.applyDeadband(m_driverController.getRightX(), OIConstants.kDriveDeadband), // rotate
                true, // true = field-relative: "forward" on the stick is always away from the driver
                m_period),
            // Passing m_robotDrive tells the scheduler this command "uses" the drivetrain,
            // so two commands can't drive the robot at the same time.
            m_robotDrive));
  }

  /**
   * Use this method to define your button->command mappings. Buttons can be
   * created by
   * instantiating a {@link org.wpilib.driverstation.GenericHID} or one of its
   * subclasses ({@link
   * org.wpilib.driverstation.Joystick} or {@link NiDsXboxController}), and then calling
   * passing it to a
   * {@link JoystickButton}.
   *
   * <p>STUDENT NOTE: Common ways to trigger a command from a button:
   * <ul>
   *   <li>.onTrue(cmd)    - start the command once when the button is pressed
   *   <li>.whileTrue(cmd) - run the command while the button is held, stop when released
   *   <li>.toggleOnTrue(cmd) - press once to start, press again to stop
   * </ul>
   */
  private void configureButtonBindings() {
    // RIGHT BUMPER (hold): turn the wheels into an "X" shape so the robot is hard to push.
    // Useful for defense or holding position.
    new JoystickButton(m_driverController, NiDsXboxController.Button.RIGHT_BUMPER.value)
        .whileTrue(new RunCommand(
            () -> m_robotDrive.setX(),
            m_robotDrive));

    // START (press): reset the gyro so the direction the robot is facing NOW becomes "forward".
    // Do this with the robot pointed away from the driver if field-relative driving feels off.
    new JoystickButton(m_driverController, NiDsXboxController.Button.START.value)
        .onTrue(new InstantCommand(
            () -> m_robotDrive.zeroHeading(),
            m_robotDrive));
  }

  /**
   * Use this to pass the autonomous command to the main {@link Robot} class.
   *
   * @return the command to run in autonomous
   */
  public Command getAutonomousCommand() {
    // no auto
    // STUDENT NOTE: Right now autonomous just tells the robot to stand still (all speeds 0).
    // This is where we will return a real autonomous routine later in the season.
    return new InstantCommand(() -> m_robotDrive.drive(0, 0, 0, false, m_period));
  }
}
