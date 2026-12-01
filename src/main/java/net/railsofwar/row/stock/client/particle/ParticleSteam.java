package net.railsofwar.row.stock.client.particle;

import net.minecraft.world.World;

public class ParticleSteam extends ParticleCloud{
	public ParticleSteam(World world, double posX, double posY, double posZ, double motionX, double motionY, double motionZ, float scale, int maxAge, float rate){
		super(world, posX, posY, posZ, motionX, motionY, motionZ, scale, maxAge, rate);
		this.particleRed = this.particleGreen = this.particleBlue = .9f+(float) Math.random()*.1f;
	}
}
