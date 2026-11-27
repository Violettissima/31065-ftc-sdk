package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.Paths;

@Autonomous
public class DummyAuto extends OpMode {

    @Override
    public void init() {
        OpModeStorage.savedPose = Paths.P;
    }

    @Override
    public void loop() {

    }
}
