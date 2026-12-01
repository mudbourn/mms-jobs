package info.mudbourn.mmsjobs.mixin;

import info.mudbourn.mmsjobs.LuckyDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

// Lucky Finds chance to double the drops of an ore the player breaks.
@Mixin(Block.class)
public class LuckyOreDropsMixin {

    @Inject(
        method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemInstance;)Ljava/util/List;",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void mmsJobs$luckyOres(
        BlockState state,
        ServerLevel level,
        BlockPos pos,
        BlockEntity blockEntity,
        Entity breaker,
        ItemInstance tool,
        CallbackInfoReturnable<List<ItemStack>> cir
    ) {
        ServerPlayer player = breaker instanceof ServerPlayer serverPlayer ? serverPlayer : null;
        cir.setReturnValue(LuckyDrops.oreDrops(state, cir.getReturnValue(), player, level.getRandom()));
    }
}
