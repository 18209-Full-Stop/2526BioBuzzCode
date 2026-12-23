package org.firstinspires.ftc.teamcode.robotCode.autos.forComp;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robotCode.subsystems.FlyWheel;
import org.firstinspires.ftc.teamcode.robotCode.subsystems.Intake;

import org.firstinspires.ftc.teamcode.pedro.Constants;

public class shootBlueOffset extends LinearOpMode {

    private Follower follower;
    private Intake intake;
    private FlyWheel flyWheel;
    public ElapsedTime runtime = new ElapsedTime();
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(96, 134, -90);
    private final Pose path1 = poseFactory.of(83, 129, 90);
    private final Pose pathForward = poseFactory.of(83, 104, 90);
    private final Pose point2Start = poseFactory.of(83, 129, 90);
    private final Pose point2 = poseFactory.of(130, 33, 0);
    private final Pose point2Control1 = poseFactory.of(141, 85, 0);
    private final Pose point2Control2 = poseFactory.of(125, 53, 0);

    // Autonomous routine

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }
    Command shoot(double power) {
        return Command.build().setStart(() -> {
            flyWheel.openGate();
            intake.polGateClose();
            intake.necGateClose();
            runtime.reset();
        }).setExecute(() -> {
            flyWheel.setPowerPol(power);
            if (runtime.seconds() >= 1.8) {
                intake.polGateOpen();
            };
        }).setDone(() -> runtime.seconds() >= 5).setEnd(endCondition -> {
            runtime.reset();
            flyWheel.setPowerPol(0);
            intake.polGateClose();
            intake.necGateClose();
        }).requiring(intake, flyWheel);
    }
    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2Control2, point2).linear(point2Start, point2);
    }

    public Path moveForward() {
        return Paths.line(path1, pathForward).linear(path1, pathForward);
    }

    public Path returnShoot() {
        return Paths.line(pathForward, path1).linear(pathForward, path1);
    }

    Command wait(int seconds) {
        return Command.build()
                .setStart(() -> {
                    runtime.reset();
                })
                .setExecute(() -> {
                })
                .setDone(() -> runtime.seconds() >= seconds)
                .setEnd(endCondition -> {
                    runtime.reset();
                });
    }

    Command input = Command.build()
            .setStart(() -> {
                runtime.reset();
            })
            .setExecute(() -> {
                intake.setPower(1);
            })
            .setDone(() -> runtime.seconds() >= 2)
            .setEnd(endCondition -> {
                intake.setPower(0);
                runtime.reset();
            })
            .requiring(intake);

    public Command autoRoutine() {
        return sequential(
                follow(follower, path1()),
                shoot(0.7),
                follow(follower, moveForward()),
                input,
                follow(follower, returnShoot()),
                shoot(0.6),
                follow(follower, path2())
        );
    }
}

