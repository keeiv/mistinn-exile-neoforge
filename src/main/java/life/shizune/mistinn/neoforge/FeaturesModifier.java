package life.shizune.mistinn.neoforge;

import com.mojang.serialization.MapCodec;
import life.shizune.mistinn.platform.BiomeModifications;
import life.shizune.mistinn.platform.BiomeSelectionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/**
 * Adds to each biome the features the mod added to it ({@link BiomeModifications}): NeoForge's biome modifier, named in
 * {@code data/mistinn/neoforge/biome_modifier/features.json}.
 */
public final class FeaturesModifier implements BiomeModifier {
	/** The only one there is. */
	public static final FeaturesModifier INSTANCE = new FeaturesModifier();
	/** How it is read from its data file: nothing of its own. */
	public static final MapCodec<FeaturesModifier> CODEC = MapCodec.unit(INSTANCE);

	private FeaturesModifier() {
	}

	@Override
	public void modify(final RegistryAccess registries, final Holder<Biome> biome, final Phase phase, final ModifiableBiomeInfo.BiomeInfo.Builder builder) {
		if (phase != Phase.ADD) {
			return;
		}
		ResourceKey<Biome> key = biome.unwrapKey().orElse(null);
		if (key == null) {
			return;
		}
		BiomeSelectionContext context = new BiomeSelectionContext() {
			@Override
			public ResourceKey<Biome> getBiomeKey() {
				return key;
			}

			@Override
			public Holder<Biome> getBiomeRegistryEntry() {
				return biome;
			}
		};
		Registry<PlacedFeature> features = registries.lookupOrThrow(Registries.PLACED_FEATURE);
		for (BiomeModifications.Addition addition : BiomeModifications.additions()) {
			if (addition.where().test(context)) {
				features.get(addition.feature()).ifPresent(feature -> builder.getGenerationSettings().addFeature(addition.step(), feature));
			}
		}
	}

	@Override
	public MapCodec<? extends BiomeModifier> codec() {
		return CODEC;
	}
}
