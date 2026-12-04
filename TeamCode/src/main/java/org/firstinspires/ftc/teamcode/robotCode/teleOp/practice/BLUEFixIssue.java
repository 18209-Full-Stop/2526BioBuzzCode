package org.firstinspires.ftc.teamcode.robotCode.teleOp.practice;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robotCode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robotCode.subsystems.FlyWheel;

import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.repeat;

@TeleOp
public class BLUEFixIssue extends OpMode{
    //Variables
    private double polSpeed = 0.7;
    private double necSpeed = -0.7;
    private boolean changeDirection = false;

    //Create follower
    private Follower follower;

    //Motors
    public Intake intake;
    public FlyWheel flyWheel;

    @Override
    public void loop() {
        //Telemetry info
        telemetry.addData("polSpeed", polSpeed);
        telemetry.addData("necSpeed", necSpeed);
        telemetry.addData("Is busy (holding)", follower.isBusy());
        telemetry.addData("heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("gamepad1 left stick x", gamepad1.left_stick_x);
        telemetry.addData("gamepad1 left stick y", gamepad1.left_stick_y);
        telemetry.addData("gamepad1 right stick x", gamepad1.right_stick_x);


        telemetry.update();

        //Intake
        if (gamepad2.left_trigger >= 0.5) { //left bumper gets artifacts out (brings them down)
            intake.setPower(1);
        } else if (gamepad2.right_trigger >= 0.5) { //right bumper puts them up
            intake.setPower(-1);
        } else { //otherwise turns intake off
            intake.setPower(0);
        }

        //Manual code to run flywheel nectar
        if (gamepad2.x){
            flyWheel.setPowerNec(necSpeed);
        } else if (!flyWheel.isLaunchingNec){
            flyWheel.setPowerNec(0);
        }

        //Manual code to run flywheel pollen
        if (gamepad2.b){
            flyWheel.setPowerPol(polSpeed);
        } else if (!flyWheel.isLaunchingPol){
            flyWheel.setPowerPol(0);
        }

        //Resets heading when pressed
        if (gamepad1.left_bumper){
            changeDirection = true;
        } else if (gamepad1.right_bumper){
            changeDirection = false;
        }

        //Increments speed of pollen flywheel
        if (gamepad2.dpadUpWasPressed() && !(polSpeed >= 1.0)) {
            polSpeed += 0.1;
        } else if(gamepad2.dpadDownWasPressed() && !(polSpeed <= 0.1)){
            polSpeed -= 0.1;
        }

        //Increments speed of nectar flywheel
        if (gamepad2.dpadRightWasPressed() && !(necSpeed >= 1.0)) {
            necSpeed -= 0.1;
        } else if(gamepad2.dpadLeftWasPressed() && !(necSpeed <= 0)){
            necSpeed += 0.1;
        }

        //resets necSpeed
        if (gamepad2.y){
            necSpeed = 0.7;
        } else if (gamepad2.a){ //resets polSpeed
            polSpeed = 0.7;
        }

        if (gamepad2.right_bumper){
            intake.polGateOpen();
        } else if ((intake.polGate.getPosition() != 0.42)){
            intake.polGateClose();
        }

        if (gamepad2.left_bumper){
            intake.necGateOpen();
        } else if ((intake.necGate.getPosition() != 0)){
            intake.necGateClose();
        }


        //PedroPathing drive
        if (!changeDirection) {
            DrivePowers powers = ManualDrive.fieldCentric( //working now
                    Math.abs(gamepad1.left_stick_x) > 0.05 ? gamepad1.left_stick_x : 0.0, //made non-negative, then negative again swapped x and y for first two, made non neg again
                    Math.abs(gamepad1.left_stick_y) > 0.05 ? -gamepad1.left_stick_y : 0.0,
                    Math.abs(gamepad1.right_stick_x) > 0.05 ? -gamepad1.right_stick_x : 0.0, //made negative
                    follower.pose().heading()
            );
            ManualDrive.driveOrHold(follower, powers);
            follower.update();
        } else {
            DrivePowers powers = ManualDrive.fieldCentric(
                    gamepad1.left_stick_x,
                    -gamepad1.left_stick_y,
                    gamepad1.right_stick_x,
                    follower.pose().heading()
            );
            follower.manual(powers);
            follower.update();
        }
    }

    @Override
    public void init() {
        //Ivy commands reset
        Scheduler.reset();

        //Motor initialization
        intake = new Intake(hardwareMap);
        flyWheel = new FlyWheel(hardwareMap);

        follower = Constants.create(hardwareMap);
        PoseFactory p = PoseFactory.degrees();
        Pose startPose = p.of(0, 0, 0);
        follower.setPose(startPose);


        //Runs commands; commented out for now
//        Scheduler.execute();
    }

}
