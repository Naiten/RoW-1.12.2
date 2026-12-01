package net.railsofwar.row.track.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.railsofwar.row.RoW;
import net.railsofwar.row.track.RoWTracks;

public class PacketSendTrackData implements IMessage{
	private boolean addition;
	private int trackX;
	private int trackY;
	private int trackZ;
	private int partX;
	private int partY;
	private int partZ;

	public PacketSendTrackData(){
	}

	public PacketSendTrackData(BlockPos originPos, BlockPos partPos){
		this.addition = true;
		this.trackX = originPos.getX();
		this.trackY = originPos.getY();
		this.trackZ = originPos.getZ();
		this.partX = partPos.getX();
		this.partY = partPos.getY();
		this.partZ = partPos.getZ();
	}

	public PacketSendTrackData(int[] originPos, int[] partPos){
		this.addition = true;
		this.trackX = originPos[0];
		this.trackY = originPos[1];
		this.trackZ = originPos[2];
		this.partX = partPos[0];
		this.partY = partPos[1];
		this.partZ = partPos[2];
	}

	public PacketSendTrackData(BlockPos originPos){
		this.addition = false;
		this.trackX = originPos.getX();
		this.trackY = originPos.getY();
		this.trackZ = originPos.getZ();
	}

	public PacketSendTrackData(int[] originPos){
		this.addition = false;
		this.trackX = originPos[0];
		this.trackY = originPos[1];
		this.trackZ = originPos[2];
	}

	@Override
	public void toBytes(ByteBuf buf){
		buf.writeBoolean(addition);
		buf.writeInt(trackX);
		buf.writeInt(trackY);
		buf.writeInt(trackZ);
		if(addition){
			buf.writeInt(partX);
			buf.writeInt(partY);
			buf.writeInt(partZ);
		}
	}

	@Override
	public void fromBytes(ByteBuf buf){
		this.addition = buf.readBoolean();
		this.trackX = buf.readInt();
		this.trackY = buf.readInt();
		this.trackZ = buf.readInt();
		if(addition){
			this.partX = buf.readInt();
			this.partY = buf.readInt();
			this.partZ = buf.readInt();
		}
	}

	public static class Handler implements IMessageHandler<PacketSendTrackData, IMessage>{
		@Override
		public IMessage onMessage(PacketSendTrackData message, MessageContext ctx){
			if(ctx.side.isClient() && RoW.proxy.getWorldFromPacketCtx(ctx) != null)
				if(message.addition)
					RoWTracks.getTrackManager(RoW.proxy.getWorldFromPacketCtx(ctx)).addPart(RoW.proxy.getWorldFromPacketCtx(ctx), new BlockPos(message.trackX, message.trackY, message.trackZ), new BlockPos(message.partX, message.partY, message.partZ));
				else
					RoWTracks.getTrackManager(RoW.proxy.getWorldFromPacketCtx(ctx)).removePiece(RoW.proxy.getWorldFromPacketCtx(ctx), new BlockPos(message.trackX, message.trackY, message.trackZ));
			return null;
		}
	}
}