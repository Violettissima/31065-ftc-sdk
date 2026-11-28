package org.firstinspires.ftc.teamcode.mechanisms;

import static com.sun.tools.javac.jvm.ByteCodes.error;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class Turret {

    private final int TICKS_PER_REV = 760;
    private double encoderOffset = 0;
    private DcMotorEx motor;

    public enum Tracking {
        TRACK_A,
        TRACK_B,
        LOCKED
    }
    private Tracking tracking = Tracking.LOCKED;
    private Telemetry telemetry;

    public void update(double x, double y, double h) {
        double shooterX = x - 5 * Math.cos(Math.toRadians(h));
        double shooterY = y - 5 * Math.sin(Math.toRadians(h));
        double relativeX;
        double relativeY;
        switch(tracking) {
            case TRACK_A:
                relativeX = 58 - shooterX;
                relativeY = 86 - shooterY;
                aim(relativeX, relativeY, h);
                break;
            case TRACK_B:
                relativeX = 58 - shooterX;
                relativeY = 54 - shooterY;
                aim(relativeX, relativeY, h);
                break;
            case LOCKED:
                setAngle(0);
                break;
        }
    }

    public void init(HardwareMap hardwareMap, Telemetry telemetry) {
        motor = hardwareMap.get(DcMotorEx.class, "turret");
        motor.setTargetPosition(0);
        motor.setPower(0.7);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        motor.setPIDFCoefficients(
            DcMotor.RunMode.RUN_TO_POSITION,
            new PIDFCoefficients(15.0,0.0,0.0,0.0)
        );
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        this.telemetry = telemetry;
    }

    public void setTracking(Tracking tracking) {
        this.tracking = tracking;
    }

    private void aim(double relativeX, double relativeY, double robotH) {
        double hAbsolute = AngleUnit.normalizeDegrees(Math.toDegrees(Math.atan2(relativeY, relativeX)));
        double hRelative = AngleUnit.normalizeDegrees(hAbsolute - robotH);
        setAngle(hRelative);
    }

    public int getCurrentPosition() {
        return (int) (motor.getCurrentPosition() + encoderOffset);
    }

    public void setCurrentPosition(int position) {
        encoderOffset = position - motor.getCurrentPosition();
    }

    public void addOffset(int offset) {
        encoderOffset += offset;
    }


    private void setAngle(double degrees) {
        double safeDegrees = Range.clip(degrees, -180, 150);
        int targetPos = (int) (safeDegrees / 360 * TICKS_PER_REV + encoderOffset);
        motor.setTargetPosition(targetPos);
    }
}
