package life.shizune.mistinn.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** A player about to break a block. */
public final class PlayerBlockBreakEvents {
	/** Whether the block may break; false keeps it. */
	public static final Event<Before> BEFORE = new Event<>();

	private PlayerBlockBreakEvents() {
	}

	/** A listener: before. */
	@FunctionalInterface
	public interface Before {
		boolean beforeBlockBreak(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity);
	}
}
