package life.shizune.mistinn.platform;

import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/** Which biomes something is added to. */
public final class BiomeSelectors {
	private BiomeSelectors() {
	}

	/** Every biome. */
	public static Predicate<BiomeSelectionContext> all() {
		return context -> true;
	}

	/** The overworld's biomes. */
	public static Predicate<BiomeSelectionContext> foundInOverworld() {
		return context -> context.hasTag(BiomeTags.IS_OVERWORLD);
	}

	/** The biomes carrying a tag. */
	public static Predicate<BiomeSelectionContext> tag(final TagKey<Biome> tag) {
		return context -> context.hasTag(tag);
	}

	/** These biomes. */
	@SafeVarargs
	public static Predicate<BiomeSelectionContext> includeByKey(final ResourceKey<Biome>... keys) {
		Set<ResourceKey<Biome>> set = Set.of(keys);
		return context -> set.contains(context.getBiomeKey());
	}

	/** Every biome but these. */
	@SafeVarargs
	public static Predicate<BiomeSelectionContext> excludeByKey(final ResourceKey<Biome>... keys) {
		Set<ResourceKey<Biome>> set = Set.of(keys);
		return context -> !set.contains(context.getBiomeKey());
	}
}
