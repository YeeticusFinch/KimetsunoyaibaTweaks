package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Keeps integrations with optional mods out of the mixin application process
 * when those mods are not installed.
 */
public final class KimetsunoyaibaMixinConfigPlugin implements IMixinConfigPlugin {
    private static final String REALISTIC_DEATH_MIXIN =
        "com.lerdorf.kimetsunoyaibamultiplayer.mixin.RealisticDeathRagdollManagerMixin";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!REALISTIC_DEATH_MIXIN.equals(mixinClassName)) {
            return true;
        }

        // Mixin configuration plugins run before Forge has initialized
        // ModList, so ModList.get() is not safe here. Resource presence avoids
        // loading or initializing the optional target during this early phase.
        return isRealisticDeathTargetAvailable();
    }

    private static boolean isRealisticDeathTargetAvailable() {
        return KimetsunoyaibaMixinConfigPlugin.class.getClassLoader().getResource(
            "dev/realisticdeath/client/RagdollManager.class") != null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass,
                         String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass,
                          String mixinClassName, IMixinInfo mixinInfo) {
    }
}
