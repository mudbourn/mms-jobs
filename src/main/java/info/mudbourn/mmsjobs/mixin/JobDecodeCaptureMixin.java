package info.mudbourn.mmsjobs.mixin;

import com.daqem.jobsplus.player.job.Job;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import info.mudbourn.mmsjobs.client.PendingJobSync;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the job ID that Jobs+ drops when it decodes a job the client doesn't know yet. */
@Mixin(Job.class)
public class JobDecodeCaptureMixin {
    @Inject(method = "<init>(Lnet/minecraft/resources/Identifier;IDLjava/util/List;)V", at = @At("TAIL"), require = 0)
    private void mmsJobs$captureUnknown(Identifier id, int level, double experience, List<Powerup> powerups, CallbackInfo ci) {
        Job self = (Job) (Object) this;
        // The server also uses this constructor (saved data), and PendingJobSync is client-only.
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) return;
        if (self.getJobInstance() == null) PendingJobSync.rememberDecoded(self, id, level, experience, powerups);
    }
}
