package life.shizune.mistinn.neoforge;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import life.shizune.mistinn.platform.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Hands every loot table's drops to the mod's listeners ({@link LootTableEvents#MODIFY_DROPS}) as the table gives them:
 * NeoForge's global loot modifier, named in {@code data/neoforge/loot_modifiers/global_loot_modifiers.json}.
 */
public final class DropsModifier extends LootModifier {
	/** How it is read from its data file: nothing of its own. */
	public static final MapCodec<DropsModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, DropsModifier::new));

	public DropsModifier(final Optional<Holder<LootItemCondition>> condition, final int priority) {
		super(condition, priority);
	}

	@Override
	protected ObjectArrayList<ItemStack> doApply(final ObjectArrayList<ItemStack> generatedLoot, final LootContext context) {
		if (LootTableEvents.MODIFY_DROPS.isEmpty()) {
			return generatedLoot;
		}
		ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, context.getQueriedLootTableId());
		Optional<? extends Holder<LootTable>> table = context.getLevel().getServer().reloadableRegistries().lookup().lookup(Registries.LOOT_TABLE)
			.flatMap(tables -> tables.get(key));
		if (table.isEmpty()) {
			return generatedLoot;
		}
		LootTableEvents.MODIFY_DROPS.listeners().forEach(l -> l.modifyLootTableDrops(table.get(), context, generatedLoot));
		return generatedLoot;
	}

	@Override
	public MapCodec<? extends IGlobalLootModifier> codec() {
		return CODEC;
	}
}
