package life.shizune.mistinn.client.hunt;

import java.util.List;
import life.shizune.mistinn.client.forge.GoggleBenchScreen;
import life.shizune.mistinn.client.forge.CarbonFurnaceScreen;
import life.shizune.mistinn.forge.Liberation;
import life.shizune.mistinn.forge.MountedGoggles;
import life.shizune.mistinn.registry.HuntBlocks;
import life.shizune.mistinn.registry.HuntEntities;
import life.shizune.mistinn.registry.HuntItems;
import life.shizune.mistinn.client.platform.ItemTooltipCallback;
import life.shizune.mistinn.client.platform.EntityRendererRegistry;
import life.shizune.mistinn.client.platform.ModelLayerRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The great beasts' looks, the carbon furnace's and goggle bench's screens, and what the new gear tells of itself. */
public final class HuntClient {
	private HuntClient() {
	}

	public static void init() {
		ModelLayerRegistry.registerModelLayer(CinderbackModel.LAYER, CinderbackModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(GrindmawModel.LAYER, GrindmawModel::createBodyLayer);
		EntityRendererRegistry.register(HuntEntities.CINDERBACK, GreatBeastRenderer::cinderback);
		EntityRendererRegistry.register(HuntEntities.GRINDMAW, GreatBeastRenderer::grindmaw);
		// written out in full, as MistinnClient does, so the frostsilver build points it at its own registry
		life.shizune.mistinn.client.platform.MenuScreens.register(HuntBlocks.CARBON_FURNACE_MENU, CarbonFurnaceScreen::new);
		life.shizune.mistinn.client.platform.MenuScreens.register(HuntBlocks.GOGGLE_BENCH_MENU, GoggleBenchScreen::new);
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> decorate(stack, lines));
	}

	/** Liberated gear names its potentials; a helmet with goggles lashed on says so. */
	private static void decorate(final ItemStack stack, final List<Component> lines) {
		if (Liberation.frost(stack)) {
			lines.add(Component.translatable("tooltip.mistinn.liberated_silver.burst", Liberation.BURST_EVERY).withStyle(ChatFormatting.AQUA));
		} else if (Liberation.weapon(stack)) {
			lines.add(Component.translatable("tooltip.mistinn.liberated.burst", Liberation.BURST_EVERY).withStyle(ChatFormatting.GOLD));
		} else if (HuntItems.LIBERATED_ARMOR.contains(stack.getItem())) {
			lines.add(Component.translatable("tooltip.mistinn.liberated.temper", Liberation.TEMPER_PIECES).withStyle(ChatFormatting.GOLD));
			lines.add(Component.translatable("tooltip.mistinn.liberated.unbowed").withStyle(ChatFormatting.GOLD));
		} else if (HuntItems.LIBERATED_SILVER_ARMOR.contains(stack.getItem())) {
			lines.add(Component.translatable("tooltip.mistinn.liberated_silver.temper", Liberation.TEMPER_PIECES).withStyle(ChatFormatting.AQUA));
			lines.add(Component.translatable("tooltip.mistinn.liberated.unbowed").withStyle(ChatFormatting.AQUA));
		}
		if (!MountedGoggles.of(stack).isEmpty()) {
			lines.add(Component.translatable("tooltip.mistinn.mounted_goggles").withStyle(ChatFormatting.DARK_AQUA));
		}
	}
}
