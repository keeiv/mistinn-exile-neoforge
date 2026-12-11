package life.shizune.mistinn.client.platform;

import life.shizune.mistinn.platform.Event;
import net.minecraft.network.chat.Component;

/** What the game tells the client in words. */
public final class ClientReceiveMessageEvents {
	/** A message from the game itself (not one a player typed) has come. */
	public static final Event<Game> GAME = new Event<>();

	private ClientReceiveMessageEvents() {
	}

	/** A listener: a game message, and whether it goes over the hotbar instead of into chat. */
	@FunctionalInterface
	public interface Game {
		void onReceiveGameMessage(Component message, boolean overlay);
	}
}
