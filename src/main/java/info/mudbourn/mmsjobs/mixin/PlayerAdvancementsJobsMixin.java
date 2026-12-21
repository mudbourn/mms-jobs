package info.mudbourn.mmsjobs.mixin;

import info.mudbourn.mmsjobs.JobAdvancements;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Set;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsJobsMixin {

    @Shadow
    private AdvancementTree tree;

    @Shadow
    @Final
    private Set<AdvancementHolder> progressChanged;

    @Shadow
    @Final
    private Set<AdvancementNode> rootsToUpdate;

    @Shadow
    private boolean isFirstPacket;

    @Unique
    private Set<String> mmsJobs$held = Set.of();

    @Shadow
    public abstract void flushDirty(ServerPlayer player, boolean showAdvancements);

    @Inject(
        method = "flushDirty",
        at = @At("HEAD")
    )
    private void mmsJobs$followJobs(
        ServerPlayer player,
        boolean showAdvancements,
        CallbackInfo ci
    ) {
        Set<String> held = JobAdvancements.held(player);

        if (held.equals(this.mmsJobs$held)) return;

        this.mmsJobs$held = held;

        AdvancementNode root = this.tree.get(JobAdvancements.ROOT);

        if (root == null) return;

        this.rootsToUpdate.add(root);

        if (this.isFirstPacket) return;

        Set<AdvancementHolder> earned = new HashSet<>(this.progressChanged);

        this.flushDirty(
            player,
            false
        );

        this.progressChanged.addAll(earned);
    }

    @ModifyArg(
        method = "updateTreeVisibility",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator;evaluateVisibility(Lnet/minecraft/advancements/AdvancementNode;Ljava/util/function/Predicate;Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output;)V"
        ),
        index = 2
    )
    private AdvancementVisibilityEvaluator.Output mmsJobs$hideOtherJobs(AdvancementVisibilityEvaluator.Output output) {
        return (node, visible) -> output.accept(
            node,
            visible && JobAdvancements.shows(
                this.mmsJobs$held,
                node.holder().id()
            )
        );
    }
}
