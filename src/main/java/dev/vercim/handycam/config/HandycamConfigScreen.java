package dev.vercim.handycam.config;

import java.util.List;
import me.shedaniel.clothconfig2.api.AbstractConfigEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import me.shedaniel.clothconfig2.api.Requirement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class HandycamConfigScreen {

    private static int norm(float v, float def) { return Math.round(v / def * 100f); }

    private static float denorm(int n, float def) { return n / 100f * def; }

    public static Screen create(Screen parent, Runnable saveCallback) {
        ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(Component.translatable("handycam.config.title"));
        builder.setGlobalized(true);
        builder.setGlobalizedExpanded(true);

        HandycamConfig cfg = HandycamConfig.get();
        ConfigEntryBuilder e = builder.entryBuilder();

        ConfigCategory general = category(builder, "general");

        general.addEntry(e.startBooleanToggle(Component.translatable("handycam.config.effects_enabled"), cfg.effectsEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.effects_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.effectsEnabled = v)
            .build());

        general.addEntry(e.startIntSlider(Component.translatable("handycam.config.global_intensity"),
                norm(cfg.masterIntensity, 1.6f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.global_intensity.tooltip"))
            .setSaveConsumer(v -> cfg.masterIntensity = denorm(v, 1.6f))
            .build());

        ConfigCategory advancedCategory = category(builder, "advanced");

        advancedCategory.addEntry(e.startBooleanToggle(Component.translatable("handycam.config.disable_in_creative_flight"), cfg.disableInCreativeFlight)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.disable_in_creative_flight.tooltip"))
            .setSaveConsumer(v -> cfg.disableInCreativeFlight = v)
            .build());
        advancedCategory.addEntry(e.startBooleanToggle(Component.translatable("handycam.config.enable_effects_third_person"), cfg.enableEffectsThirdPerson)
            .setDefaultValue(false)
            .setTooltip(Component.translatable("handycam.config.enable_effects_third_person.tooltip"))
            .setSaveConsumer(v -> cfg.enableEffectsThirdPerson = v)
            .build());
        advancedCategory.addEntry(e.startBooleanToggle(Component.translatable("handycam.config.enable_vanilla_fov"), cfg.enableVanillaFov)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.enable_vanilla_fov.tooltip"))
            .setSaveConsumer(v -> cfg.enableVanillaFov = v)
            .build());

        var hideCrosshairToggle = e.startBooleanToggle(Component.translatable("handycam.config.hide_crosshair"), cfg.hideCrosshair)
            .setDefaultValue(false)
            .setTooltip(Component.translatable("handycam.config.hide_crosshair.tooltip"))
            .setSaveConsumer(v -> cfg.hideCrosshair = v)
            .build();
        advancedCategory.addEntry(hideCrosshairToggle);
        Requirement crosshairVisible = Requirement.isFalse(hideCrosshairToggle::getValue);

        advancedCategory.addEntry(e.startBooleanToggle(Component.translatable("handycam.config.hide_hands"), cfg.hideHands)
            .setDefaultValue(false)
            .setTooltip(Component.translatable("handycam.config.hide_hands.tooltip"))
            .setSaveConsumer(v -> cfg.hideHands = v)
            .build());

        var advancedToggle = e.startBooleanToggle(Component.translatable("handycam.config.advanced_settings"), cfg.advancedSettings)
            .setDefaultValue(false)
            .setTooltip(Component.translatable("handycam.config.advanced_settings.tooltip"))
            .setSaveConsumer(v -> cfg.advancedSettings = v)
            .build();
        advancedCategory.addEntry(advancedToggle);
        Requirement advanced = Requirement.isTrue(advancedToggle::getValue);
        Requirement advancedCrosshair = Requirement.all(advanced, crosshairVisible);

        ConfigCategory tilt = category(builder, "directional_tilt");

        var forwardTiltGroup = group(e, "forwardTilt");
        var forwardTiltToggle = e.startBooleanToggle(Component.translatable("handycam.config.forward_tilt_enabled"), cfg.forwardTiltEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.forward_tilt_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.forwardTiltEnabled = v)
            .build();
        forwardTiltGroup.add(forwardTiltToggle);

        forwardTiltGroup.add(e.startIntSlider(Component.translatable("handycam.config.forward_tilt_intensity"),
                norm(cfg.forwardTiltIntensity, 2.4f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.forward_tilt_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(forwardTiltToggle::getValue))
            .setSaveConsumer(v -> cfg.forwardTiltIntensity = denorm(v, 2.4f))
            .build());

        forwardTiltGroup.add(e.startIntSlider(Component.translatable("handycam.config.forward_tilt_decay"),
                norm(cfg.forwardTiltDecay, 1f), 25, 300)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.forward_tilt_decay.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(forwardTiltToggle::getValue))
            .setSaveConsumer(v -> cfg.forwardTiltDecay = denorm(v, 1f))
            .build());
        tilt.addEntry(forwardTiltGroup.build());

        var strafeTiltGroup = group(e, "strafeTilt");
        var strafeTiltToggle = e.startBooleanToggle(Component.translatable("handycam.config.strafe_tilt_enabled"), cfg.strafeTiltEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.strafe_tilt_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.strafeTiltEnabled = v)
            .build();
        strafeTiltGroup.add(strafeTiltToggle);

        strafeTiltGroup.add(e.startIntSlider(Component.translatable("handycam.config.strafe_tilt_intensity"),
                norm(cfg.strafeTiltIntensity, 2.4f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.strafe_tilt_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(strafeTiltToggle::getValue))
            .setSaveConsumer(v -> cfg.strafeTiltIntensity = denorm(v, 2.4f))
            .build());

        strafeTiltGroup.add(e.startIntSlider(Component.translatable("handycam.config.strafe_tilt_decay"),
                norm(cfg.strafeTiltDecay, 1f), 25, 300)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.strafe_tilt_decay.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(strafeTiltToggle::getValue))
            .setSaveConsumer(v -> cfg.strafeTiltDecay = denorm(v, 1f))
            .build());
        tilt.addEntry(strafeTiltGroup.build());

        ConfigCategory idle = category(builder, "breath_idle");

        var breathGroup = group(e, "breath");
        var breathToggle = e.startBooleanToggle(Component.translatable("handycam.config.breath_enabled"), cfg.breathEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.breath_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.breathEnabled = v)
            .build();
        breathGroup.add(breathToggle);

        breathGroup.add(e.startIntSlider(Component.translatable("handycam.config.breath_intensity"),
                norm(cfg.breathIntensity, 1f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.breath_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(breathToggle::getValue))
            .setSaveConsumer(v -> cfg.breathIntensity = denorm(v, 1f))
            .build());
        idle.addEntry(breathGroup.build());

        var idleGroup = group(e, "idle");
        var idleToggle = e.startBooleanToggle(Component.translatable("handycam.config.idle_enabled"), cfg.idleEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.idle_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.idleEnabled = v)
            .build();
        idleGroup.add(idleToggle);

        idleGroup.add(e.startIntSlider(Component.translatable("handycam.config.idle_intensity"),
                norm(cfg.idleIntensity, 1.5f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.idle_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(idleToggle::getValue))
            .setSaveConsumer(v -> cfg.idleIntensity = denorm(v, 1.5f))
            .build());

        idleGroup.add(e.startIntSlider(Component.translatable("handycam.config.idle_frequency"),
                norm(cfg.idleFrequency, 0.5f), 25, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.idle_frequency.tooltip"))
            .setRequirement(Requirement.isTrue(idleToggle::getValue))
            .setSaveConsumer(v -> cfg.idleFrequency = denorm(v, 0.5f))
            .build());

        idleGroup.add(e.startIntSlider(Component.translatable("handycam.config.hand_tremor"),
                norm(cfg.idleTremorScale, 0.75f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.hand_tremor.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(idleToggle::getValue))
            .setSaveConsumer(v -> cfg.idleTremorScale = denorm(v, 0.75f))
            .build());
        idle.addEntry(idleGroup.build());

        ConfigCategory movement = category(builder, "walk_sprint");

        var walkBobToggle = e.startBooleanToggle(Component.translatable("handycam.config.walk_bob_enabled"), cfg.walkBobEnabled)
            .setDefaultValue(false)
            .setTooltip(Component.translatable("handycam.config.walk_bob_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.walkBobEnabled = v)
            .build();
        movement.addEntry(walkBobToggle);

        movement.addEntry(e.startIntSlider(Component.translatable("handycam.config.bob_intensity"),
                norm(cfg.walkBobIntensity, 2.5f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.bob_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(walkBobToggle::getValue))
            .setSaveConsumer(v -> cfg.walkBobIntensity = denorm(v, 2.5f))
            .build());

        movement.addEntry(e.startIntSlider(Component.translatable("handycam.config.step_frequency"),
                norm(cfg.walkBobFrequency, 0.9f), 25, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.step_frequency.tooltip"))
            .setRequirement(Requirement.isTrue(walkBobToggle::getValue))
            .setSaveConsumer(v -> cfg.walkBobFrequency = denorm(v, 0.9f))
            .build());

        movement.addEntry(e.startIntSlider(Component.translatable("handycam.config.sprint_bob_boost"),
                norm(cfg.sprintBobMult, 1.8f), 50, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.sprint_bob_boost.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(walkBobToggle::getValue))
            .setSaveConsumer(v -> cfg.sprintBobMult = denorm(v, 1.8f))
            .build());

        ConfigCategory jump = category(builder, "jump_crouch");

        var jumpGroup = group(e, "jump");
        var jumpToggle = e.startBooleanToggle(Component.translatable("handycam.config.jump_enabled"), cfg.jumpEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.jump_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.jumpEnabled = v)
            .build();
        jumpGroup.add(jumpToggle);

        jumpGroup.add(e.startIntSlider(Component.translatable("handycam.config.jump_intensity"),
                norm(cfg.jumpIntensity, 4.1f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.jump_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(jumpToggle::getValue))
            .setSaveConsumer(v -> cfg.jumpIntensity = denorm(v, 4.1f))
            .build());

        jumpGroup.add(e.startIntSlider(Component.translatable("handycam.config.jump_decay"),
                norm(cfg.jumpDecay, 6.0f), 25, 300)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.jump_decay.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(jumpToggle::getValue))
            .setSaveConsumer(v -> cfg.jumpDecay = denorm(v, 6.0f))
            .build());
        jump.addEntry(jumpGroup.build());

        var landingGroup = group(e, "landing");
        var landingToggle = e.startBooleanToggle(Component.translatable("handycam.config.landing_enabled"), cfg.landingEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.landing_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.landingEnabled = v)
            .build();
        landingGroup.add(landingToggle);

        landingGroup.add(e.startIntSlider(Component.translatable("handycam.config.landing_intensity"),
                norm(cfg.landingIntensity, 3.85f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.landing_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(landingToggle::getValue))
            .setSaveConsumer(v -> cfg.landingIntensity = denorm(v, 3.85f))
            .build());
        jump.addEntry(landingGroup.build());

        var crouchGroup = group(e, "crouch");
        var crouchToggle = e.startBooleanToggle(Component.translatable("handycam.config.crouch_enabled"), cfg.crouchEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.crouch_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.crouchEnabled = v)
            .build();
        crouchGroup.add(crouchToggle);

        crouchGroup.add(e.startIntSlider(Component.translatable("handycam.config.crouch_intensity"),
                norm(cfg.crouchIntensity, 3.2f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.crouch_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(crouchToggle::getValue))
            .setSaveConsumer(v -> cfg.crouchIntensity = denorm(v, 3.2f))
            .build());
        jump.addEntry(crouchGroup.build());

        ConfigCategory mouse = category(builder, "mouse_cursor");

        var cameraSwayGroup = group(e, "cameraSway");
        var cameraSwayToggle = e.startBooleanToggle(Component.translatable("handycam.config.camera_sway_enabled"), cfg.cameraSwayEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.camera_sway_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.cameraSwayEnabled = v)
            .build();
        cameraSwayGroup.add(cameraSwayToggle);

        cameraSwayGroup.add(e.startIntSlider(Component.translatable("handycam.config.turn_sway"),
                norm(cfg.turnSway, 0.096f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.turn_sway.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(cameraSwayToggle::getValue))
            .setSaveConsumer(v -> cfg.turnSway = denorm(v, 0.096f))
            .build());
        cameraSwayGroup.add(e.startEnumSelector(Component.translatable("handycam.config.sway_direction"),
                HandycamConfig.SwayMode.class, cfg.cameraSwayMode)
            .setDefaultValue(HandycamConfig.SwayMode.LEAD)
            .setTooltip(Component.translatable("handycam.config.sway_direction.tooltip"))
            .setRequirement(Requirement.isTrue(cameraSwayToggle::getValue))
            .setEnumNameProvider(v -> Component.translatable(
                v == HandycamConfig.SwayMode.LEAD ? "handycam.config.sway_mode.lead" : "handycam.config.sway_mode.lag"
            ))
            .setSaveConsumer(v -> cfg.cameraSwayMode = v)
            .build());

        cameraSwayGroup.add(e.startIntSlider(Component.translatable("handycam.config.max_turn_roll"),
                norm(cfg.maxTurnRoll, 3.0f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.max_turn_roll.tooltip"))
            .setRequirement(Requirement.isTrue(cameraSwayToggle::getValue))
            .setSaveConsumer(v -> cfg.maxTurnRoll = denorm(v, 3.0f))
            .build());

        cameraSwayGroup.add(e.startIntSlider(Component.translatable("handycam.config.yaw_sway"),
                norm(cfg.swayYawLag, 0.08f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.yaw_sway.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(cameraSwayToggle::getValue))
            .setSaveConsumer(v -> cfg.swayYawLag = denorm(v, 0.08f))
            .build());

        cameraSwayGroup.add(e.startIntSlider(Component.translatable("handycam.config.pitch_sway"),
                norm(cfg.swayPitchLag, 0.14f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.pitch_sway.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(cameraSwayToggle::getValue))
            .setSaveConsumer(v -> cfg.swayPitchLag = denorm(v, 0.14f))
            .build());
        mouse.addEntry(cameraSwayGroup.build());

        var crosshairDriftGroup = group(e, "crosshairDrift");
        var crosshairDriftToggle = e.startBooleanToggle(Component.translatable("handycam.config.crosshair_drift_enabled"), cfg.mouseLeadEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.crosshair_drift_enabled.tooltip"))
            .setDisplayRequirement(crosshairVisible)
            .setSaveConsumer(v -> cfg.mouseLeadEnabled = v)
            .build();
        crosshairDriftGroup.add(crosshairDriftToggle);

        crosshairDriftGroup.add(e.startIntSlider(Component.translatable("handycam.config.mouse_sway_scale"),
                norm(cfg.mouseSwayScale, 0.3f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.mouse_sway_scale.tooltip"))
            .setDisplayRequirement(advancedCrosshair)
            .setRequirement(Requirement.isTrue(crosshairDriftToggle::getValue))
            .setSaveConsumer(v -> cfg.mouseSwayScale = denorm(v, 0.3f))
            .build());

        crosshairDriftGroup.add(e.startIntSlider(Component.translatable("handycam.config.crosshair_vertical_drift"),
                norm(cfg.verticalDriftIntensity, 0.9f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.crosshair_vertical_drift.tooltip"))
            .setDisplayRequirement(advancedCrosshair)
            .setRequirement(Requirement.isTrue(crosshairDriftToggle::getValue))
            .setSaveConsumer(v -> cfg.verticalDriftIntensity = denorm(v, 0.9f))
            .build());

        crosshairDriftGroup.add(e.startIntSlider(Component.translatable("handycam.config.mouse_sway_smoothness"),
                norm(cfg.mouseSwaySmoothing, 0.09f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.mouse_sway_smoothness.tooltip"))
            .setDisplayRequirement(crosshairVisible)
            .setRequirement(Requirement.isTrue(crosshairDriftToggle::getValue))
            .setSaveConsumer(v -> cfg.mouseSwaySmoothing = denorm(v, 0.09f))
            .build());
        crosshairDriftGroup.setDisplayRequirement(crosshairVisible);
        mouse.addEntry(crosshairDriftGroup.build());

        ConfigCategory eat = category(builder, "eating_drinking");

        var eatToggle = e.startBooleanToggle(Component.translatable("handycam.config.eat_enabled"), cfg.eatEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.eat_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.eatEnabled = v)
            .build();
        eat.addEntry(eatToggle);

        eat.addEntry(e.startIntSlider(Component.translatable("handycam.config.eat_intensity"),
                norm(cfg.eatIntensity, 1.5f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.eat_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(eatToggle::getValue))
            .setSaveConsumer(v -> cfg.eatIntensity = denorm(v, 1.5f))
            .build());

        eat.addEntry(e.startIntSlider(Component.translatable("handycam.config.eat_sway_amount"),
                norm(cfg.eatSwayAmount, 1.2f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.eat_sway_amount.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(eatToggle::getValue))
            .setSaveConsumer(v -> cfg.eatSwayAmount = denorm(v, 1.2f))
            .build());

        eat.addEntry(e.startEnumSelector(Component.translatable("handycam.config.eat_sway_direction"),
                HandycamConfig.EatSwayDirection.class, cfg.eatSwayDirection)
            .setDefaultValue(HandycamConfig.EatSwayDirection.RANDOM)
            .setTooltip(Component.translatable("handycam.config.eat_sway_direction.tooltip"))
            .setRequirement(Requirement.isTrue(eatToggle::getValue))
            .setEnumNameProvider(v -> Component.translatable(
                v == HandycamConfig.EatSwayDirection.RIGHT  ? "handycam.config.eat_sway_direction.right"  :
                v == HandycamConfig.EatSwayDirection.LEFT   ? "handycam.config.eat_sway_direction.left"   :
                                                              "handycam.config.eat_sway_direction.random"
            ))
            .setSaveConsumer(v -> cfg.eatSwayDirection = v)
            .build());

        ConfigCategory hit = category(builder, "swing_damage");

        var hitGroup = group(e, "hit");
        var hitToggle = e.startBooleanToggle(Component.translatable("handycam.config.hit_enabled"), cfg.hitEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.hit_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.hitEnabled = v)
            .build();
        hitGroup.add(hitToggle);

        hitGroup.add(e.startIntSlider(Component.translatable("handycam.config.hit_intensity"),
                norm(cfg.hitIntensity, 2f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.hit_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(hitToggle::getValue))
            .setSaveConsumer(v -> cfg.hitIntensity = denorm(v, 2f))
            .build());

        hitGroup.add(e.startIntSlider(Component.translatable("handycam.config.hit_decay"),
                norm(cfg.hitDecay, 20f), 25, 300)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.hit_decay.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(hitToggle::getValue))
            .setSaveConsumer(v -> cfg.hitDecay = denorm(v, 20f))
            .build());
        hit.addEntry(hitGroup.build());

        var damageGroup = group(e, "damage");
        var damageToggle = e.startBooleanToggle(Component.translatable("handycam.config.damage_enabled"), cfg.damageEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.damage_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.damageEnabled = v)
            .build();
        damageGroup.add(damageToggle);

        damageGroup.add(e.startIntSlider(Component.translatable("handycam.config.damage_intensity"),
                norm(cfg.damageIntensity, 2f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.damage_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(damageToggle::getValue))
            .setSaveConsumer(v -> cfg.damageIntensity = denorm(v, 2f))
            .build());

        damageGroup.add(e.startIntSlider(Component.translatable("handycam.config.damage_decay"),
                norm(cfg.damageDecay, 1.5f), 25, 300)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.damage_decay.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(damageToggle::getValue))
            .setSaveConsumer(v -> cfg.damageDecay = denorm(v, 1.5f))
            .build());
        hit.addEntry(damageGroup.build());

        ConfigCategory bow = category(builder, "bow_crossbow");

        var bowToggle = e.startBooleanToggle(Component.translatable("handycam.config.bow_enabled"), cfg.bowEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.bow_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.bowEnabled = v)
            .build();
        bow.addEntry(bowToggle);

        bow.addEntry(e.startIntSlider(Component.translatable("handycam.config.bow_recoil_intensity"),
                norm(cfg.bowRecoilIntensity, 2.5f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.bow_recoil_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(bowToggle::getValue))
            .setSaveConsumer(v -> cfg.bowRecoilIntensity = denorm(v, 2.5f))
            .build());

        bow.addEntry(e.startIntSlider(Component.translatable("handycam.config.bow_recoil_decay"),
                norm(cfg.bowRecoilDecay, 9f), 25, 300)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.bow_recoil_decay.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(Requirement.isTrue(bowToggle::getValue))
            .setSaveConsumer(v -> cfg.bowRecoilDecay = denorm(v, 9f))
            .build());

        bow.addEntry(e.startIntSlider(Component.translatable("handycam.config.bow_concentration"),
                norm(cfg.bowConcentration, 0.9f), 0, 111)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.bow_concentration.tooltip"))
            .setRequirement(Requirement.isTrue(bowToggle::getValue))
            .setSaveConsumer(v -> cfg.bowConcentration = Math.min(denorm(v, 0.9f), 1.0f))
            .build());
        bow.addEntry(e.startBooleanToggle(Component.translatable("handycam.config.bow_draw_tilt_enabled"), cfg.bowDrawTiltEnabled)
            .setDefaultValue(false)
            .setTooltip(Component.translatable("handycam.config.bow_draw_tilt_enabled.tooltip"))
            .setRequirement(Requirement.isTrue(bowToggle::getValue))
            .setSaveConsumer(v -> cfg.bowDrawTiltEnabled = v)
            .build());

        var bowCrosshairToggle = e.startBooleanToggle(Component.translatable("handycam.config.bow_crosshair_shrink_enabled"), cfg.bowCrosshairShrinkEnabled)
            .setDefaultValue(false)
            .setTooltip(Component.translatable("handycam.config.bow_crosshair_shrink_enabled.tooltip"))
            .setDisplayRequirement(crosshairVisible)
            .setRequirement(Requirement.isTrue(bowToggle::getValue))
            .setSaveConsumer(v -> cfg.bowCrosshairShrinkEnabled = v)
            .build();
        bow.addEntry(bowCrosshairToggle);

        ConfigCategory explosion = category(builder, "explosions");

        var explosionToggle = e.startBooleanToggle(Component.translatable("handycam.config.explosion_enabled"), cfg.explosionEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.explosion_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.explosionEnabled = v)
            .build();
        explosion.addEntry(explosionToggle);

        var lightningToggle = e.startBooleanToggle(Component.translatable("handycam.config.lightning_enabled"), cfg.lightningEnabled)
            .setDefaultValue(true)
            .setTooltip(Component.translatable("handycam.config.lightning_enabled.tooltip"))
            .setSaveConsumer(v -> cfg.lightningEnabled = v)
            .build();
        explosion.addEntry(lightningToggle);
        Requirement shockwaveEnabled = Requirement.isTrue(() -> explosionToggle.getValue() || lightningToggle.getValue());

        explosion.addEntry(e.startIntSlider(Component.translatable("handycam.config.explosion_intensity"),
                norm(cfg.explosionIntensity, 1.5f), 0, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.explosion_intensity.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(shockwaveEnabled)
            .setSaveConsumer(v -> cfg.explosionIntensity = denorm(v, 1.5f))
            .build());

        explosion.addEntry(e.startIntSlider(Component.translatable("handycam.config.explosion_decay"),
                norm(cfg.explosionDecay, 0.8f), 25, 300)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.explosion_decay.tooltip"))
            .setDisplayRequirement(advanced)
            .setRequirement(shockwaveEnabled)
            .setSaveConsumer(v -> cfg.explosionDecay = denorm(v, 0.8f))
            .build());

        explosion.addEntry(e.startIntSlider(Component.translatable("handycam.config.explosion_max_distance"),
                norm(cfg.explosionMaxDistance, 20f), 10, 200)
            .setDefaultValue(100)
            .setTooltip(Component.translatable("handycam.config.explosion_max_distance.tooltip"))
            .setRequirement(shockwaveEnabled)
            .setSaveConsumer(v -> cfg.explosionMaxDistance = denorm(v, 20f))
            .build());

        for (ConfigCategory section : List.of(general, advancedCategory, tilt, idle, movement, jump,
                mouse, eat, hit, bow, explosion)) {
            linkEntries(section);
        }

        //? if >=1.21 {
        builder.setDefaultBackgroundTexture(null);
        //?}
        builder.setSavingRunnable(saveCallback);

        return builder.build();
    }

    private static ConfigCategory category(ConfigBuilder builder, String name) {
        return builder.getOrCreateCategory(Component.translatable("handycam.config.category." + name)
            .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
    }

    private static SubCategoryBuilder group(ConfigEntryBuilder builder, String name) {
        return builder.startSubCategory(Component.translatable("handycam.config.group." + name)
            .withStyle(ChatFormatting.YELLOW)).setExpanded(true);
    }

    private static void linkEntries(ConfigCategory category) {
        for (Object item : category.getEntries()) {
            if (item instanceof AbstractConfigEntry<?> entry) link(entry);
        }
    }

    private static void link(AbstractConfigEntry<?> entry) {
        // Cloth treats an empty list as a clickable leaf and null as a hidden reference.
        var children = entry.getReferenceProviderEntries();
        if (children == null) {
            children = List.of();
        } else {
            for (var child : children) link(child.provideReferenceEntry());
        }

        var links = children;
        Requirement visible = entry.getDisplayRequirement();
        entry.setReferenceProviderEntries(visible == null || visible.check() ? links : null);
        if (visible != null) {
            entry.setDisplayRequirement(() -> {
                boolean show = visible.check();
                if (show != (entry.getReferenceProviderEntries() != null)) {
                    entry.setReferenceProviderEntries(show ? links : null);
                    entry.requestReferenceRebuilding();
                }
                return show;
            });
        }
    }
}
