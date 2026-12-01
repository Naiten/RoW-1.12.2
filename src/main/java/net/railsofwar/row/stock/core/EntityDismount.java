package net.railsofwar.row.stock.core;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityDismount extends Entity{
	public EntityDismount(World world){
		super(world);
		this.setSize(0F, 0F);
	}

	@Override
	protected void entityInit(){
	}

	@Override
	public void onEntityUpdate(){
		super.onEntityUpdate();
		if(getPassengers().size() == 0 && ticksExisted > 10) setDead();
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound){

	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound){

	}
}
