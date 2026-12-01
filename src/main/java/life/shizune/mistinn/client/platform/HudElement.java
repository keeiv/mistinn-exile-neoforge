package life.shizune.mistinn.client.platform;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** One piece of the screen drawn over the world: a NeoForge GUI layer by another name. */
@FunctionalInterface
public interface HudElement {
	/** Draws it. */
	void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);
}
