package org.firstinspires.ftc.teamcode.robotCode.subsystems;

import com.pedropathing.ivy.Command;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.robotCode.subsystems.Intake;

import java.util.concurrent.TimeUnit;

public class FlyWheel {
    //Motors
    private DcMotor flyWheelPol;
    private DcMotor flyWheelNec;
    private Intake intake;

    //Timers, variables
    public ElapsedTime runtime = new ElapsedTime();
    private Timer flyWheelTimer;
    public boolean isLaunchingPol = false;
    public boolean isLaunchingNec = false;
    public boolean isOpenPol = false;
    public boolean isOpenNec = false;

    public FlyWheel(HardwareMap hardwareMap) {
        flyWheelPol = hardwareMap.get(DcMotor.class, "flyWheelPol");
        flyWheelPol.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        flyWheelNec = hardwareMap.get(DcMotor.class, "flyWheelNec");
        flyWheelNec.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        flyWheelNec.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public Command launch(boolean useNec, boolean usePol){
        return Command.build()
                .setStart(() -> {
                    runtime.reset();
                    flyWheelTimer.reset();
                    intake.polGateClose();
                    intake.necGateClose();
                })
                .setExecute(() -> {

                    if (usePol){
                        flyWheelPol.setPower(1.0);
                        openClosePol(true, 0.5);
                        openClosePol(false, 0.75);
                    }
                    if (useNec){
                        flyWheelNec.setPower(1.0);
                        openCloseNec(true, 0.5);
                        openCloseNec(false, 0.75);
                    }
                })
                .setDone(() -> runtime.seconds() >= 2.5)
                .setEnd(endCondition -> {
                    flyWheelPol.setPower(0);
                    flyWheelNec.setPower(0);
                    intake.necGateClose();
                    intake.polGateClose();
                });
    }

    public void setPowerNec(double power){
        flyWheelNec.setPower(power);
    }
    public void setPowerPol(double power){
        flyWheelPol.setPower(power);
    }

    public void openClosePol(boolean direction, double seconds){
        if (direction){
            if (flyWheelTimer.get(TimeUnit.SECONDS) >= seconds){
                intake.polGateOpen();
            }
        } else{
            if (flyWheelTimer.get(TimeUnit.SECONDS) >= seconds){
                intake.polGateClose();
            }
        }
    }

    public void openCloseNec(boolean direction, double seconds){
        if (direction){
            if (flyWheelTimer.get(TimeUnit.SECONDS) >= seconds){
                intake.necGateOpen();
            }
        } else{
            if (flyWheelTimer.get(TimeUnit.SECONDS) >= seconds){
                intake.necGateClose();
            }
        }
    }

    public Command workLaunch(double power, double time, boolean useNec, boolean usePol){
        return Command.build()
                .setStart(() -> {
                    runtime.reset();
                    if (usePol) {
                        isLaunchingPol = true;
                        isOpenPol = true;
//                        polGate.setPosition(gatePosDown);
                    }
                    if (useNec) {
                        isLaunchingNec = true;
                        isOpenNec = true;
//                        necGate.setPosition(gatePosDown);
                    }
                })
                .setExecute(() -> {
                    if (usePol) {
//                        polGate.setPosition(gatePosUp);
                        if (runtime.seconds() >= 0.5) {
//                            polGate.setPosition(gatePosDown);
                            isOpenPol = false;
                            flyWheelPol.setPower(power);
                        }
                    }
                    if (useNec) {
//                        necGate.setPosition(gatePosUp);
                        if (runtime.seconds() >= 0.5) {
//                            necGate.setPosition(gatePosDown);
                            isOpenNec = false;
                            flyWheelNec.setPower(power);
                        }
                    }
                })
                .setDone(() -> runtime.seconds() >= time)
                .setEnd(endCondition -> {
                    if (usePol) {
                        isLaunchingPol = false;
                        flyWheelPol.setPower(0);
                    }
                    if (useNec) {
                        isLaunchingNec = false;
                        flyWheelNec.setPower(0);
                    }
                });
    }

}
