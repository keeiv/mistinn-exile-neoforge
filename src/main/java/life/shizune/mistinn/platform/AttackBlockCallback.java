package life.shizune.mistinn.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A player starting to break a block: anything but PASS stops it. */
@FunctionalInterface
public interface AttackBlockCallback {
	/** Its listeners. */
	Event<AttackBlockCallback> EVENT = new Event<>();

	InteractionResult interact(Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction);
}
