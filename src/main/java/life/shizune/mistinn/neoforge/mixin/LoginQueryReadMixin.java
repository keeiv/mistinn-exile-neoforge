package life.shizune.mistinn.neoforge.mixin;

import life.shizune.mistinn.client.platform.ClientLoginNetworking;
import life.shizune.mistinn.neoforge.RawLoginData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.custom.CustomQueryPayload;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A server's login question on one of the mod's channels keeps its bytes on the client, which the game would drop. */
@Mixin(ClientboundCustomQueryPacket.class)
public abstract class LoginQueryReadMixin {
	@Inject(method = "readPayload", at = @At("HEAD"), cancellable = true)
	private static void mistinn$keep(final Identifier id, final FriendlyByteBuf buf, final CallbackInfoReturnable<CustomQueryPayload> cir) {
		if (ClientLoginNetworking.receiver(id) != null) {
			cir.setReturnValue(new RawLoginData.Query(id, RawLoginData.rest(buf)));
		}
	}
}
