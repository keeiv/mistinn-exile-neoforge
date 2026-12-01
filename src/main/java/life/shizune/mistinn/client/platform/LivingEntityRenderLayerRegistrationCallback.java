package life.shizune.mistinn.client.platform;

import life.shizune.mistinn.platform.Event;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** Every living thing's renderer as it is made, to add layers to (each player skin's too). */
@FunctionalInterface
public interface LivingEntityRenderLayerRegistrationCallback {
	/** Its listeners. */
	Event<LivingEntityRenderLayerRegistrationCallback> EVENT = new Event<>();

	void registerLayers(@Nullable EntityType<? extends LivingEntity> type, LivingEntityRenderer<?, ?, ?> renderer, RegistrationHelper helper,
		EntityRendererProvider.Context context);

	/** Adds a layer to the renderer. */
	interface RegistrationHelper {
		<T extends EntityRenderState> void register(RenderLayer<T, ? extends EntityModel<T>> layer);
	}
}
