package com.lerdorf.kimetsunoyaibamultiplayer.entities.ai;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingForm;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingTechnique;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.EnhancedBeastForms;
import com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig;
import com.lerdorf.kimetsunoyaibamultiplayer.util.BreathingFormAnnouncementHelper;

import net.mcreator.kimetsunoyaiba.entity.InosukeEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Lets the base-mod Inosuke use the same enhanced Beast Breathing forms as
 * players and this mod's breathing slayer entities.
 */
public final class InosukeEnhancedBreathingGoal extends Goal {
    private static final BreathingTechnique BEAST_BREATHING =
        EnhancedBeastForms.createBeastBreathing();
    private static final int ATTACK_RANGE = 24;
    private static final int MIN_COOLDOWN_TICKS = 40;

    private final InosukeEntity inosuke;
    private int cooldownTicks;

    public InosukeEnhancedBreathingGoal(InosukeEntity inosuke) {
        this.inosuke = inosuke;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (cooldownTicks > 0) {
            cooldownTicks--;
            return false;
        }

        if (!EnhancedBreathingConfig.enhancedBeastBreathing
            || inosuke.level().isClientSide
            || !inosuke.isAlive()
            || inosuke.isDeadOrDying()
            || inosuke.getMainHandItem().isEmpty()) {
            return false;
        }

        // The long-range Beast forms need the target selector to retain
        // enemies out to the Eleventh Fang/Eighth Form distances.
        if (inosuke.getAttribute(Attributes.FOLLOW_RANGE) != null
            && inosuke.getAttributeValue(Attributes.FOLLOW_RANGE) < 100.0D) {
            inosuke.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(100.0D);
        }

        LivingEntity target = inosuke.getTarget();
        boolean incomingProjectile = EnhancedBeastForms.hasIncomingProjectile(inosuke);
        boolean obscured = EnhancedBeastForms.isObscuredBySmokeOrMist(inosuke);
        if (target == null && !incomingProjectile && !obscured) {
            return false;
        }
        if (target != null && !target.isAlive()) {
            return false;
        }
        if (target != null
            && inosuke.distanceToSqr(target) > ATTACK_RANGE * ATTACK_RANGE
            && !hasCombatFormForTarget(target)) {
            return false;
        }

        // Keep the mob's normal melee goal responsive while using forms
        // occasionally, rather than casting every time the goal is evaluated.
        return inosuke.getRandom().nextDouble() < 0.15D / 20.0D;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        LivingEntity target = inosuke.getTarget();
        boolean defensiveTenth = EnhancedBeastForms.hasIncomingProjectile(inosuke)
            || EnhancedBeastForms.isObscuredBySmokeOrMist(inosuke);
        if (target == null && !defensiveTenth) {
            return;
        }
        if (target != null && !target.isAlive()) {
            return;
        }

        if (target != null) {
            inosuke.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }

        List<BreathingForm> availableForms = new ArrayList<>();
        for (BreathingForm form : BEAST_BREATHING.getForms()) {
            if (form.canUse(inosuke)
                && EnhancedBeastForms.isCombatFormAllowed(form, inosuke, target)) {
                availableForms.add(form);
            }
        }

        if (availableForms.isEmpty()) {
            cooldownTicks = MIN_COOLDOWN_TICKS;
            return;
        }

        BreathingForm form = availableForms.get(
            inosuke.getRandom().nextInt(availableForms.size()));
        if (!form.execute(inosuke, inosuke.level())) {
            cooldownTicks = MIN_COOLDOWN_TICKS;
            return;
        }

        BreathingFormAnnouncementHelper.announceCustomForm(
            inosuke, form.getDisplayName(), BEAST_BREATHING.getTechniqueColor());
        cooldownTicks = Math.max(
            MIN_COOLDOWN_TICKS, form.getCooldownSeconds() * 20);
    }

    private boolean hasCombatFormForTarget(LivingEntity target) {
        for (BreathingForm form : BEAST_BREATHING.getForms()) {
            if (form.canUse(inosuke)
                && EnhancedBeastForms.isCombatFormAllowed(form, inosuke, target)) {
                return true;
            }
        }
        return false;
    }
}
