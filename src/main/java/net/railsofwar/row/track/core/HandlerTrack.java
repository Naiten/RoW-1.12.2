package net.railsofwar.row.track.core;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.railsofwar.row.track.RoWTracks;

@Mod.EventBusSubscriber
public class HandlerTrack{
	@SubscribeEvent
	public static void on(PlayerEvent.PlayerRespawnEvent e){
		if(!e.player.world.isRemote) RoWTracks.getTrackManager(e.player.world).sendAllPieces(e.player.world);
	}

	@SubscribeEvent
	public static void on(PlayerEvent.PlayerChangedDimensionEvent e){
		if(!e.player.world.isRemote) RoWTracks.getTrackManager(e.player.world).sendAllPieces(e.player.world);
	}

	@SubscribeEvent
	public static void on(PlayerEvent.PlayerLoggedInEvent e){
		if(!e.player.world.isRemote) RoWTracks.getTrackManager(e.player.world).sendAllPieces(e.player.world);
	}
}
