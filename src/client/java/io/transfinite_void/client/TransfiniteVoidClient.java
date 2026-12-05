package io.transfinite_void.client;

import io.transfinite_void.client.model.HugeRobotModel;
import io.transfinite_void.client.renderer.HugeRobotRenderer;
import io.transfinite_void.registry.ModEntities;
import io.transfinite_void.util.AttributeCaps;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class TransfiniteVoidClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// The client reads the synced attribute values as well, so the widened caps have to be applied here too.
		AttributeCaps.widen();

		// 机械巨人: model layer + renderer (the boss bar colour is handled by BossHealthOverlayMixin)
		EntityModelLayerRegistry.registerModelLayer(HugeRobotModel.LAYER, HugeRobotModel::createLayer);
		EntityRendererRegistry.register(ModEntities.HUGE_ROBOT, HugeRobotRenderer::new);
	}
}
