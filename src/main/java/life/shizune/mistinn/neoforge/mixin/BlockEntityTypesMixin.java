package life.shizune.mistinn.neoforge.mixin;

import life.shizune.mistinn.platform.FabricBlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;

/** Every block entity type can be given more blocks at run time, as interface injection lets it at build time. */
@Mixin(BlockEntityType.class)
public abstract class BlockEntityTypesMixin implements FabricBlockEntityType {
}
