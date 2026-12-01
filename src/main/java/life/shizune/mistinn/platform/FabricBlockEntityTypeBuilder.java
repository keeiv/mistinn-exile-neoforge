package life.shizune.mistinn.platform;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Makes a block entity type: how one is made, and the blocks that carry one. */
public final class FabricBlockEntityTypeBuilder<T extends BlockEntity> {
	private final Factory<? extends T> factory;
	private final List<Block> blocks = new ArrayList<>();

	private FabricBlockEntityTypeBuilder(final Factory<? extends T> factory, final Block... blocks) {
		this.factory = factory;
		this.blocks.addAll(Arrays.asList(blocks));
	}

	/** A builder for block entities made by a factory, carried by these blocks. */
	public static <T extends BlockEntity> FabricBlockEntityTypeBuilder<T> create(final Factory<? extends T> factory, final Block... blocks) {
		return new FabricBlockEntityTypeBuilder<>(factory, blocks);
	}

	/** One more block that carries one. */
	public FabricBlockEntityTypeBuilder<T> addBlock(final Block block) {
		this.blocks.add(block);
		return this;
	}

	/** The type. */
	public BlockEntityType<T> build() {
		Factory<? extends T> make = this.factory;
		return new BlockEntityType<>(make::create, Set.copyOf(this.blocks));
	}

	/** Makes one block entity at a place for a block. */
	@FunctionalInterface
	public interface Factory<T extends BlockEntity> {
		T create(BlockPos pos, BlockState state);
	}
}
