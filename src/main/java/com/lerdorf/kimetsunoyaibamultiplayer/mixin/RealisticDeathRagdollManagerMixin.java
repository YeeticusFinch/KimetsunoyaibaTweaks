package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.util.EntityTagHelper;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds tagged biped entities to Realistic Death's humanoid-mob allowlist.
 *
 * <p>The target mod still owns the mob-death loop and the resulting
 * {@code Ragdoll} lifecycle. The return injection preserves its original
 * result, then broadens only the unsupported-entity case when Realistic
 * Death's own client settings allow mob ragdolls.</p>
 */
@Mixin(targets = "dev.realisticdeath.client.RagdollManager", remap = false)
@Pseudo
public abstract class RealisticDeathRagdollManagerMixin {
    @Inject(
        method = "ragdollsMob",
        at = @At("RETURN"),
        cancellable = true,
        remap = false
    )
    private static void allowTaggedBipeds(
            LivingEntity entity,
            CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()
            && realisticDeathMobRagdollsEnabled()
            && entity.getType().is(EntityTagHelper.REALISTIC_DEATH_BIPEDS)) {
            cir.setReturnValue(true);
        }
    }

    /**
     * Read the optional mod's config without linking this mod against its
     * classes. This keeps Realistic Death a true optional dependency.
     */
    private static boolean realisticDeathMobRagdollsEnabled() {
        String[] configClassNames = {
            "dev.realisticdeath.client.ClientConfig",
            "dev.realisticdeath.client.config.ClientConfig"
        };
        for (String configClassName : configClassNames) {
            try {
                Class<?> configClass = Class.forName(
                    configClassName,
                    false,
                    RealisticDeathRagdollManagerMixin.class.getClassLoader());

                return readBooleanConfigValue(configClass, "ENABLED")
                    && readBooleanConfigValue(configClass, "MOB_DEATHS");
            } catch (ClassNotFoundException ignored) {
                // Try the alternate package used by some builds.
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                // If the optional config shape changes, fail closed rather
                // than enabling custom mob ragdolls against unknown settings.
                return false;
            }
        }
        return false;
    }

    private static boolean readBooleanConfigValue(Class<?> configClass, String fieldName)
            throws ReflectiveOperationException {
        java.lang.reflect.Field field = configClass.getDeclaredField(fieldName);
        field.setAccessible(true);
        Object value = field.get(null);
        if (value instanceof Boolean booleanValue) {
            return booleanValue;
        }

        java.lang.reflect.Method get = value.getClass().getMethod("get");
        Object resolved = get.invoke(value);
        return resolved instanceof Boolean booleanValue && booleanValue;
    }
}
