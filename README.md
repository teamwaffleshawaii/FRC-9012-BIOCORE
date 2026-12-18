# FRC 9012 BIOCORE Robot Code

Robot code for FRC Team 9012 (SystemCore, 2027 season), built on the
[REV MAXSwerve Java Template](https://github.com/REVrobotics/MAXSwerve-Java-Template).

## Branches

| Branch | What it is |
| --- | --- |
| `main` | 2027 season code (WPILib 2027, SystemCore, Java 25). Everyone pulls from and pushes to `main`. |

The 2027 code is built on WPILib and REVLib **alpha** releases. When the
official 2027 kickoff release comes out, update GradleRIO in `build.gradle`
and the vendor libraries before competition.

## Getting started

Every Java file has `STUDENT NOTE` comments explaining what the code does. A good reading order:
`Main.java` → `Robot.java` → `RobotContainer.java` → `Constants.java` → `Configs.java` →
`subsystems/DriveSubsystem.java` → `subsystems/MAXSwerveModule.java`.


New to the team? Read [CONTRIBUTING.md](CONTRIBUTING.md). It covers
installing the tools, cloning this repo, and making your first change.

## Drivetrain hardware (carried over from 2026)

- 4x REV MAXSwerve (3 in wheels), REV Through Bore Encoder V2 for steering
- Driving: NEO Vortex on SPARK Flex, 16T motor pinion + 20T spur (Gear Ratio Upgrade Kit, 3.75:1 overall), 40 A limit
- Turning: NEO 550 on SPARK MAX, 20 A limit
- Theoretical top speed: 7.22 m/s
- Track width and wheel base: 22.5 in (2026 frame; **update when the 2027 frame size is decided**)
- CAN IDs: FL drive 3 / turn 4, FR 5 / 6, RL 7 / 8, RR 9 / 10 (Pneumatic Hub is 2)
- Gyro: SystemCore's built-in IMU

## Robot settings to check before driving

Values that depend on our robot live in `src/main/java/frc/robot/Constants.java`
and `src/main/java/frc/robot/Configs.java`:

- CAN IDs for each SPARK MAX
- Module angular offsets (calibrate the absolute encoders in REV Hardware Client first)
- Track width and wheel base
- Drive and turning PID gains

---

# MAXSwerve Java Template v2026.0

See [the online changelog](https://github.com/REVrobotics/MAXSwerve-Java-Template/blob/main/CHANGELOG.md) for information about updates to the template that may have been released since you created your project.

## Description

A template project for an FRC swerve drivetrain that uses REV MAXSwerve Modules.

Note that this template is designed for a drivetrain composed of four MAXSwerve Modules, each configured with two SPARKS MAX, a NEO as the driving motor, a NEO 550 as the turning motor, and a REV Through Bore Encoder as the absolute turning encoder. If you are using SPARK Flex for either the drive motor or turning motor, you will need to update the classes accordingly.

To get started, make sure you have calibrated the zero offsets for the absolute encoders in Hardware Client 2 using the `Absolute Encoder` utility under the associated turning SPARK devices.

## Prerequisites

* SPARK MAX Firmware v26.1.0
* REVLib v2026.0.0

## Configuration

It is possible that this project will not work for your robot right out of the box. Various things like the CAN IDs, PIDF gains, chassis configuration, etc. must be determined for your own robot!

These values can be adjusted in the `Configs.java` and `Constants.java` files.
