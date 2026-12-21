package info.mudbourn.mmsjobs;

import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.jobsplus.player.job.Job;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public enum JobAdvancements {
    FIRST_JOB,
    LEVEL_5,
    LEVEL_15,
    LEVEL_30,
    RESPEC,
    VEIN("miner"),
    TIMBER("lumberjack"),
    HARVEST("farmer"),
    WRENCH("smith"),
    BACKSTAB("rogue"),
    BARTER("merchant"),
    SILVER_TONGUE("explorer"),
    TRAVEL("explorer"),
    EXTRACTION("alchemist");

    public static final Identifier ROOT = Identifier.fromNamespaceAndPath(
        "mms_gameplay",
        "jobs/root"
    );

    private static final Map<Identifier, String> JOBS = new HashMap<>();

    static {
        for (JobAdvancements advancement : values()) {
            if (advancement.job.isEmpty()) continue;

            JOBS.put(
                advancement.id,
                advancement.job
            );
        }
    }

    private final Identifier id = Identifier.fromNamespaceAndPath(
        "mms_gameplay",
        "jobs/" + name().toLowerCase(Locale.ROOT)
    );

    private final String job;

    JobAdvancements() {
        this("");
    }

    JobAdvancements(String job) {
        this.job = job;
    }

    public static Set<String> held(ServerPlayer player) {
        if (!(player instanceof JobsPlayer jobsPlayer)) return Set.of();

        Set<String> held = new HashSet<>();

        for (Job job : jobsPlayer.jobsplus$getJobs()) {
            held.add(job.getJobInstance().getIdentifier().getPath());
        }

        return held;
    }

    public static boolean shows(
        Set<String> held,
        Identifier advancement
    ) {
        String job = JOBS.get(advancement);

        return job == null || held.contains(job);
    }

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

    public void grantHolder(ServerPlayer player) {
        if (held(player).contains(this.job)) grant(player);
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
