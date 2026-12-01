package life.shizune.mistinn.platform;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** Makes a set of doors, trapdoors, buttons and plates sounding and opening as oak's do. */
public final class BlockSetTypeBuilder {
	/** The set, under a name. */
	public BlockSetType register(final Identifier id) {
		return BlockSetType.register(new BlockSetType(id.toString()));
	}
}
