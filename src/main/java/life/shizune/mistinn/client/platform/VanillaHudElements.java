package life.shizune.mistinn.client.platform;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** The game's own pieces of the screen, by the names NeoForge gives them. */
public final class VanillaHudElements {
	/** The overlays over the view: the vignette, the pumpkin, the spyglass, the portal. */
	public static final Identifier MISC_OVERLAYS = VanillaGuiLayers.CAMERA_OVERLAYS;
	/** The hearts. */
	public static final Identifier HEALTH_BAR = VanillaGuiLayers.PLAYER_HEALTH;
	/** The boss bars. */
	public static final Identifier BOSS_BAR = VanillaGuiLayers.BOSS_OVERLAY;
	/** The hunger bar. */
	public static final Identifier FOOD_BAR = VanillaGuiLayers.FOOD_LEVEL;
	/** The hotbar. */
	public static final Identifier HOTBAR = VanillaGuiLayers.HOTBAR;
	/** The crosshair. */
	public static final Identifier CROSSHAIR = VanillaGuiLayers.CROSSHAIR;
	/** The chat. */
	public static final Identifier CHAT = VanillaGuiLayers.CHAT;

	private VanillaHudElements() {
	}
}
