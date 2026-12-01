package life.shizune.mistinn.platform;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * The messages the mod sends between client and server in play, each with how it is written. They are only noted here
 * as the mod's code declares them; NeoForge is told them all at once when it asks ({@code RegisterPayloadHandlersEvent}),
 * each with a handler that hands it to whatever receiver the mod set for it.
 */
public final class PayloadTypeRegistry<B extends FriendlyByteBuf> {
	private static final PayloadTypeRegistry<RegistryFriendlyByteBuf> CLIENTBOUND = new PayloadTypeRegistry<>();
	private static final PayloadTypeRegistry<RegistryFriendlyByteBuf> SERVERBOUND = new PayloadTypeRegistry<>();

	/** One message: its type and how it is written. */
	public record Entry<B extends FriendlyByteBuf, T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type, StreamCodec<? super B, T> codec) {
	}

	private final List<Entry<B, ?>> entries = new ArrayList<>();

	private PayloadTypeRegistry() {
	}

	/** The messages the server sends to clients. */
	public static PayloadTypeRegistry<RegistryFriendlyByteBuf> clientboundPlay() {
		return CLIENTBOUND;
	}

	/** The messages clients send to the server. */
	public static PayloadTypeRegistry<RegistryFriendlyByteBuf> serverboundPlay() {
		return SERVERBOUND;
	}

	/** Notes a message and how it is written. */
	public synchronized <T extends CustomPacketPayload> CustomPacketPayload.TypeAndCodec<? super B, T> register(final CustomPacketPayload.Type<T> type,
		final StreamCodec<? super B, T> codec) {
		this.entries.add(new Entry<>(type, codec));
		@SuppressWarnings("unchecked")
		StreamCodec<B, T> exact = (StreamCodec<B, T>) codec;
		return new CustomPacketPayload.TypeAndCodec<>(type, exact);
	}

	/** Every message noted. */
	public synchronized List<Entry<B, ?>> entries() {
		return List.copyOf(this.entries);
	}
}
