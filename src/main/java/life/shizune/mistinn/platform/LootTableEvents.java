package life.shizune.mistinn.platform;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

/** What a loot table gives, as it gives it. */
public final class LootTableEvents {
	/** The drops of a table, to change in place. */
	public static final Event<ModifyDrops> MODIFY_DROPS = new Event<>();

	private LootTableEvents() {
	}

	/** A listener: modify drops. */
	@FunctionalInterface
	public interface ModifyDrops {
		void modifyLootTableDrops(Holder<LootTable> table, LootContext context, List<ItemStack> drops);
	}
}
