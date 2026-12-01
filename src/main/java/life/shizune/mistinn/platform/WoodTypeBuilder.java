package life.shizune.mistinn.platform;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

/** Makes a wood, for its signs, hanging signs and boats, sounding as oak's does. */
public final class WoodTypeBuilder {
	/** The wood, under a name, with its set of doors and buttons. */
	public WoodType register(final Identifier id, final BlockSetType set) {
		return WoodType.register(new WoodType(id.toString(), set));
	}
}
