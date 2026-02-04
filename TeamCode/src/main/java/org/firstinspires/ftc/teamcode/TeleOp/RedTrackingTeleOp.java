package org.firstinspires.ftc.teamcode.TeleOp;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.SimpleTurret;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

@TeleOp(name = "🔴 RED TRACKING TEST (144, 144)", group = "Tracking")
public class RedTrackingTeleOp extends OpMode {

    private Follower follower;
    private SimpleTurret turret;
    private Vision vision;

    // === ЦЕЛЬ КРАСНЫХ ===
    private static final double TARGET_X = 144; // Правый край
    private static final double TARGET_Y = 144; // Верхний край
    private static final int TAG_ID = 24;       // ID корзины красных (пример)

    // Стартовая позиция (Красный альянс, справа, нос вправо)
    // Внимание: Если нос смотрит влево (в центр), ставь 180 (Math.PI)
    // Пока ставим 0 (нос вправо, в стену)
    private static final Pose START_POSE = new Pose(129, 15, 0);

    @Override
    public void init() {
        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(START_POSE);

        turret = new SimpleTurret(hardwareMap);
        vision = new Vision(hardwareMap);

        // Включаем трекинг
        turret.track(TAG_ID, TARGET_X, TARGET_Y);

        telemetry.addLine("RED TRACKING READY.");
        telemetry.addLine("Target: (144, 144)");
    }

    @Override
    public void start() {
        follower.startTeleopDrive();
    }

    @Override
    public void loop() {
        follower.update();
        Pose pose = follower.getPose();

        turret.update(pose, vision);

        follower.setTeleOpDrive(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                gamepad1.left_trigger - gamepad1.right_trigger,
                false
        );

        telemetry.addData("--- TARGET ---", "X:%.0f Y:%.0f", TARGET_X, TARGET_Y);
        telemetry.addData("--- ROBOT ---", "X:%.1f Y:%.1f H:%.1f°", pose.getX(), pose.getY(), Math.toDegrees(pose.getHeading()));
        telemetry.addData("--- TURRET ---", "St: %s | Ang: %.1f°", turret.getState(), Math.toDegrees(turret.getCurrentAngle()));

        telemetry.update();
    }
}