package org.firstinspires.ftc.teamcode;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.Flywheel;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp
public class BiobuzzTeleOpPrimary extends OpMode {
    private final ElapsedTime FlowerTimer = new ElapsedTime();
    private Follower follower;
    private final Flywheel flywheel = new Flywheel();
    private final Intake intake = new Intake();
    private final Turret turret = new Turret();
    private final ElapsedTime gateDelay = new ElapsedTime();
    private boolean shooting = false;
    private double speed = 1;
    private boolean shooterLocked = false;

    private boolean flowerUpDelay = false;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        Pose startPose = OpModeStorage.getSavedPose();
        follower.setPose(startPose);
        flywheel.init(hardwareMap, telemetry);
        intake.init(hardwareMap, telemetry);
        turret.init(hardwareMap, telemetry);
        flywheel.setState(Flywheel.State.CLOSED);
        flywheel.setTracking(Flywheel.Tracking.TRACK_A);
        turret.setTracking(Turret.Tracking.TRACK_A);
        turret.setCurrentPosition(OpModeStorage.getSavedTurretPos());
        telemetry.addLine("Initialized");
    }

    @Override
    public void loop() {

        double x = follower.pose().x();
        double y = follower.pose().y();
        double h = Math.toDegrees(follower.pose().heading());

        if(gamepad1.aWasPressed()) {
            gateDelay.reset();
            shooting = true;
        } else if(gamepad1.a) {
            if(gateDelay.seconds() >= 0.3) {
                flywheel.setState(Flywheel.State.SHOOTING);
            }
        } else if(gamepad1.aWasReleased()) {
            flywheel.setState(Flywheel.State.CLOSED);
            shooting = false;
        }

        if(gamepad1.bWasPressed()) {
            intake.setFlowerIntaking(!intake.getFlowerIntaking());
            flowerUpDelay = false;
            if(shooterLocked == false) {
                shooterLocked = true;
            }else{
                if(flowerUpDelay == false){
                    FlowerTimer.reset();
                    flowerUpDelay = true;
                }
            }
        }
        if(FlowerTimer.seconds() >= 0.5 && flowerUpDelay == true) {
            shooterLocked = false;
            flowerUpDelay = false;
        }
        if (shooterLocked) {
            flywheel.setTracking(Flywheel.Tracking.LOCKED);
            turret.setTracking(Turret.Tracking.LOCKED);
        }

        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y * speed,
                -gamepad1.left_stick_x * speed,
                -gamepad1.right_stick_x * speed,
                follower.pose().heading()
        );
        follower.manual(powers);

        if(gamepad2.back) {
            if (gamepad2.yWasPressed()) {
                flywheel.addOffset(50);
            } else if (gamepad2.aWasPressed()) {
                flywheel.addOffset(-50);
            } else if (gamepad2.xWasPressed()) {
                turret.addOffset(10);
            } else if (gamepad2.bWasPressed()) {
                turret.addOffset(-10);
            }
        } else {
            if (gamepad2.dpadUpWasPressed()) {
                flywheel.setState(Flywheel.State.CLOSED);
            } else if (gamepad2.dpadDownWasPressed()) {
                flywheel.setState(Flywheel.State.IDLE);
            }

            if (gamepad2.yWasPressed()) {
                shooterLocked = !shooterLocked;
            }

            if(gamepad2.right_stick_button) {
                Pose resetPose = new Pose(9, 9, 0);
                follower.setPose(resetPose);
            } else if(gamepad2.left_stick_button) {
                Pose resetPose = new Pose(9, 59, Math.toRadians(0));
                follower.setPose(resetPose);
            }
        }

        if(shooting) {
            intake.setManual(Intake.State.FEED);
        } else if(gamepad2.right_trigger > 0) {
            intake.setManual(Intake.State.RUN);
        } else if(gamepad2.left_trigger > 0) {
            intake.setManual(Intake.State.FULL_EJECT);
        } else {
            intake.setAuto();
           /* if(intake.getState() == Intake.State.RUN){
                flywheel.setState(Flywheel.State.IDLE);
            }else{
                flywheel.setState(Flywheel.State.CLOSED);
            }*/
        }

        if(!shooterLocked) {
            if(y < 48) {
                flywheel.setTracking(Flywheel.Tracking.TRACK_B);
                turret.setTracking(Turret.Tracking.TRACK_B);
            } else if(y > 96) {
                flywheel.setTracking(Flywheel.Tracking.TRACK_A);
                turret.setTracking(Turret.Tracking.TRACK_A);
            }
        }

        follower.update();
        intake.update();
        flywheel.update(x, y, h);
        turret.update(x, y, h);
        telemetry.addData("x", x);
        telemetry.addData("y", y);
        telemetry.addData("h", h);
    }
}
