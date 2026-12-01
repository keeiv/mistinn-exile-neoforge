package life.shizune.mistinn.platform;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** A mod that is there, and what it says of itself. */
public final class ModContainer {
	/** The mods' jars opened to read files from, kept open for the game's life. */
	private static final Map<Path, FileSystem> OPENED = new HashMap<>();

	private final net.neoforged.fml.ModContainer neo;

	ModContainer(final net.neoforged.fml.ModContainer neo) {
		this.neo = neo;
	}

	/** NeoForge's own container behind it. */
	public net.neoforged.fml.ModContainer neo() {
		return this.neo;
	}

	/** A file inside the mod, if it has one there: in its folder while developing, inside its jar otherwise. */
	public Optional<Path> findPath(final String file) {
		for (Path root : this.neo.getModInfo().getOwningFile().getFile().getContents().getContentRoots()) {
			Path base = Files.isDirectory(root) ? root : inside(root);
			if (base != null && Files.exists(base.resolve(file))) {
				return Optional.of(base.resolve(file));
			}
		}
		return Optional.empty();
	}

	private static @Nullable Path inside(final Path jar) {
		synchronized (OPENED) {
			FileSystem opened = OPENED.get(jar);
			if (opened == null) {
				try {
					opened = FileSystems.newFileSystem(jar);
				} catch (IOException e) {
					return null;
				}
				OPENED.put(jar, opened);
			}
			return opened.getPath("/");
		}
	}

	/** What it says of itself. */
	public Metadata getMetadata() {
		return new Metadata(this.neo);
	}

	/** What a mod says of itself: its id and its version. */
	public static final class Metadata {
		private final net.neoforged.fml.ModContainer neo;

		Metadata(final net.neoforged.fml.ModContainer neo) {
			this.neo = neo;
		}

		/** Its id. */
		public String getId() {
			return this.neo.getModId();
		}

		/** Its version. */
		public Version getVersion() {
			String version = this.neo.getModInfo().getVersion().toString();
			return () -> version;
		}
	}

	/** A version as people read it. */
	@FunctionalInterface
	public interface Version {
		/** The version as it is written. */
		String getFriendlyString();
	}
}
