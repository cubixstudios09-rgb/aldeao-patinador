package com.patinador;

public enum Trick {
    NONE(0), SPIN_360(20), SPIN_180(50), JUMP(18), SPIN_JUMP(30), BALANCE(40), BACKWARD(90), SWERVE(30);

    public final int duration;

    Trick(int duration) {
        this.duration = duration;
    }

    public static Trick byId(int id) {
        return id >= 0 && id < values().length ? values()[id] : NONE;
    }
}
