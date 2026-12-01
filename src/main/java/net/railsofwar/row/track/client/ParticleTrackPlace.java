package net.railsofwar.row.track.client;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ParticleTrackPlace extends Particle{
	private final float customScale;

	public ParticleTrackPlace(World world, double posX, double posY, double posZ, float scale, float ageScale, EnumParticleTrackColour colour){
		super(world, posX, posY, posZ, 0.0D, 0.0D, 0.0D);
		this.motionX = motionY = motionZ = 0f;
		this.particleRed = colour.red;
		this.particleGreen = colour.green;
		this.particleBlue = colour.blue;
		this.particleScale = this.customScale = scale;
		this.particleMaxAge = (int) (32.0D/(Math.random()*0.3D+0.7D));
		this.particleMaxAge = (int) ((float) this.particleMaxAge*ageScale);
		this.particleAge = (int) (2*Math.random()*Math.PI);
		this.canCollide = false;
	}

	@Override
	public void renderParticle(BufferBuilder buffer, Entity entityIn, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ){
		particleScale = customScale*(1f+0.25f*(float) Math.sin(0.5f*particleAge));
		super.renderParticle(buffer, entityIn, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
	}

	@Override
	public void onUpdate(){
		if(this.particleAge++ >= this.particleMaxAge) this.setExpired();
		this.setParticleTextureIndex(5+this.particleAge*8/this.particleMaxAge);
	}

	public enum EnumParticleTrackColour{
		RED(1f, 0f, 0f),
		ORANGE(1f, 64f, 0f);
		final float red;
		final float green;
		final float blue;

		EnumParticleTrackColour(float red, float green, float blue){
			this.red = red;
			this.green = green;
			this.blue = blue;
		}
	}
}