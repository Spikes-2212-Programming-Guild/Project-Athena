// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import com.spikes2212.dashboard.Namespace;
import com.spikes2212.dashboard.RootNamespace;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.subsystems.Drivetrain;
import frc.robot.utils.InstructionParser;

import java.util.Set;
import java.util.function.Supplier;

public class Robot extends TimedRobot {

    private final Namespace namespace = new RootNamespace("robot");
    private final Supplier<String> path = namespace.addConstantString("path", "");

    /**
     * You should copy the path from the website to the network table field "robot/path"
     * And then run the path using "robot/run path"
     */
    @Override
    public void robotInit() {
        namespace.putCommand("run path", Commands.defer(() -> {
            try {
                return InstructionParser.parse(path.get());
            } catch (IllegalArgumentException e) {
                return Commands.print("invalid path: " + e.getMessage());
            }
        }, Set.of(Drivetrain.getInstance())));
    }

    @Override
    public void robotPeriodic() {
        CommandScheduler.getInstance().run();
        namespace.update();
    }

    @Override
    public void disabledInit() {
    }

    @Override
    public void disabledPeriodic() {
    }

    @Override
    public void autonomousInit() {
    }

    @Override
    public void autonomousPeriodic() {
    }

    @Override
    public void teleopInit() {

    }

    @Override
    public void teleopPeriodic() {
    }

    @Override
    public void testInit() {
        // Cancels all running commands at the start of test mode.
        CommandScheduler.getInstance().cancelAll();
    }

    @Override
    public void testPeriodic() {
    }
}
