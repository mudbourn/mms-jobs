package info.mudbourn.mmsjobs.client;

import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Jobs+ sync packets can reach the client before its JobManager knows the job.
 * Jobs+ then decodes a Job with no JobInstance and drops the ID. We keep the
 * decoded values here and apply them once the job is known.
 */
public final class PendingJobSync {
    private static final int MAX_WAIT_TICKS = 1200;

    private record Decoded(Identifier id, int level, double experience, List<Powerup> powerups) {}
    private record Queued(Decoded data, int[] age) {}

    private static final Map<Job, Decoded> DECODED = Collections.synchronizedMap(new WeakHashMap<>());
    private static final List<Queued> QUEUE = new ArrayList<>();
    private static boolean tickRegistered;

    private PendingJobSync() {}

    /** Called from the Job decode constructor, on the network thread. */
    public static void rememberDecoded(Job job, Identifier id, int level, double experience, List<Powerup> powerups) {
        DECODED.put(job, new Decoded(id, level, experience, powerups));
    }

    /** Called from the sync handler, on the client thread. Returns true if queued. */
    public static boolean queue(Job job) {
        Decoded data = DECODED.remove(job);
        if (data == null) return false;
        QUEUE.removeIf(q -> q.data.id.equals(data.id));
        QUEUE.add(new Queued(data, new int[1]));
        if (!tickRegistered) {
            tickRegistered = true;
            ClientTickEvents.END_CLIENT_TICK.register(mc -> drain());
        }
        return true;
    }

    private static void drain() {
        if (QUEUE.isEmpty()) return;
        if (!(Minecraft.getInstance().player instanceof JobsPlayer player)) {
            QUEUE.clear();
            return;
        }
        Iterator<Queued> it = QUEUE.iterator();
        while (it.hasNext()) {
            Queued q = it.next();
            JobInstance instance = JobInstance.of(q.data.id);
            if (instance == null) {
                if (++q.age[0] > MAX_WAIT_TICKS) it.remove();
                continue;
            }
            it.remove();
            Job target = player.jobsplus$getJob(q.data.id);
            if (target == null) target = player.jobsplus$addNewJob(instance);
            if (target == null) continue;
            Job decoded = new Job(q.data.id, q.data.level, q.data.experience, q.data.powerups);
            target.setLevel(q.data.level);
            target.setExperience(q.data.experience, false, false);
            target.getPowerupManager().clearPowerups();
            target.getPowerupManager().addPowerups(decoded.getPowerupManager().getAllPowerups());
        }
    }
}
