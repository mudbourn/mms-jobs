package info.mudbourn.mmsjobs.mixin;

import com.daqem.jobsplus.networking.s2c.ClientboundSyncJobPacket;
import info.mudbourn.mmsjobs.client.PendingJobSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A sync for a job the client doesn't know yet is held and applied once it does. */
@Mixin(targets = "com.daqem.jobsplus.client.networking.ClientboundSyncJobPacketHandler")
public class SyncJobNullGuardMixin {

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 0)
    private static void mmsJobs$deferUnknownJob(ClientboundSyncJobPacket packet, @Coerce Object context, CallbackInfo ci) {
        if (packet.job() == null) {
            ci.cancel();
        } else if (packet.job().getJobInstance() == null) {
            PendingJobSync.queue(packet.job());
            ci.cancel();
        }
    }
}
