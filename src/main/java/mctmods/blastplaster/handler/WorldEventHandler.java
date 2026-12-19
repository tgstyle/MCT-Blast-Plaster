package mctmods.blastplaster.handler;

import java.util.HashMap;
import java.util.Map;

import mctmods.blastplaster.worldhealer.WorldHealerSaveDataSupplier;

import net.minecraft.server.level.ServerLevel;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

public class WorldEventHandler {

  private final Map<ServerLevel, WorldHealerSaveDataSupplier> worldHealers = new HashMap<>();

  public WorldEventHandler() {
    NeoForge.EVENT_BUS.register(this);
  }

  public Map<ServerLevel, WorldHealerSaveDataSupplier> getWorldHealers() {
    return worldHealers;
  }

  @SubscribeEvent
  public void onLoad(LevelEvent.Load event) {
    if (event.getLevel().isClientSide() || !(event.getLevel() instanceof ServerLevel level)) { return; }
    worldHealers.put(level, WorldHealerSaveDataSupplier.loadWorldHealer(level));
  }

  @SubscribeEvent
  public void onUnload(LevelEvent.Unload event) {
    if (event.getLevel().isClientSide()) { return; }
    ServerLevel level = (ServerLevel) event.getLevel();
    ExplosionEventHandler.flushLevel(level);
    worldHealers.remove(level);
  }
}
