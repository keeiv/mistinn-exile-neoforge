package life.shizune.mistinn.client.platform;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/**
 * Which screen opens for each of the mod's menus. The game keeps this to itself and Fabric opens it to mods; NeoForge
 * asks for it instead ({@code RegisterMenuScreensEvent}), so it is noted here until then. The sync from the Fabric side
 * points the mod's calls to the game's own method here.
 */
public final class MenuScreens {
	/** One menu and the screen it opens. */
	public record Entry<M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>>(MenuType<? extends M> type,
		net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<M, U> screen) {
	}

	private static final List<Entry<?, ?>> ENTRIES = new ArrayList<>();

	private MenuScreens() {
	}

	/** The screen a menu opens. */
	public static synchronized <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(final MenuType<? extends M> type,
		final net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<M, U> screen) {
		ENTRIES.add(new Entry<>(type, screen));
	}

	/** Every menu noted. */
	public static synchronized List<Entry<?, ?>> entries() {
		return List.copyOf(ENTRIES);
	}
}
