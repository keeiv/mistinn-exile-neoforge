package life.shizune.mistinn.neoforge.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.serialization.Lifecycle;
import life.shizune.mistinn.Mistinn;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The mod's own dimensions (the training ground, the expedition grounds) are part of the mod, not an experiment: the game
 * marks any dimension beyond its three as experimental, and NeoForge then asks once about backing every such world up
 * before it opens. Fabric API counts mods' dimensions as stable; so does this, for the mod's own only.
 */
@Mixin(WorldDimensions.class)
public abstract class StableDimensionsMixin {
	@ModifyReturnValue(method = "checkStability", at = @At("RETURN"))
	private static Lifecycle mistinn$ownDimensions(final Lifecycle lifecycle, final ResourceKey<LevelStem> key, final LevelStem dimension) {
		return key.identifier().getNamespace().equals(Mistinn.MOD_ID) ? Lifecycle.stable() : lifecycle;
	}
}
