package life.shizune.mistinn.platform;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The packs the mod carries inside it ({@code resourcepacks/<name>}), offered to worlds as data packs and to the game as
 * resource packs. Only noted here; NeoForge is told them when it looks for packs ({@code AddPackFindersEvent}).
 */
public final class ResourceLoader {
	/** One pack: its name, its title and how it starts. */
	public record BuiltinPack(Identifier id, Component title, PackActivationType activation) {
	}

	private static final List<BuiltinPack> PACKS = new ArrayList<>();

	private ResourceLoader() {
	}

	/** Offers a pack the mod carries; true if the mod has it. */
	public static synchronized boolean registerBuiltinPack(final Identifier id, final ModContainer container, final Component title,
		final PackActivationType activation) {
		PACKS.add(new BuiltinPack(id, title, activation));
		return true;
	}

	/** Every pack offered. */
	public static synchronized List<BuiltinPack> packs() {
		return List.copyOf(PACKS);
	}
}
