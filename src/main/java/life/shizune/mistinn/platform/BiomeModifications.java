package life.shizune.mistinn.platform;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Features the mod adds to biomes. Only noted here; NeoForge's biome modifier for the mod
 * ({@code data/mistinn/neoforge/biome_modifier/mistinn.json}) adds them as worlds load.
 */
public final class BiomeModifications {
	/** One feature added: to which biomes, at which step. */
	public record Addition(Predicate<BiomeSelectionContext> where, GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {
	}

	private static final List<Addition> ADDITIONS = new ArrayList<>();

	private BiomeModifications() {
	}

	/** Adds a placed feature to the biomes a selector picks, at a step. */
	public static synchronized void addFeature(final Predicate<BiomeSelectionContext> where, final GenerationStep.Decoration step,
		final ResourceKey<PlacedFeature> feature) {
		ADDITIONS.add(new Addition(where, step, feature));
	}

	/** Every feature added. */
	public static synchronized List<Addition> additions() {
		return List.copyOf(ADDITIONS);
	}
}
