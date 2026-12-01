package life.shizune.mistinn.platform;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

/** The server's end of the mod's messages: sending to a player, and what to do with a message from one. */
public final class ServerPlayNetworking {
	private static final Map<CustomPacketPayload.Type<?>, PlayPayloadHandler<?>> RECEIVERS = new ConcurrentHashMap<>();

	private ServerPlayNetworking() {
	}

	/** Sends a message to a player. */
	public static void send(final ServerPlayer player, final CustomPacketPayload payload) {
		PacketDistributor.sendToPlayer(player, payload);
	}

	/** Whether a player's client knows this message. */
	public static boolean canSend(final ServerPlayer player, final CustomPacketPayload.Type<?> type) {
		return player.connection != null && player.connection.hasChannel(type);
	}

	/** What to do with this message whenever a player sends it. */
	public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(final CustomPacketPayload.Type<T> type, final PlayPayloadHandler<T> handler) {
		return RECEIVERS.putIfAbsent(type, handler) == null;
	}

	/** The receiver set for a message, or null. */
	@SuppressWarnings("unchecked")
	public static <T extends CustomPacketPayload> @Nullable PlayPayloadHandler<T> receiver(final CustomPacketPayload.Type<T> type) {
		return (PlayPayloadHandler<T>) RECEIVERS.get(type);
	}

	/** What a message came with: the server, the player who sent it, and a way back to them. */
	public interface Context {
		/** The server. */
		MinecraftServer server();

		/** The player who sent it. */
		ServerPlayer player();

		/** The way back to them. */
		PacketSender responseSender();
	}

	/** What to do with one kind of message from a player; on the server's thread. */
	@FunctionalInterface
	public interface PlayPayloadHandler<T extends CustomPacketPayload> {
		void receive(T payload, Context context);
	}

	/** A context for one message from one player. */
	public static Context context(final ServerPlayer player) {
		return new Context() {
			@Override
			public MinecraftServer server() {
				return player.level().getServer();
			}

			@Override
			public ServerPlayer player() {
				return player;
			}

			@Override
			public PacketSender responseSender() {
				return new PacketSender() {
					@Override
					public void sendPacket(final CustomPacketPayload payload) {
						send(player, payload);
					}

					@Override
					public void disconnect(final Component reason) {
						player.connection.disconnect(reason);
					}
				};
			}
		};
	}
}
