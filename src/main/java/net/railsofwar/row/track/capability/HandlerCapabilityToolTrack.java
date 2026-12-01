package net.railsofwar.row.track.capability;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.Config;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.common.math.RotationHelper;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.enumeration.EnumDiagonal;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.enumeration.EnumTrackState;
import net.railsofwar.row.track.item.ItemTrackTool;
import net.railsofwar.row.track.packets.PacketCapabilityTrackTool;
import net.railsofwar.row.track.util.TrackDescriptor;
import net.railsofwar.row.track.util.UtilTrackGeometry;
import org.lwjgl.opengl.GL11;

import javax.vecmath.Vector3f;

import static org.lwjgl.opengl.GL11.GL_POINT_SMOOTH;

@Mod.EventBusSubscriber
public class HandlerCapabilityToolTrack{
	private static final ResourceLocation RLCapToolTrack = new ResourceLocation(RoW.modID, "capToolTrack");

	@SubscribeEvent
	public static void on(AttachCapabilitiesEvent<Entity> e){
		if(e.getObject() instanceof EntityPlayer)
			e.addCapability(RLCapToolTrack, new ToolTrackProvider());
	}

	private static boolean prevInvert = false;

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void on(TickEvent.PlayerTickEvent e){
		EntityPlayer player = FMLClientHandler.instance().getClientPlayerEntity();
		if(player != null && player.hasCapability(ToolTrackProvider.CAP_TOOL_TRACK, null)){
			CapabilityToolTrack.IToolTrackCapability cap = player.getCapability(ToolTrackProvider.CAP_TOOL_TRACK, null);
			boolean current = FMLClientHandler.instance().getClient().gameSettings.keyBindSprint.isKeyDown();
			if(prevInvert != current)
				RoWTracks.network.sendToServer(new PacketCapabilityTrackTool(player.getEntityId(), current, cap.scalarB()));
			prevInvert = current;
		}
	}

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void on(MouseEvent e){
		if(e.getDwheel() != 0){
			EntityPlayer player = FMLClientHandler.instance().getClientPlayerEntity();
			if(player != null && player.getHeldItemMainhand() != null && player.hasCapability(ToolTrackProvider.CAP_TOOL_TRACK, null)
					&& (player.getHeldItemMainhand().getItem() == RoWTracks.toolTrack || player.getHeldItemMainhand().getItem() == RoWTracks.toolTrackSwitchCircular)){
				CapabilityToolTrack.IToolTrackCapability cap = player.getCapability(ToolTrackProvider.CAP_TOOL_TRACK, null);
				if(cap.doneFirst()){
					int b = Math.max(cap.scalarB()+(int) Math.signum(e.getDwheel()), 1);
					RoWTracks.network.sendToServer(new PacketCapabilityTrackTool(player.getEntityId(), cap.invert(), b));
					e.setCanceled(true);
				}
			}
		}
	}

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void on(PlayerInteractEvent.RightClickItem e){
		if(e.getHand() == EnumHand.OFF_HAND || e.getItemStack() == null || !(e.getItemStack().getItem() instanceof ItemTrackTool))
			return;
		EntityPlayer player = e.getEntityPlayer();
		Minecraft m = FMLClientHandler.instance().getClient();
		if(player != null && player.hasCapability(ToolTrackProvider.CAP_TOOL_TRACK, null)){
			if(m.objectMouseOver != null && m.objectMouseOver.typeOfHit != RayTraceResult.Type.MISS && m.objectMouseOver.getBlockPos() != null)
				return;
			RoWTracks.network.sendToServer(new PacketCapabilityTrackTool(player.getEntityId()));
			e.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void on(PlayerInteractEvent.RightClickBlock e){
		if(e.getHand() == EnumHand.OFF_HAND || e.getItemStack() == null || !(e.getItemStack().getItem() instanceof ItemTrackTool))
			return;
		EntityPlayer player = e.getEntityPlayer();
		World world = player.world;
		ItemStack stack = player.getHeldItemMainhand();
		boolean skip = world.isRemote && FMLClientHandler.instance().getClient().isIntegratedServerRunning();
		if(player != null && player.hasCapability(ToolTrackProvider.CAP_TOOL_TRACK, e.getFace())){
			e.setCanceled(true);
			CapabilityToolTrack.IToolTrackCapability cap = player.getCapability(ToolTrackProvider.CAP_TOOL_TRACK, e.getFace());
			int scalarB = cap.scalarB();
			if(stack.getItem() == RoWTracks.toolTrack || stack.getItem() == RoWTracks.toolTrackSwitchCircular)
				scalarB = Math.max(scalarB, 1);
			if(!cap.doneFirst()){
				if(!skip){
					cap.setDone(true);
					if(world.getBlockState(e.getPos()).getBlock().isReplaceable(world, e.getPos()))
						cap.setPos(e.getPos());
					else
						cap.setPos(e.getPos().up());
					if(stack.getItem() != RoWTracks.toolTrackDiamond) cap.setScalarB(4);
				}
			}else if(cap.doneFirst()){
				BlockPos p1 = cap.getOrigin();
				BlockPos p2 = e.getPos();
				if(!world.getBlockState(p2).getBlock().isReplaceable(world, p2)) p2 = p2.up();
//				if(p2.getY() != p1.getY() && scalarB == 0) return;
				if(stack.getItem() == RoWTracks.toolTrack){
					if(scalarB == 8){
						BlockPos vector = p2.subtract(p1);
						float yaw = (float) Math.toDegrees(Math.atan2(-vector.getX(), vector.getZ()));
						if(getLength(vector)+1 == 1) yaw = player.rotationYaw;
						yaw = Math.abs(yaw%90);
						if(yaw < 22.5f || yaw > 67.5f)
							if(!cap.invert())
								doTrackStraight(world, player, p1, p2);
							else
								doTrackStraight(world, player, p2, p1);
						else
							doTrackDiagonal(world, player, p1, p2);
					}else if(scalarB > 8){
						doTrackSlopeStraight(world, player, p1, p2, scalarB-8);
					}else{
						BlockPos vector = p2.subtract(p1);
						EnumDirectionSWNE direction = getDirection(vector);
						float i1 = p2.getX(), j1 = p2.getY(), k1 = p2.getZ();
						int w = getWidth(vector);
						float radian = EnumDiagonal.byOrdinal(scalarB).getRadian();
						int l1 = UtilTrackGeometry.getCircularHeight(w+.5f, radian)-1;
						if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST)
							i1 = p1.getX()+Math.signum(vector.getX())*l1;
						else
							k1 = p1.getZ()+Math.signum(vector.getZ())*l1;
						BlockPos p3 = new BlockPos(i1, j1, k1);
						if(!cap.invert())
							doTrackCircular(world, player, p1, p2, scalarB, false);
						else
							doTrackCircular(world, player, p3, p1, scalarB, false);
					}
				}else if(stack.getItem() == RoWTracks.toolTrackSwitchCircular){
					scalarB = 4; //Math.min(scalarB, 7);
					BlockPos vector = p2.subtract(p1);
					EnumDirectionSWNE direction = getDirection(vector);
					float i1 = p2.getX(), j1 = p2.getY(), k1 = p2.getZ();
					int w = getWidth(vector);
					float radian = EnumDiagonal.byOrdinal(scalarB).getRadian();
					int l1 = UtilTrackGeometry.getCircularHeight(w+.5f, radian)-1;
					if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST)
						i1 = p1.getX()+Math.signum(vector.getX())*l1;
					else
						k1 = p1.getZ()+Math.signum(vector.getZ())*l1;
					BlockPos p3 = new BlockPos(i1, j1, k1);
					if(!cap.invert())
						doTrackCircular(world, player, p1, p2, scalarB, true);
					else
						doTrackCircular(world, player, p3, p1, scalarB, true);
				}else if(stack.getItem() == RoWTracks.toolTrackSwitchWye){
					BlockPos vector = p2.subtract(p1);
					EnumDirectionSWNE direction = getDirection(vector);
					float i1 = p2.getX(), j1 = p2.getY(), k1 = p2.getZ();
					int w = getWidth(vector);
					int l1 = UtilTrackGeometry.getCircularHeight(w+.5f, UtilTrackGeometry.ANGLE45)-1;
					if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST)
						i1 = p1.getX()+Math.signum(vector.getX())*l1;
					else
						k1 = p1.getZ()+Math.signum(vector.getZ())*l1;
					BlockPos p3 = new BlockPos(i1, j1, k1);
					if(!cap.invert())
						doTrackWye(world, player, p1, p2);
					else
						doTrackWye(world, player, p3, p1);
				}else if(stack.getItem() == RoWTracks.toolTrackDiamond){
					doTrackDiamond(world, player, p1, p2);
				}
				if(!skip){
					cap.setDone(false);
					cap.setScalarB(0);
					cap.setInvert(false);
				}
			}
		}
	}

	private static void doTrackDiamond(World world, EntityPlayer player, BlockPos p1, BlockPos p2){
		BlockPos vector = p2.subtract(p1);
		EnumDirectionSWNE direction = getDirection(vector);
		if(getWidth(vector) == 0){
			(new TrackDescriptor(p1, EnumRailway.RW750STAGGERED, EnumTrackShape.DIAMOND_STRAIGHT, 0, 0, false, EnumTrackState.WORKING, direction)).place(world);
		}else if(getWidth(vector) == getLength(vector)){
			direction = EnumDirectionSWNE.fromAngle(Math.toDegrees(Math.atan2(-vector.getX(), vector.getZ()))-45f);
			(new TrackDescriptor(p1, EnumRailway.RW750STAGGERED, EnumTrackShape.DIAMOND_DIAGONAL, 0, 0, false, EnumTrackState.WORKING, direction)).place(world);
		}else if(getLength(vector) > 0 && getWidth(vector) > 0){
			(new TrackDescriptor(p1, EnumRailway.RW750STAGGERED, EnumTrackShape.DIAMOND_SHARP, 0, 0,
					vector.getX()*vector.getZ()*(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST ? -1 : 1) > 1,
					EnumTrackState.WORKING, direction)).place(world);
		}
	}

	private static void doTrackCircular(World world, EntityPlayer player, BlockPos p1, BlockPos p2, int base, boolean points){
		BlockPos vector = p2.subtract(p1);
		EnumDirectionSWNE direction = getDirection(vector);
		int width = getWidth(vector);
		if(width > 0 && width < 16)
			(new TrackDescriptor(p1, EnumRailway.RW750STAGGERED,
					points ? EnumTrackShape.SWITCH_CIRCULAR : EnumTrackShape.CIRCULAR, width, base,
					getCircularMirrored(direction, vector), EnumTrackState.WORKING, direction)).place(world);
		else
			player.sendStatusMessage(new TextComponentString("Piece span: "+width+" out of 1-15 range!"), true);
	}

	private static void doTrackWye(World world, EntityPlayer player, BlockPos p1, BlockPos p2){
		BlockPos vector = p2.subtract(p1);
		EnumDirectionSWNE direction = getDirection(vector);
		int width = getWidth(vector);
		if(width > 0 && width < 16)
			(new TrackDescriptor(p1, EnumRailway.RW750STAGGERED,
					EnumTrackShape.SWITCH_WYE, width, 0,
					getCircularMirrored(direction, vector), EnumTrackState.WORKING, direction)).place(world);
		else
			player.sendStatusMessage(new TextComponentString("Piece span: "+width+" out of 1-15 range!"), true);
	}

	private static boolean getCircularMirrored(EnumDirectionSWNE direction, BlockPos vector){
		switch(direction){
			case WEST:
				return vector.getZ() > 0;
			case NORTH:
				return vector.getX() < 0;
			case EAST:
				return vector.getZ() < 0;
			default:
				return vector.getX() > 0;
		}
	}

	private static void doTrackDiagonal(World world, EntityPlayer player, BlockPos p1, BlockPos p2){
		BlockPos vector = p2.subtract(p1);
		float yaw = (float) Math.toDegrees(Math.atan2(-vector.getX(), vector.getZ()));
		EnumDirectionSWNE dir = EnumDirectionSWNE.fromAngle(yaw-45f);
		float h = (float) Math.sqrt(vector.getX()*vector.getX()+vector.getZ()*vector.getZ());
		float a = yaw-dir.getAzimuth()-45f;
		int length = (int) Math.round(h*Math.cos(Math.toRadians(a))*0.707106f+1f);
		if(length == 1) dir = EnumDirectionSWNE.fromAngle(player.rotationYaw-45f);
		int cutLength = 16;
		int pieces = Math.floorDiv(length, cutLength);
		int filler = Math.floorMod(length, cutLength);
		for(int n = 0; n < pieces; n++)
			(new TrackDescriptor(p1.add(dir.ort(n*cutLength)).add(dir.getCW().ort(n*cutLength)), EnumRailway.RW750STAGGERED, EnumTrackShape.DIAGONAL,
					cutLength, 0, false,
					EnumTrackState.WORKING, dir)).place(world);
		if(filler > 0)
			(new TrackDescriptor(p1.add(dir.ort(pieces*cutLength)).add(dir.getCW().ort(pieces*cutLength)), EnumRailway.RW750STAGGERED,
					EnumTrackShape.DIAGONAL, filler, 0, false, EnumTrackState.WORKING, dir)).place(world);
	}

	private static void doTrackSlopeStraight(World world, EntityPlayer player, BlockPos p1, BlockPos p2, int raise){
		BlockPos vector = p2.subtract(p1);
		EnumDirectionSWNE direction = getDirection(vector);
		int length = getLength(vector)+1;
		if(length < 8){
			player.sendStatusMessage(new TextComponentString("Piece length: "+length+" is smaller than 8!"), true);
			return;
		}
		if(length*1f/raise < 4){
			player.sendStatusMessage(new TextComponentString("Piece grade: "+raise+"/"+length+" is steeper than 1/4!"), true);
			return;
		}
		(new TrackDescriptor(p1, EnumRailway.RW750STAGGERED, EnumTrackShape.SLOPE_STRAIGHT,
				length, raise, false, EnumTrackState.WORKING, direction)).place(world);
	}

	private static void doTrackStraight(World world, EntityPlayer player, BlockPos p1, BlockPos p2){
		BlockPos vector = p2.subtract(p1);
		int length = getLength(vector)+1;
		EnumDirectionSWNE direction = getDirection(vector);
		if(length == 1) direction = EnumDirectionSWNE.fromAngle(player.rotationYaw);
		int cutLength = Config.trackCutLength;
		int pieces = Math.floorDiv(length, cutLength);
		int filler = Math.floorMod(length, cutLength);
		for(int n = 0; n < pieces; n++)
			(new TrackDescriptor(p1.add(direction.ort(n*cutLength)), EnumRailway.RW750STAGGERED, EnumTrackShape.STRAIGHT, cutLength, 0, false,
					EnumTrackState.WORKING, direction)).place(world);
		if(filler > 0)
			(new TrackDescriptor(p1.add(direction.ort(pieces*cutLength)), EnumRailway.RW750STAGGERED, EnumTrackShape.STRAIGHT,
					filler, 0, false, EnumTrackState.WORKING, direction)).place(world);
	}

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void on(RenderWorldLastEvent e){
		if(FMLClientHandler.instance().getClient().gameSettings.thirdPersonView == 0)
			render(FMLClientHandler.instance().getClientPlayerEntity(), e.getPartialTicks());
	}

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void on(RenderPlayerEvent.Pre e){
		render(e.getEntityPlayer(), e.getPartialRenderTick());
	}

	@SideOnly(Side.CLIENT)
	private static void render(EntityPlayer player, float tick){
		World world = player.world;
		Minecraft m = Minecraft.getMinecraft();
		ItemStack stack = player.getHeldItemMainhand();
		if(m.player != player) return;
		if(player.getRidingEntity() == null
				&& stack != null
				&& stack.getItem() instanceof ItemTrackTool
				&& player.hasCapability(ToolTrackProvider.CAP_TOOL_TRACK, null)){
			CapabilityToolTrack.IToolTrackCapability cap = player.getCapability(ToolTrackProvider.CAP_TOOL_TRACK, null);
			if(!cap.doneFirst()) return;
			BlockPos p1 = cap.getOrigin();
			int scalarB = cap.scalarB();
			if(stack.getItem() == RoWTracks.toolTrack || stack.getItem() == RoWTracks.toolTrackSwitchCircular)
				scalarB = Math.max(scalarB, 1);
			if(m.objectMouseOver != null && m.objectMouseOver.typeOfHit == RayTraceResult.Type.BLOCK && m.objectMouseOver.getBlockPos() != null){
				BlockPos p2 = m.objectMouseOver.getBlockPos();
				if(!world.getBlockState(p2).getBlock().isReplaceable(world, p2)) p2 = p2.up();
//				if(p2.getY() != p1.getY() && scalarB == 0) return;
				if(stack.getItem() == RoWTracks.toolTrack){
					if(scalarB == 8){
						BlockPos vector = p2.subtract(p1);
						float yaw = (float) Math.toDegrees(Math.atan2(-vector.getX(), vector.getZ()));
						if(getLength(vector)+1 == 1) yaw = player.rotationYaw;
						yaw = Math.abs(yaw%90);
						if(yaw < 22.5f || yaw > 67.5f)
							if(!FMLClientHandler.instance().getClient().gameSettings.keyBindSprint.isKeyDown())
								renderTrackStraight(player, p1, p2, tick);
							else
								renderTrackStraight(player, p2, p1, tick);
						else
							renderTrackDiagonal(player, p1, p2, scalarB, tick);
					}else if(scalarB > 8){
						renderTrackSlopeStraight(player, p1, p2, scalarB-8, tick);
					}else{
						BlockPos vector = p2.subtract(p1);
						EnumDirectionSWNE direction = getDirection(vector);
						float i1 = p2.getX(), j1 = p2.getY(), k1 = p2.getZ();
						int w = getWidth(vector);
						float radian = EnumDiagonal.byOrdinal(scalarB).getRadian();
						int l1 = UtilTrackGeometry.getCircularHeight(w+.5f, radian)-1;
						if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST)
							i1 = p1.getX()+Math.signum(vector.getX())*l1;
						else
							k1 = p1.getZ()+Math.signum(vector.getZ())*l1;
						BlockPos p3 = new BlockPos(i1, j1, k1);
						if(!FMLClientHandler.instance().getClient().gameSettings.keyBindSprint.isKeyDown())
							renderTrackCircular(player, p1, p3, p2, scalarB, tick, false);
						else
							renderTrackCircular(player, p3, p1, p2, scalarB, tick, false);
					}
				}else if(stack.getItem() == RoWTracks.toolTrackSwitchCircular){
					scalarB = 4;
					BlockPos vector = p2.subtract(p1);
					EnumDirectionSWNE direction = getDirection(vector);
					float i1 = p2.getX(), j1 = p2.getY(), k1 = p2.getZ();
					int w = getWidth(vector);
					float radian = EnumDiagonal.byOrdinal(scalarB).getRadian();
					int l1 = UtilTrackGeometry.getCircularHeight(w+.5f, radian)-1;
					if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST)
						i1 = p1.getX()+Math.signum(vector.getX())*l1;
					else
						k1 = p1.getZ()+Math.signum(vector.getZ())*l1;
					BlockPos p3 = new BlockPos(i1, j1, k1);
					if(!FMLClientHandler.instance().getClient().gameSettings.keyBindSprint.isKeyDown())
						renderTrackCircular(player, p1, p3, p2, scalarB, tick, true);
					else
						renderTrackCircular(player, p3, p1, p2, scalarB, tick, true);
				}else if(stack.getItem() == RoWTracks.toolTrackSwitchWye){
					BlockPos vector = p2.subtract(p1);
					EnumDirectionSWNE direction = getDirection(vector);
					float i1 = p2.getX(), j1 = p2.getY(), k1 = p2.getZ();
					int w = getWidth(vector);
					float radian = EnumDiagonal.byOrdinal(scalarB).getRadian();
					int l1 = UtilTrackGeometry.getCircularHeight(w+.5f, radian)-1;
					if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST)
						i1 = p1.getX()+Math.signum(vector.getX())*l1;
					else
						k1 = p1.getZ()+Math.signum(vector.getZ())*l1;
					BlockPos p3 = new BlockPos(i1, j1, k1);
					if(!FMLClientHandler.instance().getClient().gameSettings.keyBindSprint.isKeyDown())
						renderTrackWye(player, p1, p3, p2, tick);
					else
						renderTrackWye(player, p3, p1, p2, tick);
				}else if(stack.getItem() == RoWTracks.toolTrackDiamond){
					renderTrackDiamond(player, p1, p2, tick);
				}
			}
		}
	}

	@SideOnly(Side.CLIENT)
	private static void renderTrackDiamond(EntityPlayer player, BlockPos p1, BlockPos p2, float tick){
		BlockPos vector = p2.subtract(p1);
		renderVector(player, tick, 0f, 0f, 1f, p2.getX()+.5f, p2.getY(), p2.getZ()+.5f, p2.getX()+.5f, p2.getY()+3f, p2.getZ()+.5f);
		if(getWidth(vector) == 0){
			renderVector(player, tick, 1f, 0f, 0f, p1.getX()+2f, p1.getY(), p1.getZ()+.5f, p1.getX()+2f, p1.getY()+3f, p1.getZ()+.5f);
			renderVector(player, tick, 1f, 0f, 0f, p1.getX()-1f, p1.getY(), p1.getZ()+.5f, p1.getX()-1f, p1.getY()+3f, p1.getZ()+.5f);
			renderVector(player, tick, 1f, 0f, 0f, p1.getX()+.5f, p1.getY(), p1.getZ()+2f, p1.getX()+.5f, p1.getY()+3f, p1.getZ()+2f);
			renderVector(player, tick, 1f, 0f, 0f, p1.getX()+.5f, p1.getY(), p1.getZ()-1f, p1.getX()+.5f, p1.getY()+3f, p1.getZ()-1f);
			renderVector(player, tick, 0f, 1f, 0f, p1.getX()-1f, p1.getY()+1.5f, p1.getZ()+.5f, p1.getX()+2f, p1.getY()+1.5f, p1.getZ()+.5f);
			renderVector(player, tick, 0f, 1f, 0f, p1.getX()+.5f, p1.getY()+1.5f, p1.getZ()-1f, p1.getX()+.5f, p1.getY()+1.5f, p1.getZ()+2f);
			player.sendStatusMessage(new TextComponentString("Diamond shape: straight"), true);
		}else if(getWidth(vector) == getLength(vector)){
			renderVector(player, tick, 1f, 0f, 0f, p1.getX()+2f, p1.getY(), p1.getZ()+2f, p1.getX()+2f, p1.getY()+3f, p1.getZ()+2f);
			renderVector(player, tick, 1f, 0f, 0f, p1.getX()-1f, p1.getY(), p1.getZ()-1f, p1.getX()-1f, p1.getY()+3f, p1.getZ()-1f);
			renderVector(player, tick, 1f, 0f, 0f, p1.getX()+2f, p1.getY(), p1.getZ()-1f, p1.getX()+2f, p1.getY()+3f, p1.getZ()-1f);
			renderVector(player, tick, 1f, 0f, 0f, p1.getX()-1f, p1.getY(), p1.getZ()+2f, p1.getX()-1f, p1.getY()+3f, p1.getZ()+2f);
			renderVector(player, tick, 0f, 1f, 0f, p1.getX()-1f, p1.getY()+1.5f, p1.getZ()-1f, p1.getX()+2f, p1.getY()+1.5f, p1.getZ()+2f);
			renderVector(player, tick, 0f, 1f, 0f, p1.getX()-1f, p1.getY()+1.5f, p1.getZ()+2f, p1.getX()+2f, p1.getY()+1.5f, p1.getZ()-1f);
			player.sendStatusMessage(new TextComponentString("Diamond shape: diagonal"), true);
		}else if(getLength(vector) > 0 && getWidth(vector) > 0){
			EnumDirectionSWNE direction = getDirection(vector);
			float f = 1.5f*Math.signum(vector.getX())*Math.signum(vector.getZ());
			if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST){
				renderVector(player, tick, 1f, 0f, 0f, p1.getX()+3f, p1.getY(), p1.getZ()+.5f, p1.getX()+3f, p1.getY()+3f, p1.getZ()+.5f);
				renderVector(player, tick, 1f, 0f, 0f, p1.getX()-2f, p1.getY(), p1.getZ()+.5f, p1.getX()-2f, p1.getY()+3f, p1.getZ()+.5f);
				renderVector(player, tick, 1f, 0f, 0f, p1.getX()+.5f+f, p1.getY(), p1.getZ()+2f, p1.getX()+.5f+f, p1.getY()+3f, p1.getZ()+2f);
				renderVector(player, tick, 1f, 0f, 0f, p1.getX()+.5f-f, p1.getY(), p1.getZ()-1f, p1.getX()+.5f-f, p1.getY()+3f, p1.getZ()-1f);
				renderVector(player, tick, 0f, 1f, 0f, p1.getX()-2f, p1.getY()+1.5f, p1.getZ()+.5f, p1.getX()+3f, p1.getY()+1.5f, p1.getZ()+.5f);
				renderVector(player, tick, 0f, 1f, 0f, p1.getX()+.5f+f, p1.getY()+1.5f, p1.getZ()+2f, p1.getX()+.5f-f, p1.getY()+1.5f, p1.getZ()-1f);
			}else{
				renderVector(player, tick, 1f, 0f, 0f, p1.getX()+.5f, p1.getY(), p1.getZ()+3f, p1.getX()+.5f, p1.getY()+3f, p1.getZ()+3f);
				renderVector(player, tick, 1f, 0f, 0f, p1.getX()+.5f, p1.getY(), p1.getZ()-2f, p1.getX()+.5f, p1.getY()+3f, p1.getZ()-2);
				renderVector(player, tick, 1f, 0f, 0f, p1.getX()-1f, p1.getY(), p1.getZ()+.5f-f, p1.getX()-1f, p1.getY()+3f, p1.getZ()+.5f-f);
				renderVector(player, tick, 1f, 0f, 0f, p1.getX()+2f, p1.getY(), p1.getZ()+.5f+f, p1.getX()+2f, p1.getY()+3f, p1.getZ()+.5f+f);
				renderVector(player, tick, 0f, 1f, 0f, p1.getX()+.5f, p1.getY()+1.5f, p1.getZ()-2f, p1.getX()+.5f, p1.getY()+1.5f, p1.getZ()+3f);
				renderVector(player, tick, 0f, 1f, 0f, p1.getX()-1f, p1.getY()+1.5f, p1.getZ()+.5f-f, p1.getX()+2f, p1.getY()+1.5f, p1.getZ()+.5f+f);
			}
			player.sendStatusMessage(new TextComponentString("Diamond shape: sharp"), true);
		}
	}

	@SideOnly(Side.CLIENT)
	private static void renderTrackCircular(EntityPlayer player, BlockPos p1, BlockPos p2, BlockPos pm, int ordinal, float tick, boolean points){
		BlockPos vector = p2.subtract(p1);
		EnumDirectionSWNE direction = getDirection(vector);
		float h = 1.5f;
		int w = getWidth(vector);
		float radian = EnumDiagonal.byOrdinal(ordinal).getRadian();
		float gap = UtilTrackGeometry.getCircularGap(w+0.5f, radian);
		boolean mirrored = getCircularMirrored(direction, vector);
		Vector3f mid = new Vector3f(p1.getX()+0.5f, p1.getY(), p1.getZ()+0.5f);
		Vector3f start = new Vector3f(mid);
		start.add(direction.ort(-0.5f));
		Vector3f fill = new Vector3f(start);
		fill.add(direction.ort(gap));
		renderVector(player, tick, 1f, 0f, 0f, start.x, start.y, start.z, start.x, start.y+3f, start.z);
		renderVector(player, tick, 0f, 1f, 0f, start.x, start.y+h, start.z, fill.x, fill.y+h, fill.z);
		renderArc(player, p1, direction, w, ordinal, mirrored, tick);
		renderVector(player, tick, 0f, 0f, 1f, pm.getX()+.5f, pm.getY(), pm.getZ()+.5f, pm.getX()+.5f, pm.getY()+3f, pm.getZ()+.5f);
		if(points){
			int l1 = UtilTrackGeometry.getSwitchCircularHeight(EnumRailway.RW750STAGGERED, w+.5f, radian)-1;
			float i1 = p1.getX(), j1 = p1.getY(), k1 = p1.getZ();
			if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST)
				i1 = p1.getX()+Math.signum(vector.getX())*l1;
			else k1 = p1.getZ()+Math.signum(vector.getZ())*l1;
			renderVector(player, tick, 1f, 0f, 0f, i1+.5f, j1, k1+.5f, i1+.5f, j1+3f, k1+.5f);
			renderVector(player, tick, 0f, 1f, 0f, start.x, start.y+h, start.z, i1+.5f, j1+h, k1+.5f);
		}
		int base = EnumDiagonal.byOrdinal(ordinal).getBase();
		String inc = base > 0 ? "1/"+base : Math.abs(base)+"/1";
		player.sendStatusMessage(new TextComponentString("Piece span: "+w+", outlet incline: "+inc), true);
	}

	@SideOnly(Side.CLIENT)
	private static void renderTrackWye(EntityPlayer player, BlockPos p1, BlockPos p2, BlockPos pm, float tick){
		BlockPos vector = p2.subtract(p1);
		EnumDirectionSWNE direction = getDirection(vector);
		float h = 1.5f;
		int w = getWidth(vector);
		float gap = UtilTrackGeometry.getCircularGap(w+0.5f, UtilTrackGeometry.ANGLE45);
		Vector3f mid = new Vector3f(p1.getX()+0.5f, p1.getY(), p1.getZ()+0.5f);
		Vector3f start = new Vector3f(mid);
		start.add(direction.ort(-0.5f));
		Vector3f fill = new Vector3f(start);
		fill.add(direction.ort(gap));
		renderVector(player, tick, 1f, 0f, 0f, start.x, start.y, start.z, start.x, start.y+3f, start.z);
		renderVector(player, tick, 0f, 1f, 0f, start.x, start.y+h, start.z, fill.x, fill.y+h, fill.z);
		renderArc(player, p1, direction, w, 4, false, tick);
		renderArc(player, p1, direction, w, 4, true, tick);
		renderVector(player, tick, 0f, 0f, 1f, pm.getX()+.5f, pm.getY(), pm.getZ()+.5f, pm.getX()+.5f, pm.getY()+3f, pm.getZ()+.5f);
		player.sendStatusMessage(new TextComponentString("Piece span: "+w), true);
	}

	@SideOnly(Side.CLIENT)
	private static void renderArc(EntityPlayer player, BlockPos p1, EnumDirectionSWNE direction, int w, int base, boolean mirrored, float tick){
		float h = 1.5f;
		float radian = EnumDiagonal.byOrdinal(base).getRadian();
		float radius = UtilTrackGeometry.getCircularRadius(w+0.5f, radian);
		float gap = UtilTrackGeometry.getCircularGap(w+0.5f, radian);
		float length = radian*radius;
		float pieceLength = 8f/16;
		int pieces = Math.round(length/pieceLength);
		float angle = radian/pieces;
		Vector3f mid = new Vector3f(p1.getX()+0.5f, p1.getY(), p1.getZ()+0.5f);
		Vector3f start = new Vector3f(mid);
		start.add(direction.ort(-0.5f));
		Vector3f fill = new Vector3f(start);
		fill.add(direction.ort(gap));
		Vector3f centre = new Vector3f(fill);
		centre.add(direction.getCW().ort(radius*(mirrored ? -1f : 1f)));
		Vector3f current = new Vector3f(start), prev;
		for(int i = 0; i <= pieces; i++){
			prev = current;
			float transverse = (mirrored ? -1f : 1f)*radius*(float) (Math.cos(i*angle));
			float axial = radius*(float) Math.sin(i*angle);
			current = RotationHelper.rotateByDir(new Vector3f(transverse, 0f, axial), direction);
			current.add(centre);
			renderVector(player, tick, 0f, 1f, 0f, prev.x, prev.y+h, prev.z, current.x, current.y+h, current.z);
			if(i <= pieces)
				renderPoint(player, tick, 0f, 1f, 0f, current.x, current.y+h, current.z);
		}
		renderVector(player, tick, 1f, 0f, 0f, current.x, current.y, current.z, current.x, current.y+3f, current.z);
	}

	@SideOnly(Side.CLIENT)
	private static void renderTrackDiagonal(EntityPlayer player, BlockPos p1, BlockPos p2, int scalarB, float tick){
		BlockPos vector = p2.subtract(p1);
		float yaw = (float) Math.toDegrees(Math.atan2(-vector.getX(), vector.getZ()));
		float degree = 45f; //EnumDiagonal.byOrdinal(scalarB).getDegree();
		EnumDirectionSWNE dir = EnumDirectionSWNE.fromAngle(yaw-degree);
		float h = (float) Math.sqrt(vector.getX()*vector.getX()+vector.getZ()*vector.getZ());
		float a = yaw-dir.getAzimuth()-degree;
		int l = (int) Math.round(h*Math.cos(Math.toRadians(a))*Math.cos(Math.toRadians(45f)));
		Vector3f dia = new Vector3f(p1.getX(), p1.getY(), p1.getZ());
		dia.add(dir.ort(l*1f));
		dia.add(dir.getCW().ort(l*1f));
		renderVector(player, tick, 1f, 0f, 0f, p1.getX()+.5f, p1.getY(), p1.getZ()+.5f, p1.getX()+.5f, p1.getY()+3f, p1.getZ()+.5f);
		renderVector(player, tick, 0f, 0f, 1f, p2.getX()+.5f, p2.getY(), p2.getZ()+.5f, p2.getX()+.5f, p2.getY()+3f, p2.getZ()+.5f);
		renderVector(player, tick, 1f, 0f, 0f, dia.x+.5f, dia.y, dia.z+.5f, dia.x+.5f, dia.y+3f, dia.z+.5f);
		renderVector(player, tick, 0f, 1f, 0f, p1.getX()+.5f, p1.getY()+1.5f, p1.getZ()+.5f, dia.x+.5f, dia.y+1.5f, dia.z+.5f);
		player.sendStatusMessage(new TextComponentString("Piece length: "+(l+1)), true);
	}

	@SideOnly(Side.CLIENT)
	private static void renderTrackSlopeStraight(EntityPlayer player, BlockPos p1, BlockPos p2, int raise, float tick){
		BlockPos vector = p2.subtract(p1);
		EnumDirectionSWNE direction = getDirection(vector);
		int l = getLength(vector), i = p1.getX(), j = p1.getY(), k = p1.getZ();
		if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST)
			i += (int) Math.signum(vector.getX())*l;
		else k += (int) Math.signum(vector.getZ())*l;
		float h = 1.5f;
		renderVector(player, tick, 1f, 0f, 0f, p1.getX()+.5f, p1.getY(), p1.getZ()+.5f, p1.getX()+.5f, p1.getY()+3f, p1.getZ()+.5f);
		if(i != p2.getX() || k != p2.getZ())
			renderVector(player, tick, 0f, 0f, 1f, p2.getX()+.5f, p2.getY(), p2.getZ()+.5f, p2.getX()+.5f, p2.getY()+3f, p2.getZ()+.5f);
		renderVector(player, tick, 1f, 0f, 0f, i+.5f, j+raise, k+.5f, i+.5f, j+3f+raise, k+.5f);
		renderVector(player, tick, 0f, 1f, 0f, p1.getX()+.5f, p1.getY()+h, p1.getZ()+.5f, i+.5f, j+h+raise, k+.5f);
		player.sendStatusMessage(new TextComponentString("Piece length: "+(l+1)+", height: "+raise), true);
	}

	@SideOnly(Side.CLIENT)
	private static void renderTrackStraight(EntityPlayer player, BlockPos p1, BlockPos p2, float tick){
		BlockPos vector = p2.subtract(p1);
		EnumDirectionSWNE direction = getDirection(vector);
		int l = getLength(vector), i = p1.getX(), j = p1.getY(), k = p1.getZ();
		if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST)
			i += (int) Math.signum(vector.getX())*l;
		else k += (int) Math.signum(vector.getZ())*l;
		float h = 1.5f;
		renderVector(player, tick, 1f, 0f, 0f, p1.getX()+.5f, p1.getY(), p1.getZ()+.5f, p1.getX()+.5f, p1.getY()+3f, p1.getZ()+.5f);
		renderVector(player, tick, 0f, 0f, 1f, p2.getX()+.5f, p2.getY(), p2.getZ()+.5f, p2.getX()+.5f, p2.getY()+3f, p2.getZ()+.5f);
		renderVector(player, tick, 1f, 0f, 0f, i+.5f, j, k+.5f, i+.5f, j+3f, k+.5f);
		renderVector(player, tick, 0f, 1f, 0f, p1.getX()+.5f, p1.getY()+h, p1.getZ()+.5f, i+.5f, j+h, k+.5f);
		player.sendStatusMessage(new TextComponentString("Piece length: "+(l+1)), true);
	}

	private static int getWidth(BlockPos vector){
		EnumDirectionSWNE direction = getDirection(vector);
		if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST) return Math.abs(vector.getZ());
		else return Math.abs(vector.getX());
	}

	private static int getLength(BlockPos vector){
		EnumDirectionSWNE direction = getDirection(vector);
		if(direction == EnumDirectionSWNE.EAST || direction == EnumDirectionSWNE.WEST) return Math.abs(vector.getX());
		else return Math.abs(vector.getZ());
	}

	private static EnumDirectionSWNE getDirection(BlockPos vector){
		if(Math.abs(vector.getX()) > Math.abs(vector.getZ()))
			return vector.getX() > 0 ? EnumDirectionSWNE.EAST : EnumDirectionSWNE.WEST;
		else return vector.getZ() > 0 ? EnumDirectionSWNE.SOUTH : EnumDirectionSWNE.NORTH;
	}

	@SideOnly(Side.CLIENT)
	private static void renderPoint(EntityPlayer player, float tick, float r, float g, float b, float x1, float y1, float z1){
		double px = player.prevPosX+(player.posX-player.prevPosX)*tick;
		double py = player.prevPosY+(player.posY-player.prevPosY)*tick;
		double pz = player.prevPosZ+(player.posZ-player.prevPosZ)*tick;
		GL11.glPushMatrix();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder builder = tessellator.getBuffer();
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL_POINT_SMOOTH);
		GlStateManager.disableAlpha();
		GL11.glPointSize(6);
		builder.begin(GL11.GL_POINTS, DefaultVertexFormats.POSITION_COLOR);
		builder.pos(-px+x1, -py+y1, -pz+z1).color(r, g, b, 1f).endVertex();
		tessellator.draw();
		GlStateManager.enableAlpha();
		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}

	@SideOnly(Side.CLIENT)
	private static void renderVector(EntityPlayer player, float tick, float r, float g, float b,
									 float x1, float y1, float z1, float x2, float y2, float z2){
		double px = player.prevPosX+(player.posX-player.prevPosX)*tick;
		double py = player.prevPosY+(player.posY-player.prevPosY)*tick;
		double pz = player.prevPosZ+(player.posZ-player.prevPosZ)*tick;
		GL11.glPushMatrix();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder builder = tessellator.getBuffer();
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GlStateManager.disableAlpha();
		GL11.glLineWidth(10);
		builder.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
		builder.pos(-px+x1, -py+y1, -pz+z1).color(r, g, b, 1f).endVertex();
		builder.pos(-px+x2, -py+y2, -pz+z2).color(r, g, b, 1f).endVertex();
		tessellator.draw();
		GlStateManager.enableAlpha();
		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}
}
