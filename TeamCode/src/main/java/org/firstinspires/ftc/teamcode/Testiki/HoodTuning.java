package org.firstinspires.ftc.teamcode.Testiki;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.subsystems.Claw;
import org.firstinspires.ftc.teamcode.subsystems.Hood;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@Configurable
@TeleOp(name = "🔧 Hood Compensation Tuning", group = "Tuning")
public class HoodTuning extends OpMode {

    private Shooter shooter;
    private Hood hood;
    private Intake intake;
    private Claw claw;

    // Эти переменные меняй в Панели
    public static double TEST_RPM = 3500;
    public static double TEST_BASE_POS = 0.35;

    @Override
    public void init() {
        shooter = new Shooter(hardwareMap);
        hood = new Hood(hardwareMap);
        intake = new Intake(hardwareMap);
        claw = new Claw(hardwareMap);

        claw.close();

        telemetry.addLine("READY.");
        telemetry.addLine("1. Set TEST_RPM & TEST_BASE_POS");
        telemetry.addLine("2. Adjust Hood.COMP_FACTOR in Panel");
        telemetry.addLine("3. Feed rings using [A]");
    }

    @Override
    public void loop() {
        // 1. Обновляем PIDF шутера (на всякий случай)
        shooter.update();

        // 2. Ставим обороты и базу худа
        shooter.setTargetRPM(TEST_RPM);
        hood.setBasePosition(TEST_BASE_POS);

        // 3. Получаем текущие данные
        double currentRPM = shooter.getCurrentRPM();
        double error = TEST_RPM - currentRPM;

        // 4. ГЛАВНОЕ: Обновляем худ (тут работает математика COMP_FACTOR)
        hood.update(currentRPM, TEST_RPM);

        // --- УПРАВЛЕНИЕ ПОДАЧЕЙ (чтобы создавать нагрузку) ---
        if (gamepad1.a) intake.intake();
        else intake.stop();

        if (gamepad1.left_bumper) claw.open();
        if (gamepad1.right_bumper) claw.close();


        // --- ТЕЛЕМЕТРИЯ ДЛЯ ТЮНИНГА ---

        // Показываем, насколько просели обороты
        telemetry.addData("RPM Drop (Error)", "%.0f", error > 0 ? error : 0);

        // Показываем, насколько Худ сместился от Базы
        // Если COMP_FACTOR работает, Current Pos будет МЕНЬШЕ Base Pos (ближе к 0/TOP)
        double currentServo = hood.getServoPosition();
        double correction = TEST_BASE_POS - currentServo;

        telemetry.addData("Hood Base", "%.3f", TEST_BASE_POS);
        telemetry.addData("Hood Current", "%.3f", currentServo);
        telemetry.addData(">> CORRECTION APPLIED", "%.4f", correction);

        telemetry.addData("Current COMP_FACTOR", Hood.COMP_FACTOR);

        telemetry.update();
    }
}