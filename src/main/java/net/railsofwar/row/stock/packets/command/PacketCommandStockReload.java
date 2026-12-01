package net.railsofwar.row.stock.packets.command;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.stock.command.CommandStockManager;

public class PacketCommandStockReload implements IMessage{
	@Override
	public void fromBytes(ByteBuf buf){
	}

	@Override
	public void toBytes(ByteBuf buf){
	}

	public static class Handler implements IMessageHandler<PacketCommandStockReload, IMessage>{
		@SideOnly(Side.CLIENT)
		@Override
		public IMessage onMessage(PacketCommandStockReload message, MessageContext ctx){
			if(ctx.side.isClient())
				CommandStockManager.doReload(FMLClientHandler.instance().getClient().world, FMLClientHandler.instance().getClient().player);
			return null;
		}
	}
}
