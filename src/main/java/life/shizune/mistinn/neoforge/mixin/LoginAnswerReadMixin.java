package life.shizune.mistinn.neoforge.mixin;

import life.shizune.mistinn.neoforge.RawLoginData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.custom.CustomQueryAnswerPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A client's answer to one of the mod's login questions keeps its bytes, which the game would drop, for the mod to read.
 * Answers to anyone else's questions are left to the game.
 */
@Mixin(ServerboundCustomQueryAnswerPacket.class)
public abstract class LoginAnswerReadMixin {
	@Inject(method = "readPayload", at = @At("HEAD"), cancellable = true)
	private static void mistinn$keep(final int transactionId, final FriendlyByteBuf buf, final CallbackInfoReturnable<CustomQueryAnswerPayload> cir) {
		if (RawLoginData.ours(transactionId)) {
			// the game writes an answer as present-or-not and then its bytes, but reads it back whole: the flag comes off
			// here, and a client that did not know the question answered with nothing
			cir.setReturnValue(buf.readBoolean() ? new RawLoginData.Answer(RawLoginData.rest(buf)) : null);
		}
	}
}
