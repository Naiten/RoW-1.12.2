package net.railsofwar.row.stock.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.railsofwar.row.stock.RoWStock;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.plugin.IRegulatorD2;
import net.railsofwar.row.stock.core.plugin.IRegulatorD5;
import net.railsofwar.row.stock.core.plugin.IReverseA;
import net.railsofwar.row.stock.core.plugin.IReverseD3;

import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.LOCKED_CONTROL;
import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.REVERSER_POSITIONAL_CLICK;
import static net.railsofwar.row.stock.core.plugin.IRegulatorD2.EnumRegulatorP2;
import static net.railsofwar.row.stock.core.plugin.IRegulatorD5.EnumRegulatorP5;

public class PacketReverse implements IMessage{
	private int id;
	private byte reverseCode;

	public PacketReverse(){
	}

	public PacketReverse(int id, byte reverseCode){
		this.id = id;
		this.reverseCode = reverseCode;
	}

	@Override
	public void toBytes(ByteBuf buf){
		buf.writeInt(id);
		buf.writeByte(reverseCode);
	}

	@Override
	public void fromBytes(ByteBuf buf){
		this.id = buf.readInt();
		this.reverseCode = buf.readByte();
	}

	public static class Handler implements IMessageHandler<PacketReverse, IMessage>{
		@Override
		public IMessage onMessage(PacketReverse message, MessageContext ctx){
			Entity entity;
			if(ctx.side.isServer()){
				entity = ctx.getServerHandler().player.world.getEntityByID(message.id);
			}else{
				entity = Minecraft.getMinecraft().world.getEntityByID(message.id);
			}
			if(entity != null){
				RollingStock stock = ((RollingStock) entity);
				if(stock instanceof IReverseD3){
					IReverseD3 reverse = (IReverseD3) stock;
					if((!(stock instanceof IRegulatorD5) || ((IRegulatorD5) stock).getRegulator() == EnumRegulatorP5.STOP)
							&& (!(stock instanceof IRegulatorD2) || ((IRegulatorD2) stock).getRegulator() == EnumRegulatorP2.STOP)){
						if(message.reverseCode == 1){
							if(reverse.getReverse().canGoUp())
								doSound(stock, REVERSER_POSITIONAL_CLICK, false);
							else
								doSound(stock, LOCKED_CONTROL, false);
							reverse.setReverse(reverse.getReverse().goUp());
						}else if(message.reverseCode == -1){
							if(reverse.getReverse().canGoDown())
								doSound(stock, REVERSER_POSITIONAL_CLICK, false);
							else
								doSound(stock, LOCKED_CONTROL, false);
							reverse.setReverse(reverse.getReverse().goDown());
						}
					}
				}
				if(stock instanceof IReverseA){
//					stock.reversePrev = stock.reverse;
					IReverseA reverse = (IReverseA) stock;
					if(message.reverseCode == 0){
						reverse.setIsReverseZeroed(true);
					}else if(message.reverseCode == 1){
						reverse.reverseGoUp(1);
						reverse.setIsReverseZeroed(false);
					}else if(message.reverseCode == -1){
						reverse.reverseGoDown(1);
						reverse.setIsReverseZeroed(false);
					}
				}
			}

			if(ctx.side.isServer()){
				RoWStock.network.sendToAll(message);
			}
			return null;
		}
	}

	public static void doSound(RollingStock loco, SoundEvent sound, boolean flag){
		if(!loco.world.isRemote){
			if(((IReverseD3) loco).doSound())
				loco.world.playSound(null, loco.posX, loco.posY, loco.posZ, sound, SoundCategory.NEUTRAL, 1F, 1.0F);
		}
//		else{
//			if(flag)
//				if(!Minecraft.getMinecraft().isCallingFromMinecraftThread())
//					Minecraft.getMinecraft().addScheduledTask(((LocoKof) loco)::restartMotor);
//				else
//					((LocoKof) loco).restartMotor();
//		}
	}
}