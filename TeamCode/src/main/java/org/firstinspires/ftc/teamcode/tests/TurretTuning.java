package org.firstinspires.ftc.teamcode.tests;

import static com.sun.tools.javac.jvm.ByteCodes.error;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp

public class TurretTuning extends OpMode {
    private DcMotorEx motor;
    private double p = 0;
    private double speed = 0;
    private double i = 0;
    private double d = 0;
    private double f = 0;

    @Override
    public void init() {
        motor = hardwareMap.get(DcMotorEx.class, "turret");
        motor.setTargetPosition(0);
        motor.setPower(speed);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        motor.setPIDFCoefficients(
                DcMotor.RunMode.RUN_TO_POSITION,
                new PIDFCoefficients(15.0, 0.0, 0.0, 0.0)
        );
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }
    @Override
    public void loop() {

        int targetPos;
        if(gamepad1.dpad_left) {
            targetPos = (150);
        }else{
            targetPos = -150;
        }
        motor.setTargetPosition(targetPos);
        if(gamepad1.yWasPressed()){
            p += 0.5;
        }
        else if(gamepad1.aWasPressed()){
            p -= 0.1;
        }
        if(gamepad1.xWasPressed()){
            d += 0.01;
        }
        motor.setPIDFCoefficients(
                DcMotor.RunMode.RUN_TO_POSITION,
                new PIDFCoefficients(p,i,d,f)
        );
        if(gamepad1.dpadUpWasPressed()){
            speed += 0.1;
        }else if (gamepad1.dpadDownWasPressed()){
            speed -= 0.1;
        }
        motor.setPower(speed);
        motor.setTargetPosition(targetPos);
        telemetry.addData("p", p);
        telemetry.addData("d", d);
        telemetry.addData("speed", speed);
        telemetry.update();
    }
}