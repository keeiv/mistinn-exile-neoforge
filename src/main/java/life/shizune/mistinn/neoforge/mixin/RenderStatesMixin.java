package life.shizune.mistinn.neoforge.mixin;

import life.shizune.mistinn.client.platform.FabricRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;

/** Every entity's and the level's render state carries the mod's data at run time, as interface injection lets it at build time. */
@Mixin({EntityRenderState.class, LevelRenderState.class})
public abstract class RenderStatesMixin implements FabricRenderState {
}
