package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;
import org.firstinspires.ftc.teamcode.math.MathUtils;
import org.firstinspires.ftc.teamcode.math.PIDFController;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

@Configurable
public class SimpleTurret {

    public enum State { IDLE, SEARCHING, LOCKED }
    private State currentState = State.IDLE;

    private final DcMotorEx motor;
    private final PIDFController controller;

    public static double TICKS_PER_RADIAN = 191.0;
    public static double LIMIT_MIN = Math.toRadians(-90);
    public static double LIMIT_MAX = Math.toRadians(90);

    // === PID ДЛЯ ОДОМЕТРИИ (Резкий) ===
    public static double ODO_P = 2.5;
    public static double ODO_I = 0.0;
    public static double ODO_D = 0.08;

    // === PID ДЛЯ КАМЕРЫ (Мягкий) ===
    public static double VIS_P = 1.2;  // Меньше P, чтобы не трясло
    public static double VIS_I = 0.0;
    public static double VIS_D = 0.04; // Меньше D, чтобы не реагировать на шум

    // Общий Feedforward (нужен всегда, чтобы стронуть мотор)
    public static double kS = 0.0;

    private double targetAngle = 0;
    private int targetTagId = -1;
    private double targetX = 0, targetY = 0;

    public SimpleTurret(HardwareMap hw) {
        motor = hw.get(DcMotorEx.class, "turret");
        motor.setDirection(DcMotor.Direction.REVERSE);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Инициализируем чем-нибудь
        controller = new PIDFController(ODO_P, ODO_I, ODO_D, 0, kS);
    }

    public void track(int id, double x, double y) {
        this.targetTagId = id;
        this.targetX = x;
        this.targetY = y;
        if (currentState == State.IDLE) currentState = State.SEARCHING;
    }

    public void idle() {
        this.currentState = State.IDLE;
        this.targetTagId = -1;
        this.targetAngle = 0;
    }

    public void update(Pose robotPose, Vision vision) {

        // 1. ЛОГИКА СОСТОЯНИЙ И ВЫБОР PID
        switch (currentState) {
            case IDLE:
                // Для удержания нуля используем мягкий PID (Vision) или жесткий (Odo) - на вкус
                // Обычно Odo лучше держит позицию
                controller.setPIDF(ODO_P, ODO_I, ODO_D, 0, kS);
                targetAngle = 0;
                break;

            case SEARCHING:
                // Используем РЕЗКИЙ PID для быстрого поворота
                controller.setPIDF(ODO_P, ODO_I, ODO_D, 0, kS);

                if (robotPose != null) {
                    calculateOdometryAngle(robotPose);
                }

                if (vision != null && vision.getTarget(targetTagId) != null) {
                    currentState = State.LOCKED;
                }
                break;

            case LOCKED:
                // Используем МЯГКИЙ PID для плавного слежения
                controller.setPIDF(VIS_P, VIS_I, VIS_D, 0, kS);

                AprilTagDetection tag = (vision != null) ? vision.getTarget(targetTagId) : null;
                if (tag != null) {
                    double bearingRad = Math.toRadians(tag.ftcPose.bearing);
                    double currentRad = getCurrentAngle();
                    targetAngle = currentRad + bearingRad;
                } else {
                    currentState = State.SEARCHING;
                }
                break;
        }

        // 2. ИСПОЛНЕНИЕ
        targetAngle = Range.clip(targetAngle, LIMIT_MIN, LIMIT_MAX);
        double currentAngle = getCurrentAngle();
        double error = MathUtils.normalizeAngle(targetAngle - currentAngle);

        // PID сам возьмет коэффициенты, которые мы установили выше
        double power = controller.calculate(error);

        if (currentAngle >= LIMIT_MAX && power > 0) power = 0;
        if (currentAngle <= LIMIT_MIN && power < 0) power = 0;

        motor.setPower(power);
    }

    private void calculateOdometryAngle(Pose pose) {
        double dx = targetX - pose.getX();
        double dy = targetY - pose.getY();
        double globalAngle = Math.atan2(dy, dx);
        double relativeAngle = globalAngle - pose.getHeading();
        targetAngle = MathUtils.normalizeAngle(relativeAngle);
    }

    public double getCurrentAngle() {
        return motor.getCurrentPosition() / TICKS_PER_RADIAN;
    }

    public String getState() {
        return currentState.toString();
    }
}