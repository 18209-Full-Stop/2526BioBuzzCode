package org.firstinspires.ftc.teamcode.robotCode.teleOp.practice;


import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.hardware.rev.Rev2mDistanceSensor;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robotCode.subsystems.FlyWheel;
import org.firstinspires.ftc.teamcode.robotCode.subsystems.Intake;

@TeleOp
public class noPedro extends OpMode {
    public static double ALLIANCE_HEADING_OFFSET = 0;
    private boolean automatedDrive;
    private boolean slowMode = false;
    private double slowModeMultiplier = 0.5;
    private DcMotor chooChoo;
    //private DigitalChannel touchSensor;
    private Servo gate;
    private Servo foot;
    private DcMotor backRight;
    private DcMotor backLeft;
    private DcMotor frontRight;
    private DcMotor frontLeft;
    private Rev2mDistanceSensor distance;
    double distanceINCH;
    double x;
    double y;
    double rotate = -Math.PI/2;
    double cos;
    double sin;
    double rotateX;
    double rotateY;
    private DcMotor intake;
    private boolean position;
    private boolean lastPosition;
    private boolean useAuto = true;

    @Override
    public void init() {
        cos = Math.cos(rotate);
        sin = Math.sin(rotate);


        chooChoo = hardwareMap.get(DcMotor.class, "chooChoo");
        chooChoo.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        backRight = hardwareMap.get(DcMotor.class, "backRight");
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);

        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);


        gate = hardwareMap.get(Servo.class, "gate");
        foot = hardwareMap.get(Servo.class, "foot");

        distance = hardwareMap.get(Rev2mDistanceSensor.class, "distance");

        position = true;
        lastPosition = false;
    }

    @Override
    public void start() {
        //The parameter controls whether the Follower should use break mode on the motors (using it is recommended).
        //In order to use float mode, add .useBrakeModeInTeleOp(true); to your Drivetrain Constants in Constant.java (for Mecanum)
        //If you don't pass anything in, it uses the default (false)
//        follower.startTeleopDrive(true);
    }

    @Override
    public void loop() {

        x = -gamepad1.left_stick_x;
        y = -gamepad1.left_stick_y;

        rotateX = x * cos - y * sin;
        rotateY = x * sin + y * cos;


        double drive = -gamepad1.left_stick_y;
        double strafe = gamepad1.left_stick_x;
        double rotate = gamepad1.right_stick_x;

        frontLeft.setPower(drive + strafe + rotate);
        frontRight.setPower(drive - strafe - rotate);
        backLeft.setPower(drive - strafe + rotate);
        backRight.setPower(drive + strafe - rotate);

//        //Forward and back
//        frontLeft.setPower(-gamepad1.left_stick_y);
//        backLeft.setPower(-gamepad1.left_stick_y);
//        frontRight.setPower(-gamepad1.left_stick_y);
//        backRight.setPower(-gamepad1.left_stick_y);
//
//        //Strafe!
//        frontLeft.setPower(gamepad1.left_stick_x);
//        backLeft.setPower(-gamepad1.left_stick_x);
//        frontRight.setPower(-gamepad1.left_stick_x);
//        backRight.setPower(gamepad1.left_stick_x);//
//
//        //Turning
//        frontLeft.setPower(-gamepad1.right_stick_x);
//        backLeft.setPower(-gamepad1.right_stick_x);
//        frontRight.setPower(gamepad1.right_stick_x);
//        backRight.setPower(gamepad1.right_stick_x);


        //Slow Mode
        if (gamepad1.rightBumperWasPressed()) {
            slowMode = !slowMode;
        }

        //Optional way to change slow mode strength
        if (gamepad1.xWasPressed()) {
            slowModeMultiplier += 0.25;
        }

        //Optional way to change slow mode strength
        if (gamepad1.yWasPressed()) {
            slowModeMultiplier -= 0.25;
        }

        if (gamepad2.a) {//this will run the choo-choo no matter what in order to launch it
            chooChoo.setPower(1);
        } else if (useAuto || gamepad2.x){
            double dist = distance.getDistance(DistanceUnit.INCH);
            if (Double.isNaN(dist) || Double.isInfinite(dist)) {
            } else {
                distanceINCH = dist;
            }
            if ((distanceINCH >= 3 && distanceINCH < 30 && Double.isFinite(distanceINCH))) { //if it is not touching the button, it will run //used to be 3.45
                chooChoo.setPower(1);
            } else { //once it touches the button, it stops (goes to lowest point)
                chooChoo.setPower(0);
            }
        } else{
            chooChoo.setPower(0);
        }

        if(gamepad2.left_trigger>0.3){
            useAuto = false;
        } else if(gamepad2.right_trigger>0.3){
            useAuto = true;
        }

        if (gamepad2.left_bumper) { //left bumper gets artifacts out (brings them down)
            intake.setPower(-1);
        } else if (gamepad2.right_bumper) { //right bumper puts them up
            intake.setPower(1);
        } else { //otherwise turns intake off
            intake.setPower(0);
        }

        if(gamepad2.y){
            gate.setPosition(0.2);
        } else {
            gate.setPosition(0.6);
        }

        if(gamepad1.right_trigger > 0.3){
            foot.setPosition(0);
        } else if (gamepad1.left_trigger > 0.3){
            foot.setPosition(0.5);
        }


        telemetry.addData("distance", distanceINCH);

    }

    @TeleOp
    public static class redROTATE extends OpMode{
        //Variables
        private double polSpeed = 0.7;
        private double necSpeed = -0.7;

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

            //Intake
            if (gamepad2.left_trigger >= 0.5) { //left bumper gets artifacts out (brings them down)
                intake.setPower(1);
            } else if (gamepad2.right_trigger >= 0.5) { //right bumper puts them up
                intake.setPower(-1);
            } else { //otherwise turns intake off
                intake.setPower(0);
            }

            //REAL pollen code for launching
    //        if (gamepad2.x) { //runs pollen flywheel
    //            schedule(flyWheel.workLaunch(1,1.5,false,true));
    //        }
    //
    //        //REAL nectar code for launching
    //        if (gamepad2.b) { //runs pollen flywheel
    //            schedule(flyWheel.workLaunch(1,1.5,true,false));
    //        }

            //FlyWheel
    //        if (gamepad2.x) { //runs pollen flywheel
    //            flyWheel.setPowerPol(1);
    //        } else { //turns off
    //            flyWheel.setPowerPol(0);
    //        }

    //        if (gamepad2.b) { //runs nectar flywheel
    //            flyWheel.setPowerNec(1);
    //        } else { //turns off
    //            flyWheel.setPowerNec(0);
    //        }

            //Pollen code for gate
    //        if (gamepad2.left_trigger >= 0.5){
    //            flyWheel.openPol();
    //        } else if(!flyWheel.isOpenPol){
    //            flyWheel.closePol();
    //        }

            //Nectar code for gate
    //        if (gamepad2.right_trigger >= 0.5){
    //            flyWheel.openNec();
    //        } else if(!flyWheel.isOpenNec){
    //            flyWheel.closeNec();
    //        }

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
                follower.setPose(new Pose(follower.pose().x(), follower.pose().y(), 0));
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
            DrivePowers powers = ManualDrive.fieldCentric(
                    gamepad1.left_stick_x, //made non-negative, then negative again swapped x and y for first two, made non neg again
                    -gamepad1.left_stick_y, //made neg, then left and right mixed up
                    gamepad1.right_stick_x,
                    //added the 90 degrees rotation 4 red alliance
                    follower.pose().heading()
            );
            ManualDrive.driveOrHold(follower, powers);
            follower.update();

            telemetry.update();
        }

        @Override
        public void init() {

            //Ivy commands reset
            Scheduler.reset();

            //Motor initialization
            intake = new Intake(hardwareMap);
            flyWheel = new FlyWheel(hardwareMap);

            follower = Constants.create(hardwareMap);

            //Runs commands; commented out for now
    //        Scheduler.execute();
        }

    }

    @TeleOp
    public static class testBLUE extends OpMode{
        //Variables
        private double polSpeed = 0.7;
        private double necSpeed = 0.7;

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

            //Intake
            if (gamepad2.left_bumper) { //left bumper gets artifacts out (brings them down)
                intake.setPower(-1);
            } else if (gamepad2.right_bumper) { //right bumper puts them up
                intake.setPower(1);
            } else { //otherwise turns intake off
                intake.setPower(0);
            }

            //REAL pollen code for launching
    //        if (gamepad2.x) { //runs pollen flywheel
    //            schedule(flyWheel.workLaunch(1,0.75,false,true));
    //        }
    //
    //        //REAL nectar code for launching
    //        if (gamepad2.b) { //runs pollen flywheel
    //            schedule(flyWheel.workLaunch(1,0.75,true,false));
    //        }

            //FlyWheel
    //        if (gamepad2.x) { //runs pollen flywheel
    //            flyWheel.setPowerPol(1);
    //        } else { //turns off
    //            flyWheel.setPowerPol(0);
    //        }

    //        if (gamepad2.b) { //runs nectar flywheel
    //            flyWheel.setPowerNec(1);
    //        } else { //turns off
    //            flyWheel.setPowerNec(0);
    //        }

            //Pollen code for gate
    //        if (gamepad2.left_trigger >= 0.5){
    //            flyWheel.openPol();
    //        } else if(!flyWheel.isOpenPol){
    //            flyWheel.closePol();
    //        }

            //Nectar code for gate
    //        if (gamepad2.right_trigger >= 0.5){
    //            flyWheel.openNec();
    //        } else if(!flyWheel.isOpenNec){
    //            flyWheel.closeNec();
    //        }

            //Manual code to run flywheel nectar
            if (gamepad2.y){
                flyWheel.setPowerNec(necSpeed);
            } else if (!flyWheel.isLaunchingNec){
                flyWheel.setPowerNec(0);
            }

            //Manual code to run flywheel pollen
            if (gamepad2.a){
                flyWheel.setPowerPol(polSpeed);
            } else if (!flyWheel.isLaunchingPol){
                flyWheel.setPowerPol(0);
            }

            if (gamepad2.square){
                intake.necGateOpen();
            } else {
                intake.necGateClose();
            }

            if (gamepad2.circle){
                intake.polGateOpen();
            } else {
                intake.polGateClose();
            }

            //Resets heading when pressed
            if (gamepad1.left_bumper){
                follower.setPose(new Pose(follower.pose().x(), follower.pose().y(), 0));
            }

            //Increments speed of pollen flywheel
            if (gamepad2.dpadUpWasPressed() && !(polSpeed >= 1.0)) {
                polSpeed += 0.1;
            } else if(gamepad2.dpadDownWasPressed() && !(polSpeed <= 0)){
                polSpeed -= 0.1;
            }

            //Increments speed of nectar flywheel
            if (gamepad2.dpadRightWasPressed() && !(necSpeed >= 1.0)) {
                necSpeed += 0.1;
            } else if(gamepad2.dpadLeftWasPressed() && !(necSpeed <= 0)){
                necSpeed -= 0.1;
            }

            //resets necSpeed
            if (gamepad2.left_trigger >= 0.5){
                necSpeed = 0;
            } else if (gamepad2.right_trigger >= 0.5){ //resets polSpeed
                polSpeed = 0;
            }

            //PedroPathing drive
            DrivePowers powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                    gamepad1.left_stick_x,
                    gamepad1.right_stick_x,
                    //added the 90 degrees for blue alliance
                    follower.pose().heading() - Math.toRadians(90)
            );
            ManualDrive.driveOrHold(follower, powers);
            follower.update();
        }

        @Override
        public void init() {
            //Ivy commands reset
            Scheduler.reset();

            //Motor initialization
            intake = new Intake(hardwareMap);
            flyWheel = new FlyWheel(hardwareMap);

            follower = Constants.create(hardwareMap);

            //Runs commands; commented out for now
    //        Scheduler.execute();
        }

    }

    @TeleOp
    public static class testRED extends OpMode{
        //Variables
        private double polSpeed = 0.7;
        private double necSpeed = -0.7;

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

            //Intake
            if (gamepad2.left_trigger >= 0.5) { //left bumper gets artifacts out (brings them down)
                intake.setPower(1);
            } else if (gamepad2.right_trigger >= 0.5) { //right bumper puts them up
                intake.setPower(-1);
            } else { //otherwise turns intake off
                intake.setPower(0);
            }

            //REAL pollen code for launching
    //        if (gamepad2.x) { //runs pollen flywheel
    //            schedule(flyWheel.workLaunch(1,1.5,false,true));
    //        }
    //
    //        //REAL nectar code for launching
    //        if (gamepad2.b) { //runs pollen flywheel
    //            schedule(flyWheel.workLaunch(1,1.5,true,false));
    //        }

            //FlyWheel
    //        if (gamepad2.x) { //runs pollen flywheel
    //            flyWheel.setPowerPol(1);
    //        } else { //turns off
    //            flyWheel.setPowerPol(0);
    //        }

    //        if (gamepad2.b) { //runs nectar flywheel
    //            flyWheel.setPowerNec(1);
    //        } else { //turns off
    //            flyWheel.setPowerNec(0);
    //        }

            //Pollen code for gate
    //        if (gamepad2.left_trigger >= 0.5){
    //            flyWheel.openPol();
    //        } else if(!flyWheel.isOpenPol){
    //            flyWheel.closePol();
    //        }

            //Nectar code for gate
    //        if (gamepad2.right_trigger >= 0.5){
    //            flyWheel.openNec();
    //        } else if(!flyWheel.isOpenNec){
    //            flyWheel.closeNec();
    //        }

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
                follower.setPose(new Pose(follower.pose().x(), follower.pose().y(), 0));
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
            } else {
                intake.polGateClose();
            }

            if (gamepad2.left_bumper){
                intake.necGateOpen();
            } else {
                intake.necGateClose();
            }

            //PedroPathing drive
            DrivePowers powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y, //made non-negative, then negative again
                    -gamepad1.left_stick_x, //made neg, then left and right mixed up
                    gamepad1.right_stick_x,
                    //added the 90 degrees rotation 4 red alliance
                    follower.pose().heading()
            );
            ManualDrive.driveOrHold(follower, powers);
            follower.update();

            telemetry.update();
        }

        @Override
        public void init() {

            //Ivy commands reset
            Scheduler.reset();

            //Motor initialization
            intake = new Intake(hardwareMap);
            flyWheel = new FlyWheel(hardwareMap);

            follower = Constants.create(hardwareMap);

            //Runs commands; commented out for now
    //        Scheduler.execute();
        }

    }
}