package org.firstinspires.ftc.teamcode.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import java.util.Locale;

@TeleOp
public class DistanceSensorTest extends OpMode {

    private final DistanceSensor[] distanceSensors = new DistanceSensor[4];
    private final double[] filteredDistances = {2, 2, 2, 2};
    private final double[] detectionPoints = {1.6, 1.4, 1.7, 1.4};
    private double a = 0.9;
    private int possession;
    private DcMotor outerMotor;
    private DcMotor innerMotor;
    private Servo gate;

    @Override
    public void init() {
        distanceSensors[0] = hardwareMap.get(DistanceSensor.class, "color0");
        distanceSensors[1] = hardwareMap.get(DistanceSensor.class, "color1");
        distanceSensors[2] = hardwareMap.get(DistanceSensor.class, "color2");
        distanceSensors[3] = hardwareMap.get(DistanceSensor.class, "color3");
        outerMotor = hardwareMap.get(DcMotor.class, "intake_outer");
        innerMotor = hardwareMap.get(DcMotor.class, "intake_inner");
        outerMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        innerMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        outerMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        innerMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        gate = hardwareMap.get(Servo.class, "gate");
    }

    @Override
    public void loop() {
        gate.setPosition(0.18);

        possession = 0;
        for(int i = 0; i < 4; i++) {
            filteredDistances[i] = a * filteredDistances[i] + (1 - a) * distanceSensors[i].getDistance(DistanceUnit.INCH);
            telemetry.addData(String.format(Locale.US, "distance from sensor %d", i), distanceSensors[i].getDistance(DistanceUnit.INCH));
            telemetry.addData("filtered distance", filteredDistances[i]);

            if (filteredDistances[i] < detectionPoints[i]) {
                possession++;
            }
        }

        if(gamepad1.right_trigger > 0) {
            innerMotor.setPower(gamepad1.right_trigger);
            outerMotor.setPower(gamepad1.right_trigger);
        } else if(gamepad1.left_trigger > 0) {
            innerMotor.setPower(-gamepad1.left_trigger);
            outerMotor.setPower(-gamepad1.left_trigger);
        } else {
            /*if(possession < 4) {
                innerMotor.setPower(1);
                outerMotor.setPower(1);
            } else {
                innerMotor.setPower(0.5);
                outerMotor.setPower(-0.5);
            }*/
            innerMotor.setPower(0);
            outerMotor.setPower(0);
        }

        if(gamepad1.yWasPressed()) {
            a += 0.1;
        } else if(gamepad1.aWasPressed()) {
            a -= 0.1;
        }

        telemetry.addData("a", a);
        telemetry.addData("possession", possession);
    }
}
