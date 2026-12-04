package org.firstinspires.ftc.teamcode.robotCode.teleOp.practice;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp
public class testCode extends OpMode {
    private Follower follower;
    private double targetHeading;
    private boolean isTurning = false;

    // Tune this gain: start around 1.0 - 2.0 and adjust until snappy without oscillating
    private static final double HEADING_KP = 1.5;
    private static final double TURN_DEADBAND = 0.05;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        targetHeading = follower.pose().heading();
    }

    @Override
    public void loop() {
        double forward = -gamepad1.left_stick_y;
        double lateral = gamepad1.left_stick_x;
        double turnInput = gamepad1.right_stick_x;

        double currentHeading = follower.pose().heading();
        double turnPower;

        if (Math.abs(turnInput) > TURN_DEADBAND) {
            // Driver is actively turning: pass stick input directly
            turnPower = turnInput;
            isTurning = true;
        } else {
            // Driver just released the stick: capture the new heading once
            if (isTurning) {
                targetHeading = currentHeading;
                isTurning = false;
            }

            // Calculate shortest angular error in radians (-PI to PI)
            double headingError = Math.atan2(
                    Math.sin(targetHeading - currentHeading),
                    Math.cos(targetHeading - currentHeading)
            );

            turnPower = headingError * HEADING_KP;
        }

        // Apply to field-centric (or robot-centric) manual drive
        DrivePowers powers = ManualDrive.fieldCentric(
                forward,
                lateral,
                turnPower,
                currentHeading
        );

        follower.manual(powers);
        follower.update();
    }
}