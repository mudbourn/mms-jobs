package info.mudbourn.mmsjobs.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsjobs.MageMagic;
import net.minecraft.world.entity.LivingEntity;
import net.spell_engine.internals.impact.SpellImpacts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpellImpacts.class)
public class SpellHealMixin {

    @WrapOperation(
        method = "performImpact",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;heal(F)V"
        )
    )
    private static void mmsJobs$payHeal(
        LivingEntity target,
        float amount,
        Operation<Void> original,
        @Local(argsOnly = true) LivingEntity caster
    ) {
        float before = target.getHealth();

        original.call(
            target,
            amount
        );

        MageMagic.healed(
            caster,
            target,
            target.getHealth() - before
        );
    }
}
