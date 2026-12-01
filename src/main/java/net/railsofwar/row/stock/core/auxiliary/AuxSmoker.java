package net.railsofwar.row.stock.core.auxiliary;

import net.minecraft.entity.Entity;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.client.particle.ParticleSmoke;

import java.util.List;

@SideOnly(Side.CLIENT)
public class AuxSmoker{
	private Entity carrier;
	private RotaVec exhaustPos;
	private RotaVec exhaustDir;
	private int intensity;
	private float heightRange;
	private float chance;
	private float forceMedian;
	private float forceRange;
	private float forceJetChance;
	private float forceJetMedian;
	private float forceJetRange;
	private float drag;
	private float scale;
	private SmokerMaxAge maxAge;
	private SmokerAgingRate agingRate;

	public AuxSmoker(Entity carrier, RotaVec exhaustPos, RotaVec exhaustDir, int intensity, float heightRange,
					 float chance, float forceMedian, float forceRange, float forceJetChance, float forceJetMedian, float forceJetRange,
					 float drag, float scale, SmokerMaxAge maxAge, SmokerAgingRate agingRate){
		this.carrier = carrier;
		this.exhaustPos = exhaustPos;
		this.exhaustDir = exhaustDir;
		this.intensity = intensity;
		this.heightRange = heightRange;
		this.chance = chance;
		this.forceMedian = forceMedian;
		this.forceRange = forceRange;
		this.forceJetChance = forceJetChance;
		this.forceJetMedian = forceJetMedian;
		this.forceJetRange = forceJetRange;
		this.drag = drag;
		this.scale = scale;
		this.maxAge = maxAge;
		this.agingRate = agingRate;
	}

	public void doSmoke(){
		exhaustPos.onUpdate();
		exhaustDir.onUpdate();
		for(int i = 0; i < intensity; i++)
			if(Math.random() < chance){
				float force = forceMedian+(float) Math.random()*forceRange+
						(Math.random() < forceJetChance ? (forceJetMedian+(float) Math.random()*forceJetRange) : 0);
				ParticleSmoke fx = new ParticleSmoke(
						carrier.world,
						exhaustPos.getX(),
						exhaustPos.getY()+Math.random()*heightRange,
						exhaustPos.getZ(),
						(1f-drag)*carrier.motionX+exhaustDir.getRelXOut()*force,
						(1f-drag)*carrier.motionY+exhaustDir.getRelYOut()*force,
						(1f-drag)*carrier.motionZ+exhaustDir.getRelZOut()*force,
						scale,
						maxAge.get(force),
						agingRate.get(force));
				FMLClientHandler.instance().getClient().effectRenderer.addEffect(fx);
			}
	}

	public interface SmokerMaxAge{
		int get(float force);
	}

	public interface SmokerAgingRate{
		float get(float force);
	}

	public interface I{
		List<AuxSmoker> getSmokerList();
	}
}