package life.shizune.mistinn.client.platform;

import life.shizune.mistinn.platform.Event;
import net.minecraft.client.Minecraft;

/** The client shutting down. */
public final class ClientLifecycleEvents {
	/** As the client begins to shut down. */
	public static final Event<ClientStopping> CLIENT_STOPPING = new Event<>();

	private ClientLifecycleEvents() {
	}

	/** A listener: client stopping. */
	@FunctionalInterface
	public interface ClientStopping {
		void onClientStopping(Minecraft client);
	}
}
