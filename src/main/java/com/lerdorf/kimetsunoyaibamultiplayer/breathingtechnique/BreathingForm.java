package com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique;

import com.lerdorf.kimetsunoyaibamultiplayer.util.LocalizationHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.effects.PuppetryHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BoneRequirement;
import com.lerdorf.kimetsunoyaibamultiplayer.injury.BoneStatusManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

import java.util.Arrays;
import java.util.List;
/**
 * Represents a single breathing form with its animations, particles, sounds, and effects
 */
public class BreathingForm {
    private final int formId;           // Unique form ID (20001-20007 for Mist, 22001-22006 for Love)
    private final String name;
    private final String description;
    private final int cooldownSeconds;
    private final FormEffect effect;
    private final List<BoneRequirement> boneRequirements;

    public BreathingForm(int formId, String name, String description, int cooldownSeconds, FormEffect effect) {
        this(formId, name, description, cooldownSeconds, effect,
            BoneRequirement.defaults().toArray(new BoneRequirement[0]));
    }

    public BreathingForm(int formId, String name, String description, int cooldownSeconds,
                         FormEffect effect, BoneRequirement... boneRequirements) {
        this.formId = formId;
        this.name = name;
        this.description = description;
        this.cooldownSeconds = cooldownSeconds;
        this.effect = effect;
        this.boneRequirements = boneRequirements == null
            ? BoneRequirement.defaults() : List.copyOf(Arrays.asList(boneRequirements));
    }

    public int getFormId() {
        return formId;
    }

    public String getName() {
        return name;
    }

    public String getTranslationKey() {
        return LocalizationHelper.breathingFormKey(formId);
    }

    public Component getDisplayName() {
        return LocalizationHelper.breathingForm(formId);
    }

    public String getDescription() {
        return description;
    }

    public int getCooldownSeconds() {
        return cooldownSeconds;
    }

    public FormEffect getEffect() {
        return effect;
    }

    public List<BoneRequirement> getBoneRequirements() {
        return boneRequirements;
    }

    public boolean canUse(LivingEntity entity) {
        return BoneStatusManager.canUse(entity, boneRequirements);
    }

    /**
     * Execute this form's effect with automatic form ID injection.
     * This allows GuardStateHelper to automatically use the correct form ID.
     */
    public boolean execute(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.level.Level level) {
        if (PuppetryHandler.isAbilityUseBlocked(entity)) {
            return false;
        }
        if (!canUse(entity)) {
            return false;
        }
        if (formId >= 25001 && formId <= 25011) {
            BoneStatusManager.healDislocated(entity);
        }
        // All sword forms (players and entities) author their particles, slashes,
        // movement, and attacks in the executor's local gravity-relative axes when a
        // gravity provider is present; vanilla axes otherwise.
        var previousGravityFrame = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.enter(entity);
        try {
            effect.execute(entity, level, this.formId);
        } finally {
            com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.restore(previousGravityFrame);
        }
        return true;
    }

    /**
     * Interface for form effect execution
     * Works with any LivingEntity (players, mobs, custom entities)
     *
     * The formId parameter is automatically injected - use it for GuardStateHelper.setGuardState()
     * This way you only specify the form ID once in the BreathingForm constructor.
     */
    public interface FormEffect {
        void execute(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.level.Level level, int formId);
    }
}
