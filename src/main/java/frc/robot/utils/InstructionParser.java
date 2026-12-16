package frc.robot.utils;

import edu.wpi.first.wpilibj.DataLogManager;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.ParallelCommandGroup;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import frc.robot.commands.CurvatureDrive;
import frc.robot.subsystems.Drivetrain;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns text like "forward5right3back1left2" into a SequentialCommandGroup.
 */
public final class InstructionParser {

    public static final double TURN_SPEED = 0.1;
    public static final double DRIVE_SPEED = 0.1;

    private static final Drivetrain drivetrain = Drivetrain.getInstance();

    // A direction followed by seconds, e.g. "forward5" or "left1.5"
    private static final Pattern STEP =
            Pattern.compile("(forward|backward|back|left|right)(\\d+(?:\\.\\d+)?)");

    private InstructionParser() {
    }

    public static SequentialCommandGroup parse(String text) {
        // Ignore capitals, spaces and parentheses
        String input = text.toLowerCase(Locale.ROOT).replaceAll("[\\s()]", "");
        SequentialCommandGroup group = new SequentialCommandGroup();
        Matcher matcher = STEP.matcher(input);
        int position = 0;
        int steps = 0;

        while (position < input.length()) {
            // The next step must start exactly here, so typos are never skipped
            if (!matcher.find(position) || matcher.start() != position) {
                throw new IllegalArgumentException("Bad instruction at: " + input.substring(position));
            }

            double seconds = Double.parseDouble(matcher.group(2));
            group.addCommands(createStep(matcher.group(1), seconds));
            position = matcher.end();
        }

        return group;
    }

    private static Command createStep(String direction, double seconds) {
        double drive = switch (direction) {
            case "forward" -> DRIVE_SPEED;
            case "back", "backward" -> -DRIVE_SPEED;
            default -> 0;
        };

        double rotation = switch (direction) {
            case "left" -> TURN_SPEED; // positive = counterclockwise
            case "right" -> -TURN_SPEED;
            default -> 0;
        };

        return new ParallelCommandGroup(
                new CurvatureDrive(drivetrain, () -> drive, () -> rotation, () -> true, () -> false)
                        .withTimeout(seconds),
                new InstantCommand(() -> DataLogManager.log(direction + " " + seconds))
        );
    }
}