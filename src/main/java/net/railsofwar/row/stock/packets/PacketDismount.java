package net.railsofwar.row.stock.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.railsofwar.row.stock.core.EntityDismount;
import net.railsofwar.row.stock.core.RollingStock;

public class PacketDismount implements IMessage{
	private int id;

	public PacketDismount(){
	}

	public PacketDismount(int id){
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

	public static class Handler implements IMessageHandler<PacketDismount, IMessage>{
		@Override
		public IMessage onMessage(PacketDismount message, MessageContext ctx){
			if(ctx.side.isServer()){
				Entity entity = ctx.getServerHandler().player.world.getEntityByID(message.id);
				if(entity instanceof EntityPlayer){
					EntityPlayer player = (EntityPlayer) entity;
					if(player.getRidingEntity() instanceof RollingStock){
						RollingStock stock = (RollingStock)player.getRidingEntity();
						EntityDismount seat = new EntityDismount(player.world);
						stock.getDismountPosition(player).onUpdate();
						seat.setPositionAndRotation(
								stock.getDismountPosition(player).getX(),
								stock.getDismountPosition(player).getY(),
								stock.getDismountPosition(player).getZ(),
								0f, 0f);
						player.startRiding(seat);
						player.dismountRidingEntity();
					}
				}
			}
			return null;
		}
	}
}