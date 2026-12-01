package net.railsofwar.row.stock.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ParticleCloud extends Particle{
	private final float customScale;
	private final float rate;

	public ParticleCloud(World world, double posX, double posY, double posZ, double motionX, double motionY, double motionZ, float scale, int maxAge, float rate){
		super(world, posX, posY, posZ, 0.0D, 0.0D, 0.0D);
		this.particleRed = this.particleGreen = this.particleBlue = 1f;
		this.motionX = motionX;
		this.motionY = motionY;
		this.motionZ = motionZ;
		this.particleScale = this.customScale = scale;
		this.particleMaxAge = maxAge;//(int) (32.0D/(Math.random()*0.3D+0.7D));
//		this.particleMaxAge = (int) ((float) this.particleMaxAge*ageScale);
		this.particleAge = 0;//(int) (2*Math.random()*Math.PI);
		this.rate = rate;
		this.canCollide = false;
	}

	@Override
	public void renderParticle(BufferBuilder buffer, Entity entityIn, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ){
		float mult = 4F+1F*(float) Math.pow(particleAge*rate/particleMaxAge, Math.E);
		mult = Math.max(Math.min(mult, 10f), 0f);
		this.particleScale = this.customScale*mult;
		super.renderParticle(buffer, entityIn, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
	}

	@Override
	public void onUpdate(){
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		if(particleAge++ >= particleMaxAge) setExpired();
		int index = 1+this.particleAge*8/this.particleMaxAge;
		index = 4+5*particleAge/particleMaxAge-(Math.random() < 0.5f ? (int) (Math.random()*1f) : 0);
		setParticleTextureIndex(index);
		if(Math.random() < 0.1f){
			if(particleRed < 1.0f) this.particleRed = this.particleGreen = this.particleBlue = particleRed+0.005f;
			else this.particleRed = this.particleGreen = this.particleBlue = 1.0f;
		}
		move(motionX, motionY += 0.004f, motionZ);
		if(posY-prevPosY < 0.01f || posY-prevPosY > -0.01f){
//			this.motionX *= 1.1f;
//			this.motionZ *= 1.1f;
		}
		if(this.onGround){
			this.motionX *= 0.7f;
			this.motionZ *= 0.7f;
		}
		motionX *= 0.96f;
		motionY *= 0.96f;
		motionZ *= 0.96f;
	}
}