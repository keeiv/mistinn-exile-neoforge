package life.shizune.mistinn.client.platform;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/** What the level is being drawn with: the state prepared for it, where to hand drawing, and the pose. */
public interface LevelRenderContext {
	/** The state prepared for drawing. */
	LevelRenderState levelState();

	/** Where drawing is handed. */
	SubmitNodeCollector submitNodeCollector();

	/** The pose. */
	PoseStack poseStack();
}
