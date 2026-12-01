package life.shizune.mistinn.neoforge.mixin;

import life.shizune.mistinn.neoforge.RawLoginData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.custom.CustomQueryAnswerPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A client's answer to a login question keeps its bytes, which the game would drop, for the mod's question to read. */
@Mixin(ServerboundCustomQueryAnswerPacket.class)
public abstract class LoginAnswerReadMixin {
	@Inject(method = "readPayload", at = @At("HEAD"), cancellable = true)
	private static void mistinn$keep(final int transactionId, final FriendlyByteBuf buf, final CallbackInfoReturnable<CustomQueryAnswerPayload> cir) {
		cir.setReturnValue(new RawLoginData.Answer(RawLoginData.rest(buf)));
	}
}
