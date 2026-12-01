package life.shizune.mistinn.platform;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * A block entity type that more blocks may carry, such as the game's own signs taking the mod's mist pine signs. The
 * blocks are noted as the mod adds them and handed to NeoForge once every block is registered
 * ({@code BlockEntityTypeAddBlocksEvent}). Added to every block entity type by interface injection and a mixin.
 */
public interface FabricBlockEntityType {
	/** The blocks waiting to be added, by type. */
	Map<BlockEntityType<?>, List<Block>> PENDING = new LinkedHashMap<>();

	/** Lets one more block carry this type. */
	default void addValidBlock(final Block block) {
		synchronized (PENDING) {
			PENDING.computeIfAbsent((BlockEntityType<?>) this, type -> new ArrayList<>()).add(block);
		}
	}
}
