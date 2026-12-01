package net.railsofwar.row.stock.fleet;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame1A;

public class EntityAxle extends RollingStock{
	private RollerFrame1A frame;
	public RotaVec driverPos;
	public RotaVec dismountPos;

	public EntityAxle(World world){
		super(world);
		this.setSize(10f/16, 40f/16);
		this.frame2stockOffset = 0f/16;
		this.rearCouplerShift = 51f/16;
		this.frontCouplerShift = 51f/16;
		this.driverPos = new RotaVec(this, 0f/16, 12f/16, 0f/16); // 2f/16
		this.dismountPos = new RotaVec(this, -40f/16, 12f/16, 0f/16); // 2f/16
		this.init();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrame1A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch, 6f/16);
	}

	@Override
	public void onUpdate(){
		onEntityUpdate();
//		applyMotionCompound(true, 0.05f);
	}

	@Override
	protected boolean canBeRidden(Entity entityIn){
		return false;
	}

	@Override
	public RotaVec getPositionForPassenger(Entity passenger){
		return driverPos;
	}

	@Override
	public RotaVec getDismountPosition(Entity passenger){
		return dismountPos;
	}

	@Override
	public RollerFrame getFrame(){
		return frame;
	}

	@Override
	public EnumCoupler getCouplerFront(){
		return EnumCoupler.BufferNChains750;
	}

	@Override
	public EnumCoupler getCouplerRear(){
		return EnumCoupler.BufferNChains750;
	}
}
