package life.shizune.mistinn.client.platform;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

/** The shapes of the mod's models. Only noted here; NeoForge is told when it asks ({@code RegisterLayerDefinitions}). */
public final class ModelLayerRegistry {
	private static final Map<ModelLayerLocation, TexturedLayerDefinitionProvider> LAYERS = new LinkedHashMap<>();

	private ModelLayerRegistry() {
	}

	/** A model's shape. */
	public static synchronized void registerModelLayer(final ModelLayerLocation layer, final TexturedLayerDefinitionProvider provider) {
		LAYERS.put(layer, provider);
	}

	/** Every shape noted. */
	public static synchronized Map<ModelLayerLocation, TexturedLayerDefinitionProvider> layers() {
		return Map.copyOf(LAYERS);
	}

	/** Makes a model's shape. */
	@FunctionalInterface
	public interface TexturedLayerDefinitionProvider {
		LayerDefinition createLayerDefinition();
	}
}
