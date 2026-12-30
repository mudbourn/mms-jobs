package info.mudbourn.mmsjobs;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

public final class MageMagic {
    private static final String JOB = "mage";
    private static final TagKey<DamageType> MAGIC = TagKey.create(
        Registries.DAMAGE_TYPE,
        Identifier.fromNamespaceAndPath(
            "spell_power",
            "all"
        )
    );

    private MageMagic() {}

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((target, source, dealt, taken, blocked) -> {
            if (taken > 0) hit(
                target,
                source
            );
        });

        ServerLivingEntityEvents.AFTER_DEATH.register(MageMagic::killed);
    }

    private static void hit(LivingEntity target, DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer player) || !byMagic(target, source)) return;

        JobXpGrants.grantScaled(
            player,
            JOB,
            JobXpGrants.HARD,
            JobXpSource.SPELL_HIT,
            KillDensity.peek(
                player.getUUID(),
                target.position(),
                player.level().getGameTime()
            )
        );
    }

    private static void killed(LivingEntity target, DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer player) || !byMagic(target, source)) return;

        JobXpGrants.grantScaled(
            player,
            JOB,
            JobXpGrants.HARD,
            JobXpSource.SPELL_KILL,
            KillDensity.record(
                player.getUUID(),
                target.position(),
                player.level().getGameTime()
            )
        );
    }

    private static boolean byMagic(LivingEntity target, DamageSource source) {
        return target instanceof Enemy && source.is(MAGIC);
    }

    public static void healed(LivingEntity caster, LivingEntity target, float gained) {
        if (gained <= 0 || !(caster instanceof ServerPlayer player) || !ally(player, target)) return;

        JobXpGrants.grant(
            player,
            JOB,
            JobXpGrants.EASY,
            JobXpSource.HEAL_ALLY
        );
    }

    private static boolean ally(ServerPlayer player, LivingEntity target) {
        if (target == player) return false;

        return target instanceof Player || target instanceof OwnableEntity pet && pet.getOwner() == player;
    }
}
