package info.mudbourn.mmsjobs;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public final class ExplorerPerks {
    private static final Map<Piglin, UUID> BARTERERS = new WeakHashMap<>();

    private ExplorerPerks() {}

    public static void lootGenerated(ServerPlayer player) {
        JobXpGrants.grant(player, "explorer", JobXpGrants.HARD, JobXpSource.FIND_LOOT);
    }

    public static void haggle(Player player, MerchantOffers offers) {
        float rate = switch (PowerupRanks.rank(player, "explorer", "silver_tongue")) {
            case 4 -> 0.20f;
            case 3 -> 0.15f;
            case 2 -> 0.10f;
            case 1 -> 0.05f;
            default -> 0.0f;
        };
        if (rate == 0.0f) return;

        if (player instanceof ServerPlayer serverPlayer) JobAdvancements.SILVER_TONGUE.grant(serverPlayer);

        for (MerchantOffer offer : offers) {
            int base = offer.getBaseCostA().getCount();
            offer.addToSpecialPriceDiff(-Math.max(1, (int) Math.ceil(base * rate)));
        }
    }

    public static void goldPickedUp(Piglin piglin, Entity thrower) {
        if (thrower instanceof ServerPlayer player) BARTERERS.put(piglin, player.getUUID());
    }

    public static void barter(Piglin piglin, List<ItemStack> items) {
        UUID payer = BARTERERS.remove(piglin);
        if (payer == null || piglin.level().getServer() == null) return;

        ServerPlayer player = piglin.level().getServer().getPlayerList().getPlayer(payer);
        if (player == null) return;

        JobXpGrants.grant(
            player,
            "merchant",
            JobXpGrants.EASY,
            JobXpSource.BARTER
        );

        JobAdvancements.BARTER.grantHolder(
            player,
            "merchant"
        );

        float chance = switch (PowerupRanks.rank(player, "explorer", "silver_tongue")) {
            case 4 -> 0.60f;
            case 3 -> 0.45f;
            case 2 -> 0.30f;
            case 1 -> 0.15f;
            default -> 0.0f;
        };
        if (chance == 0.0f || piglin.getRandom().nextFloat() >= chance) return;

        List<ItemStack> copies = items.stream().map(ItemStack::copy).toList();
        items.addAll(copies);
    }
}
