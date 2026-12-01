package life.shizune.mistinn.platform;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.jspecify.annotations.Nullable;

/**
 * The server's end of questions put to a client while it logs in: what to do with each answer. The client is let in
 * once every question is answered (see {@code life.shizune.mistinn.neoforge.mixin.LoginQueriesMixin}).
 */
public final class ServerLoginNetworking {
	private static final Map<Identifier, LoginQueryResponseHandler> RECEIVERS = new ConcurrentHashMap<>();

	private ServerLoginNetworking() {
	}

	/** What to do with the answers on a channel. */
	public static boolean registerGlobalReceiver(final Identifier channel, final LoginQueryResponseHandler handler) {
		return RECEIVERS.putIfAbsent(channel, handler) == null;
	}

	/** The receiver for a channel, or null. */
	public static @Nullable LoginQueryResponseHandler receiver(final Identifier channel) {
		return RECEIVERS.get(channel);
	}

	/** What to do with one answer: whether the client understood the question, and what it said. */
	@FunctionalInterface
	public interface LoginQueryResponseHandler {
		void receive(MinecraftServer server, ServerLoginPacketListenerImpl handler, boolean understood, FriendlyByteBuf buf, LoginSynchronizer synchronizer,
			PacketSender responseSender);
	}

	/** Holds the client at the door until some work is done. */
	@FunctionalInterface
	public interface LoginSynchronizer {
		/** Waits for this work before letting the client in. */
		void waitFor(Future<?> future);
	}
}
