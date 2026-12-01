package net.railsofwar.row.stock.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.railsofwar.row.stock.RoWStock;
import net.railsofwar.row.stock.core.plugin.IBrakeScrew;

public class PacketBrakeScrew implements IMessage{
	private int id;
	private boolean apply;
	private boolean release;

	public PacketBrakeScrew(){
	}

	public PacketBrakeScrew(int id, boolean apply, boolean release){
		this.id = id;
		this.apply = apply;
		this.release = release;
	}

	@Override
	public void toBytes(ByteBuf buf){
		buf.writeInt(id);
		buf.writeBoolean(apply);
		buf.writeBoolean(release);
	}

	@Override
	public void fromBytes(ByteBuf buf){
		this.id = buf.readInt();
		this.apply = buf.readBoolean();
		this.release = buf.readBoolean();
	}

	public static class Handler implements IMessageHandler<PacketBrakeScrew, IMessage>{
		@Override
		public IMessage onMessage(PacketBrakeScrew message, MessageContext ctx){
			Entity entity = null;
			if(ctx.side.isClient()){
				entity = Minecraft.getMinecraft().world.getEntityByID(message.id);
			}else if(ctx.side.isServer()){
				entity = ctx.getServerHandler().player.world.getEntityByID(message.id);
			}
			if(entity instanceof IBrakeScrew){
				IBrakeScrew brake = (IBrakeScrew) entity;
				brake.onBrakeScrewInput(message.apply, message.release);
			}
			if(ctx.side.isServer()){
				RoWStock.network.sendToAll(message);
			}
			return null;
		}
	}
}