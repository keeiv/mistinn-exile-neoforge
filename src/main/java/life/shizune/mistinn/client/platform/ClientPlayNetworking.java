package life.shizune.mistinn.client.platform;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import life.shizune.mistinn.platform.PacketSender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

/** The client's end of the mod's messages: sending to the server, and what to do with a message from it. */
public final class ClientPlayNetworking {
	private static final Map<CustomPacketPayload.Type<?>, PlayPayloadHandler<?>> RECEIVERS = new ConcurrentHashMap<>();

	private ClientPlayNetworking() {
	}

	/** Sends a message to the server. */
	public static void send(final CustomPacketPayload payload) {
		ClientPacketDistributor.sendToServer(payload);
	}

	/** Whether the server knows this message. */
	public static boolean canSend(final CustomPacketPayload.Type<?> type) {
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		return connection != null && connection.hasChannel(type);
	}

	/** What to do with this message whenever the server sends it. */
	public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(final CustomPacketPayload.Type<T> type, final PlayPayloadHandler<T> handler) {
		return RECEIVERS.putIfAbsent(type, handler) == null;
	}

	/** The receiver set for a message, or null. */
	@SuppressWarnings("unchecked")
	public static <T extends CustomPacketPayload> @Nullable PlayPayloadHandler<T> receiver(final CustomPacketPayload.Type<T> type) {
		return (PlayPayloadHandler<T>) RECEIVERS.get(type);
	}

	/** What a message came with: the client, its player, and a way back to the server. */
	public interface Context {
		/** The client. */
		Minecraft client();

		/** The client's player. */
		LocalPlayer player();

		/** The way back to the server. */
		PacketSender responseSender();
	}

	/** What to do with one kind of message from the server; on the client's thread. */
	@FunctionalInterface
	public interface PlayPayloadHandler<T extends CustomPacketPayload> {
		void receive(T payload, Context context);
	}

	/** The context every message from the server comes with. */
	public static Context context() {
		return new Context() {
			@Override
			public Minecraft client() {
				return Minecraft.getInstance();
			}

			@Override
			public LocalPlayer player() {
				return Minecraft.getInstance().player;
			}

			@Override
			public PacketSender responseSender() {
				return new PacketSender() {
					@Override
					public void sendPacket(final CustomPacketPayload payload) {
						send(payload);
					}

					@Override
					public void disconnect(final Component reason) {
						ClientPacketListener connection = Minecraft.getInstance().getConnection();
						if (connection != null) {
							connection.getConnection().disconnect(reason);
						}
					}
				};
			}
		};
	}
}
