package life.shizune.mistinn.client.platform;

import com.mojang.authlib.GameProfile;
import java.time.Instant;
import life.shizune.mistinn.platform.Event;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import org.jspecify.annotations.Nullable;

/** What the game tells the client in words. */
public final class ClientReceiveMessageEvents {
	/** A message from the game itself (not one a player typed) has come. */
	public static final Event<Game> GAME = new Event<>();
	/** A message a player sent has come. */
	public static final Event<Chat> CHAT = new Event<>();

	private ClientReceiveMessageEvents() {
	}

	/** A listener: a game message, and whether it goes over the hotbar instead of into chat. */
	@FunctionalInterface
	public interface Game {
		void onReceiveGameMessage(Component message, boolean overlay);
	}

	/** A listener: a player's message as it is shown, the signed message, who sent it, how it is shown, and when it came. */
	@FunctionalInterface
	public interface Chat {
		void onReceiveChatMessage(Component message, @Nullable PlayerChatMessage signedMessage, @Nullable GameProfile sender, ChatType.Bound params,
			Instant receptionTimestamp);
	}
}
