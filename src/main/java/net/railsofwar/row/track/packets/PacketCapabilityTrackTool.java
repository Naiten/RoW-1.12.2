package net.railsofwar.row.track.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.capability.CapabilityToolTrack;
import net.railsofwar.row.track.capability.ToolTrackProvider;

public class PacketCapabilityTrackTool implements IMessage{
	int id;
	boolean reset;
	boolean invert;
	int scalarB;

	public PacketCapabilityTrackTool(){
	}

	public PacketCapabilityTrackTool(int id){
		this.id = id;
		this.reset = true;
	}

	public PacketCapabilityTrackTool(int id, boolean invert, int scalarB){
		this.id = id;
		this.reset = false;
		this.invert = invert;
		this.scalarB = scalarB;
	}

	@Override
	public void toBytes(ByteBuf buf){
		buf.writeInt(id);
		buf.writeBoolean(reset);
		buf.writeBoolean(invert);
		buf.writeInt(scalarB);
	}

	@Override
	public void fromBytes(ByteBuf buf){
		id = buf.readInt();
		reset = buf.readBoolean();
		invert = buf.readBoolean();
		scalarB = buf.readInt();
	}

	public static class Handler implements IMessageHandler<PacketCapabilityTrackTool, IMessage>{
		@Override
		public IMessage onMessage(PacketCapabilityTrackTool message, MessageContext ctx){
			EntityPlayer player;
			if(ctx.side.isServer()){
				player = getPlayerServer(message.id, ctx);
			}else player = getPlayerClient(message.id);
			handle(player, message, ctx);
			return null;
		}

		@SideOnly(Side.CLIENT)
		public static EntityPlayer getPlayerClient(int id){
			Entity e = FMLClientHandler.instance().getWorldClient().getEntityByID(id);
			if(e instanceof EntityPlayer) return (EntityPlayer) e;
			return null;
		}

		public static EntityPlayer getPlayerServer(int id, MessageContext ctx){
			Entity e = ctx.getServerHandler().player.world.getEntityByID(id);
			if(e instanceof EntityPlayer) return (EntityPlayer) e;
			return null;
		}

		public static void handle(EntityPlayer player, PacketCapabilityTrackTool message, MessageContext ctx){
			if(player != null && player.hasCapability(ToolTrackProvider.CAP_TOOL_TRACK, null)){
				CapabilityToolTrack.IToolTrackCapability cap = player.getCapability(ToolTrackProvider.CAP_TOOL_TRACK, null);
				if(message.reset){
					cap.setDone(false);
					cap.setInvert(false);
					cap.setScalarB(0);
				}else{
					cap.setInvert(message.invert);
					cap.setScalarB(message.scalarB);
				}
			}
			if(ctx.side.isServer()) RoWTracks.network.sendToAll(message);
		}
	}
}