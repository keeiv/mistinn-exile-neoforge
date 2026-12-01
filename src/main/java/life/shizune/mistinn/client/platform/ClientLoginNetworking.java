package life.shizune.mistinn.client.platform;

import io.netty.channel.ChannelFutureListener;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/** The client's end of questions a server puts to it while it logs in: how to answer each channel. */
public final class ClientLoginNetworking {
	private static final Map<Identifier, LoginQueryRequestHandler> RECEIVERS = new ConcurrentHashMap<>();

	private ClientLoginNetworking() {
	}

	/** How to answer the questions on a channel. */
	public static boolean registerGlobalReceiver(final Identifier channel, final LoginQueryRequestHandler handler) {
		return RECEIVERS.putIfAbsent(channel, handler) == null;
	}

	/** The answerer for a channel, or null (the question is then not understood). */
	public static @Nullable LoginQueryRequestHandler receiver(final Identifier channel) {
		return RECEIVERS.get(channel);
	}

	/** Answers one question; the answer may come later. */
	@FunctionalInterface
	public interface LoginQueryRequestHandler {
		CompletableFuture<@Nullable FriendlyByteBuf> receive(Minecraft client, ClientHandshakePacketListenerImpl handler, FriendlyByteBuf buf,
			Consumer<ChannelFutureListener> listenerAdder);
	}
}
