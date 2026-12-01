package life.shizune.mistinn.neoforge.mixin;

import life.shizune.mistinn.platform.AttachmentTarget;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Every thing, level, chunk and block entity is an {@link AttachmentTarget} at run time, as interface injection makes
 * them at build time: the interface's own methods do the work, through NeoForge's holders these already are.
 */
@Mixin({Entity.class, Level.class, ChunkAccess.class, BlockEntity.class})
public abstract class AttachmentTargetsMixin implements AttachmentTarget {
}
