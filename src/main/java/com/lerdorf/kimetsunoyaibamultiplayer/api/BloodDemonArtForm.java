package com.lerdorf.kimetsunoyaibamultiplayer.api;

import com.lerdorf.kimetsunoyaibamultiplayer.util.LocalizationHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.effects.PuppetryHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.injury.BoneStatusManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;

/**
 * Represents a single blood demon art form.
 */
public class BloodDemonArtForm {
    private final int formId;
    private final String name;
    private final String description;
    private final int cooldownSeconds;
    private final FormEffect effect;
    private final List<BoneRequirement> boneRequirements;

    public BloodDemonArtForm(int formId, String name, String description, int cooldownSeconds, FormEffect effect) {
        this(formId, name, description, cooldownSeconds, effect,
            BoneRequirement.defaults().toArray(new BoneRequirement[0]));
    }

    public BloodDemonArtForm(int formId, String name, String description, int cooldownSeconds,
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
        return LocalizationHelper.bloodDemonArtFormKey(formId);
    }

    public Component getDisplayName() {
        return LocalizationHelper.bloodDemonArtForm(formId);
    }

    public String getDescription() {
        return description;
    }

    public int getCooldownSeconds() {
        return cooldownSeconds;
    }

    public List<BoneRequirement> getBoneRequirements() {
        return boneRequirements;
    }

    public boolean canUse(LivingEntity entity) {
        return BoneStatusManager.canUse(entity, boneRequirements);
    }

    public boolean execute(LivingEntity entity, Level level) {
        if (PuppetryHandler.isAbilityUseBlocked(entity)) {
            return false;
        }
        if (!canUse(entity)) {
            return false;
        }
        var previousGravityFrame = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.enter(entity);
        try {
            effect.execute(entity, level, formId);
        } finally {
            com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.restore(previousGravityFrame);
        }
        return true;
    }

    public interface FormEffect {
        void execute(LivingEntity entity, Level level, int formId);
    }
}
