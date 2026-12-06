package info.mudbourn.mmsjobs.mixin;

import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Arc condition lists are joined into a fresh component instead of appending onto a cached name. */
@Mixin(targets = {
        "com.daqem.arc.data.condition.entity.EntityTypesCondition",
        "com.daqem.arc.data.condition.item.ItemsCondition"
})
public class ConditionListJoinMixin {

    @Inject(
            method = {
                    "lambda$getDescription$0(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/Component;",
                    "lambda$getDescription$1(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/Component;"
            },
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void mmsJobs$joinFresh(Component first, Component second, CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(Component.empty().append(first).append(", ").append(second));
    }
}
