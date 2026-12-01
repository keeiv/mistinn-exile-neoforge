package life.shizune.mistinn.neoforge.mixin;

import life.shizune.mistinn.client.platform.ClientLoginNetworking;
import life.shizune.mistinn.neoforge.RawLoginData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A server's login question on one of the mod's channels is answered by the mod ({@link ClientLoginNetworking}); the
 * answer goes back when it is ready. Questions on other channels are left to the game, which says it does not know them.
 */
@Mixin(ClientHandshakePacketListenerImpl.class)
public abstract class ClientLoginQueriesMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	@Final
	private Connection connection;

	@Inject(method = "handleCustomQuery", at = @At("HEAD"), cancellable = true)
	private void mistinn$answer(final ClientboundCustomQueryPacket packet, final CallbackInfo ci) {
		if (!(packet.payload() instanceof RawLoginData.Query query)) {
			return;
		}
		ClientLoginNetworking.LoginQueryRequestHandler receiver = ClientLoginNetworking.receiver(query.id());
		if (receiver == null) {
			return;
		}
		ci.cancel();
		int id = packet.transactionId();
		ClientHandshakePacketListenerImpl self = (ClientHandshakePacketListenerImpl) (Object) this;
		receiver.receive(this.minecraft, self, RawLoginData.buffer(query.data()), listener -> {
		}).whenComplete((answer, problem) -> this.connection.send(new ServerboundCustomQueryAnswerPacket(id,
			answer == null || problem != null ? null : new RawLoginData.Answer(RawLoginData.rest(answer)))));
	}
}
