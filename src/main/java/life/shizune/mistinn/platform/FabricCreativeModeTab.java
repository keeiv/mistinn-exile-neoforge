package life.shizune.mistinn.platform;

import net.minecraft.world.item.CreativeModeTab;

/** Makes a tab of the creative inventory. */
public final class FabricCreativeModeTab {
	private FabricCreativeModeTab() {
	}

	/** A builder for a tab. */
	public static CreativeModeTab.Builder builder() {
		return CreativeModeTab.builder();
	}
}
