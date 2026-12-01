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
import net.railsofwar.row.stock.core.plugin.IRegulatorA;
import net.railsofwar.row.stock.core.plugin.IRegulatorD2;
import net.railsofwar.row.stock.core.plugin.IRegulatorD5;
import net.railsofwar.row.stock.core.plugin.IReverseD3;
import net.railsofwar.row.stock.fleet.loco.LocoKof;

import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.LOCKED_CONTROL;
import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.REGULATOR_POSITIONAL_CLICK;

public class PacketRegulator implements IMessage{
	private int id;
	private byte regulatorCode;

	public PacketRegulator(){
	}

	public PacketRegulator(int id, byte regulatorCode){
		this.id = id;
		this.regulatorCode = regulatorCode;
	}

	@Override
	public void toBytes(ByteBuf buf){
		buf.writeInt(id);
		buf.writeByte(regulatorCode);
	}

	@Override
	public void fromBytes(ByteBuf buf){
		this.id = buf.readInt();
		this.regulatorCode = buf.readByte();
	}

	public static class Handler implements IMessageHandler<PacketRegulator, IMessage>{
		@Override
		public IMessage onMessage(PacketRegulator message, MessageContext ctx){
			Entity entity;
			if(ctx.side.isServer()){
				entity = ctx.getServerHandler().player.world.getEntityByID(message.id);
			}else{
				entity = Minecraft.getMinecraft().world.getEntityByID(message.id);
			}
			if(entity != null){
				RollingStock stock = (RollingStock) entity;
				if(stock instanceof IRegulatorD5){
					IRegulatorD5 lcrP5 = (IRegulatorD5) stock;
					if(!(stock instanceof IReverseD3) || ((IReverseD3) stock).getReverse() != IReverseD3.EnumReserveP3.NEUTRAL){
						if(message.regulatorCode == 1){
							if(lcrP5.getRegulator().canGoUp()){
								lcrP5.setRegulator(lcrP5.getRegulator().goUp());
								doSound(stock, REGULATOR_POSITIONAL_CLICK, true);
							}
						}else if(message.regulatorCode == -1){
							if(lcrP5.getRegulator().canGoDown()){
								lcrP5.setRegulator(lcrP5.getRegulator().goDown());
								doSound(stock, REGULATOR_POSITIONAL_CLICK, true);
							}
						}
					}else{
						doSound(stock, LOCKED_CONTROL, false);
					}
				}
				if(stock instanceof IRegulatorD2){
					IRegulatorD2 regulator = (IRegulatorD2) stock;
					if(!(stock instanceof IReverseD3) || ((IReverseD3) stock).getReverse() != IReverseD3.EnumReserveP3.NEUTRAL){
						if(message.regulatorCode == 1){
							if(regulator.getRegulator().canGoUp()){
								regulator.setRegulator(regulator.getRegulator().goUp());
								doSound(stock, REGULATOR_POSITIONAL_CLICK, true);
							}
						}else if(message.regulatorCode == -1){
							if(regulator.getRegulator().canGoDown()){
								regulator.setRegulator(regulator.getRegulator().goDown());
								doSound(stock, REGULATOR_POSITIONAL_CLICK, true);
							}
						}
					}else{
						doSound(stock, LOCKED_CONTROL, false);
					}
				}
				if(stock instanceof IRegulatorA){
					IRegulatorA regulator = (IRegulatorA) stock;
					if(message.regulatorCode == 1){
						regulator.regulatorGoUp(1);
					}else if(message.regulatorCode == -1){
						regulator.regulatorGoDown(1);
					}else if(message.regulatorCode == 0){
						regulator.setIsRegulatorZeroed(true);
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
			if((loco instanceof IRegulatorD5 && ((IRegulatorD5) loco).doSound()) || (loco instanceof IRegulatorD2 && ((IRegulatorD2) loco).doSound()))
				loco.world.playSound(null, loco.posX, loco.posY, loco.posZ, sound, SoundCategory.NEUTRAL, 1F, 1.0F);
		}else{
			if(loco instanceof LocoKof)
				if(flag)
					if(!Minecraft.getMinecraft().isCallingFromMinecraftThread())
						Minecraft.getMinecraft().addScheduledTask(((LocoKof) loco)::restartMotor);
					else
						((LocoKof) loco).restartMotor();
		}
	}
}