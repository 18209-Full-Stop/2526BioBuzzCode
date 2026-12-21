package org.firstinspires.ftc.teamcode.robotCode.autos.forComp;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robotCode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robotCode.subsystems.FlyWheel;

@Autonomous
public class shootBlue extends LinearOpMode {
    //Motors
    public Intake intake;
    public FlyWheel flyWheel;
    private Follower follower;

    //Timers
    public ElapsedTime runtime = new ElapsedTime();

    //Points
    private final PoseFactory poseFactory = PoseFactory.degrees();


    private final Pose start = poseFactory.of(131.1502, 129.0045, -90);
    private final Pose path1 = poseFactory.of(83.2115, 129.9088, 90);
    private final Pose point2Start = poseFactory.of(83.2115, 129.9088, 90);
    private final Pose point2 = poseFactory.of(130.1976, 32.8347, 90);
    private final Pose point2Control1 = poseFactory.of(141.5, 85.1602, 0);
    private final Pose point2Control2 = poseFactory.of(124.8638, 53.145, 0);




    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, path1()),
                shoot,
                input,
                shoot,
                follow(follower, path2())
        );
    }

    Command shoot = Command.build()
            .setStart(() -> {
                flyWheel.openGate();
                intake.polGateClose();
                intake.necGateClose();
                runtime.reset();
            })
            .setExecute(() -> {
                flyWheel.setPowerPol(0.7);
                if (runtime.seconds() >= 1.8){
                    intake.polGateOpen();
                };
            })
            .setDone(() -> runtime.seconds() >= 5)
            .setEnd(endCondition -> {
                runtime.reset();
                flyWheel.setPowerPol(0);
                intake.polGateClose();
                intake.necGateClose();
            })
            .requiring(intake, flyWheel);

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


    // test2

    @Override
    public void runOpMode() {
        //Initializing motors
        intake = new Intake(hardwareMap);
        flyWheel = new FlyWheel(hardwareMap);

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

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2Control2, point2).linear(point2Start, point2);
    }
}




