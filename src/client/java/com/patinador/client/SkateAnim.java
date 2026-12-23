package com.patinador.client;

import com.patinador.Trick;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.util.Mth;

/** Valores de um quadro de animação. */
public record SkateAnim(Trick trick, float time, float age, float speed, float turn) {
    public static final RenderStateDataKey<SkateAnim> KEY = RenderStateDataKey.create(() -> "aldeaopatinador:skate");

    private float progress() {
        return trick.duration == 0 ? 0 : Mth.clamp(time / trick.duration, 0, 1);
    }

    private static float smooth(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    /** Sobe suave, segura e volta. */
    private float hold(float ramp) {
        return smooth(Math.min(time, trick.duration - time) / ramp);
    }

    /** Giro visual do corpo, em graus. */
    public float spin() {
        return switch (trick) {
            case SPIN_360, SPIN_JUMP -> 360 * smooth(progress());
            // meia-volta, segura e completa o giro
            case SPIN_180 -> 180 * smooth(time / 10) + 180 * smooth((time - 40) / 10);
            case BACKWARD -> 180 * hold(16);
            default -> 0;
        };
    }

    public float arms() {
        return trick == Trick.BALANCE ? Mth.sin(time * 0.45F) * 0.5F * hold(8) : 0;
    }

    public float sway() {
        return trick == Trick.SWERVE ? Mth.sin(progress() * Mth.TWO_PI) * 14 : 0;
    }

    /** 1 logo após aterrissar. */
    public float landing() {
        float start = trick == Trick.JUMP ? 10 : trick == Trick.SPIN_JUMP ? 12 : -1;
        if (start < 0 || time < start || time > start + 7) {
            return 0;
        }
        return Mth.sin((time - start) / 7 * Mth.PI);
    }

    public boolean airborne() {
        return (trick == Trick.JUMP && time < 10) || (trick == Trick.SPIN_JUMP && time < 12);
    }
}
