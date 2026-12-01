package net.railsofwar.row.track.packets;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.railsofwar.row.RoW;
import net.railsofwar.row.track.RoWTracks;

public class PacketRequestTrackData implements IMessage{

	public PacketRequestTrackData(){
	}

	@Override
	public void toBytes(ByteBuf buf){
	}

	@Override
	public void fromBytes(ByteBuf buf){
	}

	public static class Handler implements IMessageHandler<PacketRequestTrackData, IMessage>{
		@Override
		public IMessage onMessage(PacketRequestTrackData message, MessageContext ctx){
			if(ctx.side.isServer())
				if(RoWTracks.getTrackManager(RoW.proxy.getWorldFromPacketCtx(ctx)) != null)
					RoWTracks.getTrackManager(RoW.proxy.getWorldFromPacketCtx(ctx)).sendAllPieces(RoW.proxy.getWorldFromPacketCtx(ctx));
			return null;
		}
	}
}