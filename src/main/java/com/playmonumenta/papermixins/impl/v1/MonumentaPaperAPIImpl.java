package com.playmonumenta.papermixins.impl.v1;

import com.playmonumenta.mixinapi.v1.DataFix;
import com.playmonumenta.mixinapi.v1.MonumentaPaperAPI;
import com.playmonumenta.mixinapi.v1.RedisSyncIO;
import com.playmonumenta.mixinapi.v1.item.CustomItemRegistry;
import com.playmonumenta.mixinapi.v1.item.CustomItems;
import com.playmonumenta.mixinapi.v1.resource.DataLoaderRegistry;
import com.playmonumenta.papermixins.MixinState;
import com.playmonumenta.papermixins.VersionInfo;
import com.playmonumenta.papermixins.duck.MapIndexAccess;
import com.playmonumenta.papermixins.impl.paperapi.v1.HookAPIImpl;
import com.playmonumenta.papermixins.impl.v1.item.CustomItemRegistryImpl;
import com.playmonumenta.papermixins.impl.v1.item.CustomItemsImpl;
import com.playmonumenta.papermixins.impl.v1.resource.DataLoaderRegistryImpl;
import com.playmonumenta.papermixins.paperapi.v1.HookAPI;
import net.fabricmc.loader.api.SemanticVersion;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.maps.MapIndex;
import org.bukkit.event.entity.EntityDamageEvent;

@SuppressWarnings("deprecation")
public class MonumentaPaperAPIImpl implements MonumentaPaperAPI {
	private static MonumentaPaperAPIImpl INSTANCE = null;
	private final EntityDamageEvent.DamageModifier iframes = EntityDamageEvent.DamageModifier.valueOf("IFRAMES");

	public static MonumentaPaperAPIImpl getInstance() {
		if (INSTANCE == null) {
			INSTANCE = new MonumentaPaperAPIImpl();
		}

		return INSTANCE;
	}

	@Override
	public int getLastMapId() {
		if (MinecraftServer.getServer().overworld().getDataStorage().computeIfAbsent(MapIndex.factory(), "idcounts") instanceof MapIndexAccess mapIndexAccess) {
			return mapIndexAccess.getLastAuxValueForMap();
		}
		return -1;
	}

	@Override
	public int getFreeMapId() {
		return MinecraftServer.getServer().overworld().getFreeMapId();
	}

	@Override
	public EntityDamageEvent.DamageModifier getIframes() {
		return iframes;
	}

	@Override
	public void stopNextPacketEvent() {
		MixinState.stopNextOutboundPacketEvent = true;
	}

	@Override
	public SemanticVersion getVersion() {
		return VersionInfo.VERSION;
	}

	@Override
	public DataLoaderRegistry getDataLoaderRegistryAPI() {
		return DataLoaderRegistryImpl.getInstance();
	}

	@Override
	public CustomItemRegistry getCustomItemRegistryAPI() {
		return CustomItemRegistryImpl.getInstance();
	}

	@Override
	public CustomItems getCustomItemsAPI() {
		return CustomItemsImpl.getInstance();
	}

	@Override
	public RedisSyncIO getRedisSyncIO() {
		return RedisSyncIOImpl.getInstance();
	}

	@Override
	public DataFix getDataFix() {
		return DataFixImpl.getInstance();
	}

	@Override
	public HookAPI getHookAPI() {
		return HookAPIImpl.getInstance();
	}
}
