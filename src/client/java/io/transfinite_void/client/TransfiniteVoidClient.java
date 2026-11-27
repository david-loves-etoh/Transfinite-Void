package io.transfinite_void.client;

import io.transfinite_void.util.AttributeCaps;
import net.fabricmc.api.ClientModInitializer;

public class TransfiniteVoidClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// The client reads the synced attribute values as well, so the widened caps have to be applied here too.
		AttributeCaps.widen();
	}
}
