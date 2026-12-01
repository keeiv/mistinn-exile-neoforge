package life.shizune.mistinn.client.platform;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/** What the level's drawing is being prepared from: the level, the camera, the time, and the state being filled. */
public interface LevelExtractionContext {
	/** The level. */
	ClientLevel level();

	/** The camera. */
	Camera camera();

	/** The time between ticks. */
	DeltaTracker deltaTracker();

	/** The state being filled for drawing. */
	LevelRenderState levelState();
}
