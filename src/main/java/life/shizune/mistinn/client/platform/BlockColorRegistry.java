package life.shizune.mistinn.client.platform;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;

/** How the mod's blocks are tinted. Only noted here; NeoForge is told when it asks ({@code BlockTintSources}). */
public final class BlockColorRegistry {
	/** The tints of some blocks. */
	public record Entry(List<BlockTintSource> sources, List<Block> blocks) {
	}

	private static final List<Entry> ENTRIES = new ArrayList<>();

	private BlockColorRegistry() {
	}

	/** Tints these blocks. */
	public static synchronized void register(final List<BlockTintSource> sources, final Block... blocks) {
		ENTRIES.add(new Entry(List.copyOf(sources), List.of(blocks)));
	}

	/** Every tint noted. */
	public static synchronized List<Entry> entries() {
		return List.copyOf(ENTRIES);
	}
}
