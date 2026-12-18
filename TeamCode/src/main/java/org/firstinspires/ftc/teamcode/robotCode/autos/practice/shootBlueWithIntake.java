package org.firstinspires.ftc.teamcode.robotCode.autos.practice;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robotCode.subsystems.FlyWheel;
import org.firstinspires.ftc.teamcode.robotCode.subsystems.Intake;

@Autonomous
public class shootBlueWithIntake extends LinearOpMode {
    //Motors
    public Intake intake;
    public FlyWheel flyWheel;
    private Follower follower;

    //Timers
    public ElapsedTime runtime = new ElapsedTime();

    //Points
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(9.3986, 22.6802, 90);
    private final Pose path1 = poseFactory.of(56.6948, 10.178, 270);

    private final Pose pointIntake = poseFactory.of(56.6948, 28.2152, 270);
    private final Pose pointIntakeReturn = poseFactory.of(56.5345, 10.3807, 270);

    private final Pose point2Start = poseFactory.of(56.6948, 10.178, 270);
    private final Pose point2 = poseFactory.of(19.8621, 99.355, -90);
    private final Pose point2Control1 = poseFactory.of(0, 49.0135, 0);
    private final Pose point2Control2 = poseFactory.of(20.4529, 85.2947, 0);
    private final Pose point3Start = poseFactory.of(19.8621, 99.355, -90);
    private final Pose point3 = poseFactory.of(9.3986, 106.9935, 270);
    private final Pose point3Control1 = poseFactory.of(21.9513, 108.0375, 0);



    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, path1()),
                shoot,
                pathIntakeAndShoot,
                follow(follower, pathIntakeReturn()),
                shoot,
                follow(follower, path2()),
                follow(follower, path3())
        );
    }
    //yayyyyy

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
            .requiring(flyWheel);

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

    Command pathIntakeAndShoot = parallel(
            input,
            follow(follower, pathIntake())
    );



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

    public Path pathIntake() {
        return Paths.line(path1, pointIntake).constant(pointIntake);
    }

    public Path pathIntakeReturn() {
        return Paths.line(point2, pointIntakeReturn).constant(pointIntakeReturn);
    }

    public Path path3() {
        return Paths.curve(point3Start, point3Control1, point3).linear(point3Start, point3);
    }
}




