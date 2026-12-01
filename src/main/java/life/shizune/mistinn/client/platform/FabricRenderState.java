package life.shizune.mistinn.client.platform;

import net.neoforged.neoforge.client.extensions.IRenderStateExtension;
import org.jspecify.annotations.Nullable;

/**
 * A render state that carries the mod's own data: every entity's and the level's, which NeoForge already lets carry
 * data. Added to those classes by interface injection at build time and by a mixin at run time.
 */
public interface FabricRenderState {
	private IRenderStateExtension extension() {
		return (IRenderStateExtension) this;
	}

	/** The data under a key, or null. */
	default <T> @Nullable T getData(final RenderStateDataKey<T> key) {
		return this.extension().getRenderData(key.key());
	}

	/** The data under a key, or a stand-in. */
	default <T> T getDataOrDefault(final RenderStateDataKey<T> key, final T otherwise) {
		T data = this.getData(key);
		return data == null ? otherwise : data;
	}

	/** Puts data under a key (null takes it away). */
	default <T> void setData(final RenderStateDataKey<T> key, final @Nullable T value) {
		this.extension().setRenderData(key.key(), value);
	}
}
