package io.transfinite_void.client;

import io.transfinite_void.client.model.CrystalHorseModel;
import io.transfinite_void.client.model.CrystalKnightModel;
import io.transfinite_void.client.model.HugeRobotModel;
import io.transfinite_void.client.renderer.CrystalHorseRenderer;
import io.transfinite_void.client.renderer.CrystalKnightRenderer;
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

		// bosses: model layers + renderers (boss bar colours are handled by BossHealthOverlayMixin)
		EntityModelLayerRegistry.registerModelLayer(HugeRobotModel.LAYER, HugeRobotModel::createLayer);
		EntityModelLayerRegistry.registerModelLayer(CrystalKnightModel.LAYER, CrystalKnightModel::createLayer);
		EntityModelLayerRegistry.registerModelLayer(CrystalHorseModel.LAYER, CrystalHorseModel::createLayer);
		EntityRendererRegistry.register(ModEntities.HUGE_ROBOT, HugeRobotRenderer::new);
		EntityRendererRegistry.register(ModEntities.CRYSTAL_KNIGHT, CrystalKnightRenderer::new);
		EntityRendererRegistry.register(ModEntities.CRYSTAL_HORSE, CrystalHorseRenderer::new);
	}
}
