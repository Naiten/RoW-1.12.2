package net.railsofwar.row.stock.client.sound;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.railsofwar.row.stock.core.RollingStock;

import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.getSoundEvent;

public class SoundSteamEngine extends MovingSound{
	public static final SoundEvent loop_50 = getSoundEvent("row:puff_50rpm");
	public static final SoundEvent loop_100 = getSoundEvent("row:puff_100rpm");
	private RollingStock stock;
	private float volumeTarget;
	private float pitchTarget;

	public SoundSteamEngine(RollingStock stock, SoundEvent e){
		super(e, SoundCategory.NEUTRAL);
		this.stock = stock;
		volume = volumeTarget = 0.001f;
		pitch = pitchTarget = 1.0f;
		repeat = true;
		repeatDelay = 5;
	}

	@Override
	public void update(){
		if(stock.isDead)
			donePlaying = true;
		else{
			xPosF = (float)stock.posX;
			yPosF = (float)stock.posY;
			zPosF = (float)stock.posZ;
			float dv = 0.01f;
			float dp = 0.001f;
			if(volume < volumeTarget - 2*dv) volume += dv;
			else if(volume > volumeTarget + 2*dv) volume -= dv;
			else volume = volumeTarget;
			if(pitch < pitchTarget - 2*dp) pitch += dp;
			else if(pitch > pitchTarget + 2*dp) pitch -= dp;
			else pitch = pitchTarget;
		}
	}

	public void silence(){
		set(0.001f, 1f);
	}

	public void silenceTarget(){
		volumeTarget = 0.001f;
	}

	public void setTarget(float v, float p){
		volumeTarget = v;
		pitchTarget = p;
	}

	public void set(float v, float p){
		volume = v;
		pitch = p;
	}

	public void set(float v, float p, int d){
		volume = v;
		pitch = p;
		repeatDelay = d;
	}
}
