package net.railsofwar.row.stock.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.railsofwar.row.stock.RoWStock;
import net.railsofwar.row.stock.core.plugin.IWhistle;

public class PacketWhistle implements IMessage{
	private int id;
	private boolean b1;
	private boolean b2;

	public PacketWhistle(){
	}

	public PacketWhistle(int id, boolean b1, boolean b2){
		this.id = id;
		this.b1 = b1;
		this.b2 = b2;
	}

	@Override
	public void toBytes(ByteBuf buf){
		buf.writeInt(id);
		buf.writeBoolean(b1);
		buf.writeBoolean(b2);
	}

	@Override
	public void fromBytes(ByteBuf buf){
		this.id = buf.readInt();
		this.b1 = buf.readBoolean();
		this.b2 = buf.readBoolean();
	}

	public static class Handler implements IMessageHandler<PacketWhistle, IMessage>{
		@Override
		public IMessage onMessage(PacketWhistle message, MessageContext ctx){
			Entity entity = null;
			if(ctx.side.isClient()){
				entity = Minecraft.getMinecraft().world.getEntityByID(message.id);
			}else if(ctx.side.isServer()){
				entity = ctx.getServerHandler().player.world.getEntityByID(message.id);
			}
			if(entity instanceof IWhistle){
				IWhistle whistle = ((IWhistle) entity);
				if(message.b1 && !message.b2){
					whistle.setWhistlePercentile(Math.min(whistle.getWhistlePercentile()+whistle.getIncrement(), 1f));
//					whistle.setIsWhistlePressed(message.b1);
				}else if(message.b2){
					whistle.setWhistlePercentile(1f);
				}else if(!message.b1 && !message.b2){
//					whistle.setIsWhistlePressed(false);
				}
				whistle.onRecalculateWhistle();
			}
			if(ctx.side.isServer()){
				RoWStock.network.sendToAll(message);
			}
			return null;
		}
	}
}