package info.mudbourn.mmsjobs;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

// Lucky Finds double drops: a chance per rank to double ore drops and the loot of a mob the player kills.
public final class LuckyDrops {
    private static final float CHANCE_PER_RANK = 0.10F;
    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ores"));

    private LuckyDrops() {}

    // The Lucky Finds rank, with a Fairy's built-in rank I stacked on top.
    public static int rank(ServerPlayer player) {
        int rank = PowerupRanks.rank(player, "explorer", "lucky_finds");
        return FairyOrigin.is(player) ? rank + 1 : rank;
    }

    // Whether this player's luck doubles one drop.
    private static boolean lucky(ServerPlayer player, RandomSource random) {
        int rank = rank(player);
        return rank > 0 && random.nextFloat() < CHANCE_PER_RANK * rank;
    }

    // Ore drops, doubled by chance, leaving the ore block itself alone so silk touch never doubles.
    public static List<ItemStack> oreDrops(BlockState state, List<ItemStack> drops, @Nullable ServerPlayer player, RandomSource random) {
        if (player == null || !state.is(ORES) || !lucky(player, random)) return drops;

        List<ItemStack> doubled = new ArrayList<>(drops.size() * 2);
        for (ItemStack stack : drops) {
            doubled.add(stack);
            if (!stack.isEmpty() && !stack.is(state.getBlock().asItem())) doubled.add(stack.copy());
        }
        return doubled;
    }

    // A pool's rolls for mob loot, doubled by chance for the player who made the kill.
    public static int mobRolls(int rolls, LootContext context) {
        if (rolls <= 0 || context.hasParameter(LootContextParams.BLOCK_STATE)) return rolls;
        if (!context.hasParameter(LootContextParams.DAMAGE_SOURCE)) return rolls;

        ServerPlayer killer = killer(context);
        return killer != null && lucky(killer, context.getRandom()) ? rolls * 2 : rolls;
    }

    // The player credited with a mob kill.
    private static @Nullable ServerPlayer killer(LootContext context) {
        if (context.getOptional(LootContextParams.LAST_DAMAGE_PLAYER) instanceof ServerPlayer killer) return killer;
        return context.getOptional(LootContextParams.ATTACKING_ENTITY) instanceof ServerPlayer attacker ? attacker : null;
    }
}
