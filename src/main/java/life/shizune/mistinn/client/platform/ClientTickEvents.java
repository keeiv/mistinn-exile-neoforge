package life.shizune.mistinn.client.platform;

import life.shizune.mistinn.platform.Event;
import net.minecraft.client.Minecraft;

/** The client's tick, before and after. */
public final class ClientTickEvents {
	/** Before the client's tick. */
	public static final Event<StartTick> START_CLIENT_TICK = new Event<>();
	/** After the client's tick. */
	public static final Event<EndTick> END_CLIENT_TICK = new Event<>();

	private ClientTickEvents() {
	}

	/** A listener: start tick. */
	@FunctionalInterface
	public interface StartTick {
		void onStartTick(Minecraft client);
	}

	/** A listener: end tick. */
	@FunctionalInterface
	public interface EndTick {
		void onEndTick(Minecraft client);
	}
}
