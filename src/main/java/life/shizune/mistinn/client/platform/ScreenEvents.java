package life.shizune.mistinn.client.platform;

import life.shizune.mistinn.platform.Event;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** A screen set up. */
public final class ScreenEvents {
	/** After a screen has set its widgets up. */
	public static final Event<AfterInit> AFTER_INIT = new Event<>();

	private ScreenEvents() {
	}

	/** A listener: after init. */
	@FunctionalInterface
	public interface AfterInit {
		void afterInit(Minecraft client, Screen screen, int scaledWidth, int scaledHeight);
	}
}
