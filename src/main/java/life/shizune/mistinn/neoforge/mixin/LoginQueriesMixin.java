package life.shizune.mistinn.neoforge.mixin;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import life.shizune.mistinn.neoforge.RawLoginData;
import life.shizune.mistinn.platform.ServerLoginConnectionEvents;
import life.shizune.mistinn.platform.ServerLoginNetworking;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The server's questions to a client logging in ({@link ServerLoginConnectionEvents#QUERY_START}): once the client is
 * verified and before it is let in, the questions are sent, and it is let in only when each is answered and every
 * piece of work its answers started is done. The game checks every tick whether to let it in; until then the check is
 * passed by. NeoForge has no such questions of its own at login, so they are put as the game's custom queries.
 *
 * <p>Answers come in on the network's thread while the check runs on the server's, so an answer is marked as being
 * looked at before it leaves the questions waiting, and is only done once the mod has looked at it: the check never
 * sees a gap in which nothing is waiting and the answer has not yet been judged. Once the mod turns a client away, it
 * is never let in, whatever the connection still looks like.
 */
@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class LoginQueriesMixin {
	@Shadow
	@Final
	private MinecraftServer server;

	@Shadow
	@Final
	private Connection connection;

	@Unique
	private final Map<Integer, Identifier> mistinn$asked = new ConcurrentHashMap<>();
	@Unique
	private final List<Future<?>> mistinn$waiting = new CopyOnWriteArrayList<>();
	@Unique
	private final AtomicInteger mistinn$next = new AtomicInteger(RawLoginData.FIRST_ID);
	@Unique
	private boolean mistinn$started;
	@Unique
	private volatile boolean mistinn$refused;

	@Inject(method = "verifyLoginAndFinishConnectionSetup", at = @At("HEAD"), cancellable = true)
	private void mistinn$ask(final GameProfile profile, final CallbackInfo ci) {
		ServerLoginPacketListenerImpl self = (ServerLoginPacketListenerImpl) (Object) this;
		if (!this.mistinn$started) {
			this.mistinn$started = true;
			ServerLoginConnectionEvents.QUERY_START.listeners().forEach(l -> l.onLoginStart(self, this.server, (channel, buf) -> {
				int id = this.mistinn$next.getAndIncrement();
				this.mistinn$asked.put(id, channel);
				this.connection.send(new ClientboundCustomQueryPacket(id, new RawLoginData.Query(channel, RawLoginData.rest(buf))));
			}, this.mistinn$waiting::add));
		}
		if (this.mistinn$refused || !this.connection.isConnected()) {
			ci.cancel();
			return;
		}
		if (!this.mistinn$asked.isEmpty() || this.mistinn$waiting.stream().anyMatch(future -> !future.isDone())) {
			ci.cancel();
		}
	}

	@Inject(method = "disconnect", at = @At("HEAD"))
	private void mistinn$refuse(final Component reason, final CallbackInfo ci) {
		this.mistinn$refused = true;
	}

	@Inject(method = "handleCustomQueryPacket", at = @At("HEAD"), cancellable = true)
	private void mistinn$answered(final ServerboundCustomQueryAnswerPacket packet, final CallbackInfo ci) {
		if (!this.mistinn$asked.containsKey(packet.transactionId())) {
			return;
		}
		ci.cancel();
		// the answer is being looked at: the check holds the client until it has been
		CompletableFuture<Void> judged = new CompletableFuture<>();
		this.mistinn$waiting.add(judged);
		Identifier channel = this.mistinn$asked.remove(packet.transactionId());
		try {
			this.mistinn$judge(channel, packet);
		} finally {
			judged.complete(null);
		}
	}

	@Unique
	private void mistinn$judge(final Identifier channel, final ServerboundCustomQueryAnswerPacket packet) {
		ServerLoginNetworking.LoginQueryResponseHandler receiver = ServerLoginNetworking.receiver(channel);
		if (receiver == null) {
			return;
		}
		boolean understood = packet.payload() != null;
		FriendlyByteBuf buf = RawLoginData.buffer(packet.payload() instanceof RawLoginData.Answer answer ? answer.data() : new byte[0]);
		ServerLoginPacketListenerImpl self = (ServerLoginPacketListenerImpl) (Object) this;
		receiver.receive(this.server, self, understood, buf, this.mistinn$waiting::add, RawLoginData.sender(self));
	}
}
