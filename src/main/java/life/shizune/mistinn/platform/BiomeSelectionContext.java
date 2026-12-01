package life.shizune.mistinn.platform;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/** A biome being looked at for what to add to it. */
public interface BiomeSelectionContext {
	/** Its key. */
	ResourceKey<Biome> getBiomeKey();

	/** The biome. */
	Holder<Biome> getBiomeRegistryEntry();

	/** Whether it carries a tag. */
	default boolean hasTag(final TagKey<Biome> tag) {
		return this.getBiomeRegistryEntry().is(tag);
	}
}
