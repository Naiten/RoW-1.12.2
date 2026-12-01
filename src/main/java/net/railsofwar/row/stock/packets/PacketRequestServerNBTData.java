package net.railsofwar.row.stock.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.railsofwar.row.stock.RoWStock;

public class PacketRequestServerNBTData implements IMessage{
	private int id;

	public PacketRequestServerNBTData(){
	}

	public PacketRequestServerNBTData(int id){
		this.id = id;
	}

	@Override
	public void toBytes(ByteBuf buf){
		buf.writeInt(id);
	}

	@Override
	public void fromBytes(ByteBuf buf){
		this.id = buf.readInt();
	}

	public static class Handler implements IMessageHandler<PacketRequestServerNBTData, IMessage>{
		@Override
		public IMessage onMessage(PacketRequestServerNBTData message, MessageContext ctx){
			Entity entity = ctx.getServerHandler().player.world.getEntityByID(message.id);
			if(entity != null){
				NBTTagCompound nbttagcompound = new NBTTagCompound();
				entity.writeToNBT(nbttagcompound);
				RoWStock.network.sendToAll(new PacketNBT(message.id, nbttagcompound));
			}
			return null;
		}
	}
}