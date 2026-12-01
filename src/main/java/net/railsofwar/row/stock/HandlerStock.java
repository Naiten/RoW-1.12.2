package net.railsofwar.row.stock;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.server.FMLServerHandler;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.plugin.IDriveableTruck;
import net.railsofwar.row.stock.fleet.car.CarBrigadetender;
import net.railsofwar.row.stock.fleet.loco.LocoKof;
import scala.collection.parallel.ParIterableLike;

import javax.vecmath.Vector3f;


@Mod.EventBusSubscriber
public class HandlerStock{
	@SubscribeEvent
	public static void on(WorldEvent.Unload e){
		RoW.clearStockMap(e.getWorld());
	}

//	@Mod.EventHandler
//	public void serverStart(FMLServerStartedEvent e){
//		GameRules game = FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0).getGameRules();
//	}

//	@SubscribeEvent
//	public static void on(WorldEvent.Load e){
//		GameRules gRules = e.getWorld().getGameRules();
//		gRules.setOrCreateGameRule("doStockSmoke", "true");
//	}

	@SubscribeEvent
	public static void on(PlayerInteractEvent.EntityInteractSpecific e){
		EntityPlayer player = e.getEntityPlayer();
		if(e.getTarget() instanceof LocoKof && !player.isSneaking()){
			LocoKof loco = (LocoKof) e.getTarget();
			float df = dist(loco, e.getLocalPos(), loco.frontPlate);
			float dl = dist(loco, e.getLocalPos(), loco.footLeft);
			float dr = dist(loco, e.getLocalPos(), loco.footRight);
			float lim = 0.9f;
			if(dl < lim) loco.nextPass = 1;
			else if(dr < lim) loco.nextPass = 2;
			else if(df < lim) loco.nextPass = 3;
			else loco.nextPass = 0;
			player.startRiding(loco);
		}
		if(e.getTarget() instanceof IDriveableTruck && !player.isSneaking()){
			IDriveableTruck car = (IDriveableTruck) e.getTarget();
			float dr = dist(e.getTarget(), e.getLocalPos(), car.getDriverPosRear());
			float df = dist(e.getTarget(), e.getLocalPos(), car.getDriverPosFront());
			float lim = 3.6f;
			if(dr < lim) car.setNextPass(1);
			else if(df < lim) car.setNextPass(2);
			else car.setNextPass(0);
			player.startRiding(e.getTarget());
		}

		if(e.getTarget() instanceof CarBrigadetender){
			CarBrigadetender car = (CarBrigadetender) e.getTarget();
			car.updateBB();
			AxisAlignedBB bb1 = car.seatBoxFront;
			AxisAlignedBB bb2 = car.seatBoxRear;
			double d0 = Minecraft.getMinecraft().playerController.getBlockReachDistance();
			Vec3d vec3d = player.getPositionEyes(0.0f);
			Vec3d vec3d1 = player.getLook(1.0f);
			Vec3d vec3d2 = vec3d.addVector(vec3d1.x * d0, vec3d1.y * d0, vec3d1.z * d0);
			RayTraceResult resultFront = bb1.calculateIntercept(vec3d, vec3d2);
			RayTraceResult resultRear = bb2.calculateIntercept(vec3d, vec3d2);
			car.nextPass = 0;
			if (resultFront != null){
				Vec3d hit = resultFront.hitVec;
				car.spawnParticle(EnumParticleTypes.REDSTONE, hit);
				car.nextPass = 1;
			}else if (resultRear != null){
				Vec3d hit = resultRear.hitVec;
				car.spawnParticle(EnumParticleTypes.REDSTONE, hit);
				car.nextPass = 2;
			}

			//player.startRiding(car);
		}
	}

	private static float dist(Entity e, Vec3d local, RotaVec p){
		Vector3f pos = new Vector3f((float) (e.posX+local.x), (float) (e.posY+local.y), (float) (e.posZ+local.z));
		pos.sub(new Vector3f(p.getX(), p.getY(), p.getZ()));
		return pos.length();
	}

//	@SubscribeEvent
//	public static void on(EntityViewRenderEvent.CameraSetup event){
//		EntityPlayer player = FMLClientHandler.instance().getClientPlayerEntity();
//		if(player != null && player.isRiding() && player.getRidingEntity() != null &&
//				player.getRidingEntity() instanceof RollingStock && !event.isCanceled()){
//			RollingStock stock = (RollingStock) player.getRidingEntity();
//			float yaw = stock.prevRotationYaw+
//					MathHelper.wrapDegrees(stock.rotationYaw-stock.prevRotationYaw)*(float)event.getRenderPartialTicks();
//			float pitch = stock.prevRotationPitch+
//					MathHelper.wrapDegrees(stock.rotationPitch-stock.prevRotationPitch)*(float)event.getRenderPartialTicks();
//			double radian = Math.toRadians(yaw);
////			GL11.glPushMatrix();
//			GL11.glTranslatef(0, player.getEyeHeight(), 0);
//			GL11.glRotated(-pitch, Math.cos(radian), 0F, Math.sin(radian));
//			GL11.glTranslatef(0, -player.getEyeHeight(), 0);
//			GL11.glRotated(2*pitch, Math.cos(radian), 0F, Math.sin(radian));
////			GL11.glRotated(pitch, Math.cos(radian), 0F, Math.sin(radian));
//		}

//	}

//	@SideOnly(Side.CLIENT)
//	@SubscribeEvent
//	public static void on(TickEvent.RenderTickEvent e){
//		if(e.phase != TickEvent.Phase.END) return;
//		World world = FMLClientHandler.instance().getClient().world;
//		if(!FMLClientHandler.instance().getClient().isGamePaused())
//			updateTrainsPost(world);
//	}

	/*
	*
	* @SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void onClient(TickEvent.PlayerTickEvent e){
		if(e.phase != TickEvent.Phase.START) return;
		if(e.side != Side.CLIENT) return;
		if(e.player != FMLClientHandler.instance().getClientPlayerEntity()) return;
		World world = FMLClientHandler.instance().getClient().world;
		if(!FMLClientHandler.instance().getClient().isGamePaused())
			updateTrainsPost(world);
	}

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void onIntegratedServer(TickEvent.PlayerTickEvent e){
		if(e.phase != TickEvent.Phase.START) return;
		if(e.side != Side.SERVER) return;
		if(e.player.getUniqueID() != FMLClientHandler.instance().getClientPlayerEntity().getUniqueID()) return;
		if(FMLClientHandler.instance().getClient().isIntegratedServerRunning()){
			if(!FMLClientHandler.instance().getClient().isGamePaused())
				for(World world : FMLClientHandler.instance().getServer().worlds) updateTrainsPost(world);
		}
	}

	@SideOnly(Side.SERVER)
	@SubscribeEvent
	public static void onDedicatedServer(TickEvent.ServerTickEvent e){
		if(e.phase != TickEvent.Phase.END) return;
		{
			for(World world : FMLServerHandler.instance().getServer().worlds) updateTrainsPost(world);
		}
	}
	*
	* */

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void on(TickEvent.ClientTickEvent e){
		if(e.phase != TickEvent.Phase.END) return;
		World world = FMLClientHandler.instance().getClient().world;
		if(world != null && world.isRemote)
			if(!FMLClientHandler.instance().getClient().isGamePaused())
				updateTrainsPost(world);
	}

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void onClient(TickEvent.ServerTickEvent e){
		if(e.phase != TickEvent.Phase.END) return;
		if(FMLClientHandler.instance().getClient().isIntegratedServerRunning()){
			if(!FMLClientHandler.instance().getClient().isGamePaused())
				for(World world : FMLClientHandler.instance().getServer().worlds)
					if(world != null && !world.isRemote)
						updateTrainsPost(world);
		}
	}

	@SideOnly(Side.SERVER)
	@SubscribeEvent
	public static void on(TickEvent.ServerTickEvent e){
		if(e.phase != TickEvent.Phase.END) return;
		for(World world : FMLServerHandler.instance().getServer().worlds)
			if(world != null && !world.isRemote)
				updateTrainsPost(world);
	}

	private static void updateTrainsPost(World world){
//		long b = world.getTotalWorldTime();
//		for(RollingStock stock : RoW.getRespectiveStockMap(world).values())
//			if(stock != null && world.isBlockLoaded(stock.getPosition()) && stock.ticksExisted > 20)
//				stock.onUpdateTraction();
//		for(RollingStock stock : RoW.getRespectiveStockMap(world).values())
//			if(stock != null && world.isBlockLoaded(stock.getPosition()) && stock.ticksExisted > 20)
//				stock.onUpdateBraking();
//		for(RollingStock stock : RoW.getRespectiveStockMap(world).values())
//			if(stock != null && world.isBlockLoaded(stock.getPosition()) && stock.ticksExisted > 20)
//				stock.onUpdateCoupling();
//		if(!world.isRemote)
//			for(RollingStock stock : RoW.getRespectiveStockMap(world).values())
//				if(stock != null && world.isBlockLoaded(stock.getPosition()) && stock.ticksExisted > 20 && stock.ticksExisted%20 == 0)
//					RoWStock.network.sendToAll(new PacketPosition(stock, false));
		for(RollingStock stock : RoW.getRespectiveStockMap(world).values())
			if(stock != null && world.isBlockLoaded(stock.getPosition()) && stock.ticksExisted > 20)
				stock.onUpdatePost();
	}
}
