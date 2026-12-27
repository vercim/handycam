package dev.vercim.handycam.camera;

import dev.vercim.handycam.camera.layers.*;
import dev.vercim.handycam.config.HandycamConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.List;

public final class CameraShakeSystem {

    private static final LandingImpactLayer  LANDING   = new LandingImpactLayer();
    private static final DamageShakeLayer    DAMAGE    = new DamageShakeLayer();
    private static final JumpShakeLayer      JUMP      = new JumpShakeLayer();
    private static final HitImpactLayer      HIT       = new HitImpactLayer();
    private static final BowShotLayer        BOW       = new BowShotLayer();
    private static final ExplosionShakeLayer EXPLOSION = new ExplosionShakeLayer();
    private static final EatSwayLayer        EAT       = new EatSwayLayer();
    private static final MouseLeadLayer      MOUSE_LEAD = new MouseLeadLayer();

    private static final List<ShakeLayer> LAYERS = List.of(
        new BreathLayer(),
        new IdleShakeLayer(),
        new WalkBobLayer(),
        new StrafeTiltLayer(),
        new ForwardTiltLayer(),
        new CrouchShakeLayer(),
        MOUSE_LEAD,
        EAT,
        JUMP,
        LANDING,
        DAMAGE,
        HIT,
        BOW,
        EXPLOSION,
        new CameraSwayLayer()
    );

    private static float  gameTime    = 0f;
    private static PlayerState lastState = null;

    private static long   lastFrameNano = -1L;

    private static boolean wasOnGround  = true;
    private static float   peakY        = 0f;
    private static int     prevHurtTime = 0;
    private static float   prevHealth   = -1f;
    //? if >=26.3 {
    private static boolean prevSwinging  = false;
    private static float   prevSwingAnim = 0f;
    //?}

    private static boolean wasPaused = false;
    private static CameraOffset lastComputedOffset = CameraOffset.ZERO;

    private static final float[] scratch = new float[4];

    //? if <1.21 {
    /*// 1.20.1 renders the world from yaw and pitch only; the roll of the current frame is handed to GameRendererMixin.
    private static float viewRoll = 0f;

    public static void setViewRoll(float roll) { viewRoll = roll; }

    public static float getViewRoll() { return viewRoll; }
    *///?}

    private static float fadeBlend = 1f;
    private static final float FADE_SPEED = 3f;

    private CameraShakeSystem() {}

    public static void tick(LocalPlayer player) {
        Minecraft mc = Minecraft.getInstance();
        boolean paused = mc.isPaused() || !mc.isWindowActive();
        if (paused) {
            wasPaused = true;
            return;
        }
        if (wasPaused) {
            PlayerState.sync(player);
            lastFrameNano = -1L;
            wasPaused = false;
        }

        boolean sleeping = player.isSleeping();
        boolean onGround = sleeping || player.onGround();
        float   currentY = (float) player.getY();

        if (!onGround) {
            if (wasOnGround) {
                peakY = currentY;
            } else if (currentY > peakY) {
                peakY = currentY;
            }
        } else if (!wasOnGround) {
            float fallDist = peakY - currentY;
            if (fallDist > 0.15f) LANDING.onLand(fallDist);
        }

        int   hurtTime = player.hurtTime;
        float health   = player.getHealth();
        if (hurtTime > prevHurtTime) {
            float delta = (prevHealth > 0f) ? Math.max(prevHealth - health, 0f) : 1f;
            float maxHp = player.getMaxHealth();
            DAMAGE.onDamage(Math.max(delta, 1f), maxHp > 0f ? maxHp : 20f);
        }
        prevHurtTime = hurtTime;
        prevHealth   = health;

        boolean swingStarted = swingStarted(player);
        if (swingStarted && !sleeping) {
            HIT.onHit();
        }

        wasOnGround = onGround;
        gameTime   += 1f / 20f;

        lastState = PlayerState.from(player);
        for (ShakeLayer layer : LAYERS) layer.tick(lastState);
    }

    // True on the first tick of a swing. 26.3 hides the swing counters behind a SwingState, so the start is read
    // from the swing animation instead: it begins at 0 and drops back when a swing restarts mid-animation.
    private static boolean swingStarted(LocalPlayer player) {
        //? if >=26.3 {
        boolean swinging = player.isSwinging();
        float anim = player.getSwingAnimation(1f);
        boolean started = swinging && (!prevSwinging || anim < prevSwingAnim);
        prevSwinging  = swinging;
        prevSwingAnim = anim;
        return started;
        //?} else {
        /*return player.swinging && player.swingTime == 0;
        *///?}
    }

    public static CameraOffset computeFrame(LocalPlayer player, float partialTick) {
        Minecraft mc2 = Minecraft.getInstance();
        if (mc2.isPaused() || !mc2.isWindowActive()) {
            lastFrameNano = -1L;
            return lastComputedOffset;
        }

        long now = System.nanoTime();
        float dt;
        if (lastFrameNano < 0L) {
            dt = 1f / 60f;
            MOUSE_LEAD.reset();
        } else {
            dt = (now - lastFrameNano) / 1_000_000_000f;
            if (dt > 0.1f) {
                dt = 0.1f;
                MOUSE_LEAD.reset();
            }
            if (dt < 0.001f) dt = 0.001f;
        }
        lastFrameNano = now;

        float time = gameTime + partialTick * (1f / 20f);

        PlayerState state = (lastState != null) ? lastState : PlayerState.from(player);

        HandycamConfig cfg = HandycamConfig.get();
        if (!cfg.effectsEnabled) {
            lastComputedOffset = CameraOffset.ZERO;
            MOUSE_LEAD.reset();
            return CameraOffset.ZERO;
        }
        float blendTarget = ((cfg.disableInCreativeFlight && state.isCreativeFlying) || state.isSleeping) ? 0f : 1f;
        if (fadeBlend < blendTarget) {
            fadeBlend = Math.min(blendTarget, fadeBlend + FADE_SPEED * dt);
        } else if (fadeBlend > blendTarget) {
            fadeBlend = Math.max(blendTarget, fadeBlend - FADE_SPEED * dt);
        }

        if (fadeBlend == 0f) {
            lastComputedOffset = CameraOffset.ZERO;
            MOUSE_LEAD.reset();
            return CameraOffset.ZERO;
        }

        if (cfg.mouseLeadEnabled && !state.isSleeping) MOUSE_LEAD.sampleRotation(player, dt);
        float[] s = scratch;
        s[0] = 0f; s[1] = 0f; s[2] = 0f; s[3] = 0f;
        for (ShakeLayer layer : LAYERS) {
            CameraOffset o = layer.compute(state, time, dt);
            s[0] += o.pitch;
            s[1] += o.yaw;
            s[2] += o.roll;
            s[3] += o.y;
        }

        // Zoom magnifies angular shake on screen; shrink it by the zoom ratio so it looks the same as unzoomed.
        float k = fadeBlend * ZoomCompensation.shakeScale();
        if (k < 1f) {
            s[0] *= k;
            s[1] *= k;
            s[2] *= k;
            s[3] *= k;
        }

        CameraOffset sum = new CameraOffset(s[0], s[1], s[2], s[3]);
        lastComputedOffset = sum;
        return sum;
    }

    public static void onExplosion(double ex, double ey, double ez) {
        HandycamConfig cfg = HandycamConfig.get();
        if (!cfg.explosionEnabled) return;
        triggerExplosionShake(ex, ey, ez, cfg, 1.0f);
    }

    public static void onItemEaten() {
        EAT.onItemEaten();
    }

    public static void onLightning(double ex, double ey, double ez) {
        HandycamConfig cfg = HandycamConfig.get();
        if (!cfg.lightningEnabled) return;
        triggerExplosionShake(ex, ey, ez, cfg, 1.35f);
    }

    private static void triggerExplosionShake(double ex, double ey, double ez, HandycamConfig cfg, float severityMult) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        double dx = mc.player.getX() - ex;
        double dy = mc.player.getEyeY() - ey;
        double dz = mc.player.getZ() - ez;
        float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);

        float maxDist = cfg.explosionMaxDistance;
        if (dist >= maxDist) return;

        float t = 1f - dist / maxDist;
        float severity = t * t * t * severityMult;
        EXPLOSION.onExplosion(severity);
    }

}
