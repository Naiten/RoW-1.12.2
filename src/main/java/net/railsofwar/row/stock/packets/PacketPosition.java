package net.railsofwar.row.stock.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import static net.railsofwar.row.common.math.UtilMath.hyp;

public class PacketPosition implements IMessage{
	private int id;
	private double x;
	private double y;
	private double z;
	private double mx;
	private double my;
	private double mz;
	private boolean force;

	public PacketPosition(){
	}

	public PacketPosition(int id, double x, double y, double z, double mx, double my, double mz, boolean force){
		this.id = id;
		this.x = x;
		this.y = y;
		this.z = z;
		this.mx = mx;
		this.my = my;
		this.mz = mz;
		this.force = force;
	}

	public PacketPosition(Entity entity, boolean force){
		this.id = entity.getEntityId();
		this.x = entity.posX;
		this.y = entity.posY;
		this.z = entity.posZ;
		this.mx = entity.motionX;
		this.my = entity.motionY;
		this.mz = entity.motionZ;
		this.force = force;
	}

	@Override
	public void toBytes(ByteBuf buf){
		buf.writeInt(id);
		buf.writeDouble(x);
		buf.writeDouble(y);
		buf.writeDouble(z);
		buf.writeDouble(mx);
		buf.writeDouble(my);
		buf.writeDouble(mz);
		buf.writeBoolean(force);
	}

	@Override
	public void fromBytes(ByteBuf buf){
		this.id = buf.readInt();
		this.x = buf.readDouble();
		this.y = buf.readDouble();
		this.z = buf.readDouble();
		this.mx = buf.readDouble();
		this.my = buf.readDouble();
		this.mz = buf.readDouble();
		this.force = buf.readBoolean();
	}

	public static class Handler implements IMessageHandler<PacketPosition, IMessage>{
		@Override
		public IMessage onMessage(PacketPosition message, MessageContext ctx){
			if(ctx.side.isClient()){
				Entity entity = Minecraft.getMinecraft().world.getEntityByID(message.id); // todo change to FMLClientHandler ???
//				entity = FMLClientHandler.instance().getWorldClient().getEntityByID(message.id);
				if(entity != null){
					if(message.force){
						force(entity, message);
					}else{
						double M = hyp(message.mx, message.my, message.mz);
						if(M < 0.001d){
							force(entity, message);
						}else{
//							double dM = Math.sqrt(Math.pow(message.mx-entity.motionX, 2)+Math.pow(message.my-entity.motionY, 2)+Math.pow(message.mz-entity.motionZ, 2));
							double dP = hyp(message.x-entity.posX, message.y-entity.posY, message.z-entity.posZ);
							if(dP > 5f)
								force(entity, message);
							else if(dP > 1f)
								addMotion(entity, message, .30f, 0.25f);
							else
								addMotion(entity, message, .15f, 0.10f);
						}
					}
				}
			}
			return null;
		}

		private static void force(Entity entity, PacketPosition message){
			entity.posX = entity.prevPosX = message.x;
			entity.posY = entity.prevPosY = message.y;
			entity.posZ = entity.prevPosZ = message.z;
			entity.motionX = message.mx;
			entity.motionY = message.my;
			entity.motionZ = message.mz;
		}

		private static void addMotion(Entity entity, PacketPosition message, float k_motion, float k_position){
			entity.motionX += k_motion*(message.mx-entity.motionX)+k_position*(message.x-entity.posX);
			entity.motionY += k_motion*(message.my-entity.motionY)+k_position*(message.y-entity.posY);
			entity.motionZ += k_motion*(message.mz-entity.motionZ)+k_position*(message.z-entity.posZ);}
	}
}