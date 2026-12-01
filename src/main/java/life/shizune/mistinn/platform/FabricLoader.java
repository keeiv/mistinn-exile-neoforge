package life.shizune.mistinn.platform;

import java.nio.file.Path;
import java.util.Optional;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;

/** What the mod asks of the loader: where the game and its settings live, and which other mods are there. */
public final class FabricLoader {
	private static final FabricLoader INSTANCE = new FabricLoader();

	private FabricLoader() {
	}

	/** The loader. */
	public static FabricLoader getInstance() {
		return INSTANCE;
	}

	/** The folder the game's settings files live in. */
	public Path getConfigDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	/** The game's own folder. */
	public Path getGameDir() {
		return FMLPaths.GAMEDIR.get();
	}

	/** Whether a mod is there. */
	public boolean isModLoaded(final String id) {
		ModList mods = ModList.get();
		return mods != null ? mods.isLoaded(id) : LoadingModList.get().getModFileById(id) != null;
	}

	/** A mod that is there, or nothing. */
	public Optional<ModContainer> getModContainer(final String id) {
		ModList mods = ModList.get();
		return mods == null ? Optional.empty() : mods.getModContainerById(id).map(ModContainer::new);
	}
}
