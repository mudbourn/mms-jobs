package info.mudbourn.mmsjobs;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.jobsplus.player.job.Job;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import java.util.Locale;

public enum JobAdvancements {
    FIRST_JOB,
    LEVEL_5,
    LEVEL_15,
    LEVEL_30,
    RESPEC,
    VEIN,
    TIMBER,
    HARVEST,
    WRENCH,
    BACKSTAB,
    BARTER,
    SILVER_TONGUE,
    TRAVEL,
    EXTRACTION;

    private final Identifier id = Identifier.fromNamespaceAndPath(
        "mms_gameplay",
        "jobs/" + name().toLowerCase(Locale.ROOT)
    );

    public void grant(ServerPlayer player) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(this.id);

        if (advancement == null) return;

        PlayerAdvancements advancements = player.getAdvancements();

        for (String criterion : advancements.getOrStartProgress(advancement).getRemainingCriteria()) {
            advancements.award(
                advancement,
                criterion
            );
        }
    }

    public void grantHolder(
        ServerPlayer player,
        String job
    ) {
        Identifier jobId = Identifier.fromNamespaceAndPath(
            "jobsplus",
            job
        );

        if (player instanceof JobsPlayer jobsPlayer && jobsPlayer.jobsplus$getJob(jobId) != null) grant(player);
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                checkLevels(player);
            }
        });
    }

    private static void checkLevels(ServerPlayer player) {
        if (!(player instanceof JobsPlayer jobsPlayer) || jobsPlayer.jobsplus$getJobs().isEmpty()) return;

        FIRST_JOB.grant(player);

        int highest = 0;

        for (Job job : jobsPlayer.jobsplus$getJobs()) {
            highest = Math.max(
                highest,
                job.getLevel()
            );
        }

        if (highest >= 5) LEVEL_5.grant(player);

        if (highest >= 15) LEVEL_15.grant(player);

        if (highest >= 30) LEVEL_30.grant(player);
    }
}
