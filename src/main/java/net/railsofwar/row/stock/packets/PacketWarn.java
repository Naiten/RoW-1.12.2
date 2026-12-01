package net.railsofwar.row.stock.packets;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.railsofwar.row.RoW;

public class PacketWarn implements IMessage{
	@Override
	public void fromBytes(ByteBuf buf){
	}

	@Override
	public void toBytes(ByteBuf buf){
	}

	public static class Handler implements IMessageHandler<PacketWarn, IMessage>{
		@Override
		public IMessage onMessage(PacketWarn message, MessageContext ctx){
			RoW.proxy.doWarn();
			return null;
		}
	}
}
