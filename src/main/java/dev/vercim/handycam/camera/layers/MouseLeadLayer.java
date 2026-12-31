package dev.vercim.handycam.camera.layers;

import dev.vercim.handycam.camera.CameraOffset;
import dev.vercim.handycam.camera.CrosshairSwaySystem;
import dev.vercim.handycam.camera.PlayerState;
import dev.vercim.handycam.camera.ShakeLayer;
import dev.vercim.handycam.config.HandycamConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

import java.lang.ref.WeakReference;

public class MouseLeadLayer implements ShakeLayer {

    private WeakReference<LocalPlayer> previousPlayer = new WeakReference<>(null);
    private float previousYaw;
    private float previousPitch;
    private float frameYaw;
    private float framePitch;

    private float smoothYaw   = 0f;
    private float smoothPitch = 0f;

    private float smoothVertical = 0f;

    public void sampleRotation(LocalPlayer player, float dt) {
        float yaw = player.getYRot();
        float pitch = player.getXRot();
        if (previousPlayer.get() != player) {
            reset();
            previousPlayer = new WeakReference<>(player);
        } else {
            // Keep the existing sensitivity in degrees per tick at any frame rate.
            float scale = 0.05f / dt;
            frameYaw = Math.max(-20f, Math.min(20f, Mth.wrapDegrees(yaw - previousYaw) * scale));
            framePitch = Math.max(-20f, Math.min(20f, (pitch - previousPitch) * scale));
        }
        previousYaw = yaw;
        previousPitch = pitch;
    }

    public void reset() {
        previousPlayer.clear();
        frameYaw = framePitch = 0f;
        smoothYaw = smoothPitch = smoothVertical = 0f;
        CrosshairSwaySystem.offsetX = CrosshairSwaySystem.offsetY = 0f;
    }

    @Override
    public CameraOffset compute(PlayerState state, float time, float dt) {
        HandycamConfig cfg = HandycamConfig.get();

        if (!cfg.mouseLeadEnabled || state.isSleeping) {
            reset();
            return CameraOffset.ZERO;
        }

        float tauMouse = cfg.mouseSwaySmoothing;
        float aMouse = tauMouse <= 0f ? 1f : 1f - (float) Math.exp(-dt / tauMouse);
        smoothYaw   += (frameYaw - smoothYaw) * aMouse;
        smoothPitch += (framePitch - smoothPitch) * aMouse;

        float tauVert = 0.12f;
        float aVert   = 1f - (float) Math.exp(-dt / tauVert);

        float vyDeg = state.verticalVelocity * 12f;
        smoothVertical += (vyDeg - smoothVertical) * aVert;

        float swayScale   = cfg.mouseSwayScale * cfg.masterIntensity;
        float driftScale  = cfg.verticalDriftIntensity * cfg.masterIntensity;

        CrosshairSwaySystem.offsetX = smoothYaw   * swayScale;
        CrosshairSwaySystem.offsetY = smoothPitch * swayScale + smoothVertical * driftScale;

        return CameraOffset.ZERO;
    }
}
