package org.firstinspires.ftc.teamcode.TeleOp;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.math.MathUtils;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.SimpleTurret;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

@TeleOp(name = "🎮 TRIGGER TRACKING TEST", group = "Test")
public class DebugTrackingTeleOp extends OpMode {

    private Follower follower;
    private SimpleTurret turret;

    // Координаты цели (144, 144)
    private static final double TARGET_X = 144;
    private static final double TARGET_Y = 144;

    // Стартовая позиция
    private static final Pose START_POSE = new Pose(134.5, 9.6, 0);

    @Override
    public void init() {
        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(START_POSE);

        turret = new SimpleTurret(hardwareMap);
        // Vision здесь не обязателен для теста одометрии, передадим null

        telemetry.addLine("READY.");
        telemetry.addLine("Hold [L2] (Gamepad 2) to Track!");
    }

    @Override
    public void start() {
        follower.startTeleopDrive();
    }

    @Override
    public void loop() {
        follower.update();
        Pose currentPose = follower.getPose();

        // === ЛОГИКА ТРИГГЕРА ===

        // Если левый триггер нажат больше чем на 10%
        if (gamepad2.left_trigger > 0.1) {
            // ВКЛЮЧАЕМ ТРЕКИНГ
            // Можно вызывать track каждый цикл, это нормально, он просто обновляет координаты
            turret.track(0, TARGET_X, TARGET_Y);

            telemetry.addData("MODE", "🟢 TRACKING (ACTIVE)");
        } else {
            // ВЫКЛЮЧАЕМ ТРЕКИНГ (Возврат в 0)
            turret.idle();

            telemetry.addData("MODE", "⚪ IDLE (CENTERED)");
        }

        // ВАЖНО: update вызываем ВСЕГДА, чтобы PID работал и держал позицию (0 или цель)
        // Передаем null вместо vision, чтобы тестировать чистую одометрию
        turret.update(currentPose, null);

        // Управление шасси
        follower.setTeleOpDrive(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                gamepad1.left_trigger - gamepad1.right_trigger,
                false
        );

        // === ТЕЛЕМЕТРИЯ ===
        double targetDeg = 0;

        // Показываем разную инфу в зависимости от режима
        if (gamepad2.left_trigger > 0.1) {
            // Считаем математику только для проверки на экране
            double dx = TARGET_X - currentPose.getX();
            double dy = TARGET_Y - currentPose.getY();
            double globalAngle = Math.atan2(dy, dx);
            double relativeRad = MathUtils.normalizeAngle(globalAngle - currentPose.getHeading());
            targetDeg = Math.toDegrees(relativeRad);

            telemetry.addData("Calculated Target", "%.1f°", targetDeg);
        } else {
            telemetry.addData("Calculated Target", "0.0° (Idle)");
        }

        double actualDeg = Math.toDegrees(turret.getCurrentAngle());
        telemetry.addData("Actual Angle", "%.1f°", actualDeg);

        telemetry.update();
    }
}