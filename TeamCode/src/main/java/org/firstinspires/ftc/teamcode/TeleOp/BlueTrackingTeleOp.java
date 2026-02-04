package org.firstinspires.ftc.teamcode.TeleOp;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.SimpleTurret;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

@TeleOp(name = "🔵 BLUE TRACKING TEST (0, 144)", group = "Tracking")
public class BlueTrackingTeleOp extends OpMode {

    private Follower follower;
    private SimpleTurret turret;
    private Vision vision;

    // === ЦЕЛЬ СИНИХ ===
    private static final double TARGET_X = 0;   // Левый край
    private static final double TARGET_Y = 144; // Верхний край
    private static final int TAG_ID = 20;       // ID корзины синих (пример)

    // Стартовая позиция (Синий альянс, слева, нос вправо)
    private static final Pose START_POSE = new Pose(15, 15, 0);

    @Override
    public void init() {
        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(START_POSE);

        turret = new SimpleTurret(hardwareMap);
        vision = new Vision(hardwareMap);

        // Включаем трекинг сразу
        turret.track(TAG_ID, TARGET_X, TARGET_Y);

        telemetry.addLine("BLUE TRACKING READY.");
        telemetry.addLine("Target: (0, 144)");
    }

    @Override
    public void start() {
        follower.startTeleopDrive();
    }

    @Override
    public void loop() {
        // 1. Обновляем Pedro
        follower.update();
        Pose pose = follower.getPose();

        // 2. Обновляем Башню (передаем Pose и Vision)
        turret.update(pose, vision);

        // 3. Езда (Field Centric)
        follower.setTeleOpDrive(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                gamepad1.left_trigger - gamepad1.right_trigger,
                false
        );

        // === ДИАГНОСТИКА ===
        telemetry.addData("--- TARGET ---", "X:%.0f Y:%.0f (ID %d)", TARGET_X, TARGET_Y, TAG_ID);

        // ВАЖНО: Проверь, растет ли X, когда ты едешь вправо к красным?
        // Если нет - одометры настроены неверно под новый перед!
        telemetry.addData("--- ROBOT POSE ---", "");
        telemetry.addData("X", "%.1f", pose.getX());
        telemetry.addData("Y", "%.1f", pose.getY());
        telemetry.addData("Heading", "%.1f°", Math.toDegrees(pose.getHeading()));

        telemetry.addData("--- TURRET ---", "");
        telemetry.addData("State", turret.getState());
        telemetry.addData("Angle", "%.1f°", Math.toDegrees(turret.getCurrentAngle()));

        telemetry.update();
    }
}