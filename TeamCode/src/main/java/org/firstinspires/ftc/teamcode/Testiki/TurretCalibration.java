package org.firstinspires.ftc.teamcode.Testiki;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "🔧 TURRET CALIBRATION", group = "Test")
public class TurretCalibration extends OpMode {

    private DcMotorEx turretMotor;

    @Override
    public void init() {
        // Убедитесь, что имя в кавычках совпадает с конфигом (обычно "turret" или "turretMotor")
        turretMotor = hardwareMap.get(DcMotorEx.class, "turret");

        // Сбрасываем энкодер при старте для чистоты теста
        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addLine("Ready to calibrate.");
        telemetry.addLine("Press [A] to RESET ZERO.");
        telemetry.addLine("Use Stick to move.");
    }

    @Override
    public void loop() {
        // 1. Ручное управление мощностью (очень плавное)
        double power = -gamepad1.left_stick_x * 0.3; // 30% мощности макс
        turretMotor.setPower(power);

        // 2. Сброс нуля кнопкой A
        if (gamepad1.a) {
            turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        // 3. Получаем текущие тики
        int currentTicks = turretMotor.getCurrentPosition();

        // 4. Расчет коэффициента
        // Мы предполагаем, что вы повернули робота на 90 градусов.
        // Формула: Тики / 90 = Тиков на 1 градус.
        double ticksPer90 = (double) Math.abs(currentTicks) / 90.0;
        double ticksPer45 = (double) Math.abs(currentTicks) / 45.0;

        telemetry.addData("--- DATA ---", "");
        telemetry.addData("Current TICKS", currentTicks);
        telemetry.addData("Motor Power", "%.2f", power);

        telemetry.addData("--- CALIBRATION ---", "");
        telemetry.addData("If currently at 90 deg, value is", "%.4f", ticksPer90);
        telemetry.addData("If currently at 45 deg, value is", "%.4f", ticksPer45);

        telemetry.addLine("\nMove turret to exactly 90 degrees");
        telemetry.addLine("and take the 'If at 90' value.");

        telemetry.update();
    }
}