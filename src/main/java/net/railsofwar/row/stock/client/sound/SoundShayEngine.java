package net.railsofwar.row.stock.client.sound;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.stock.fleet.loco.LocoShay;

import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.getSoundEvent;

@SideOnly(Side.CLIENT)
public class SoundShayEngine extends MovingSound{
	public static final SoundEvent shay_loop_030 = getSoundEvent("row:shay_loop_030");
	public static final SoundEvent shay_loop_035 = getSoundEvent("row:shay_loop_035");
	public static final SoundEvent shay_loop_040 = getSoundEvent("row:shay_loop_040");
	public static final SoundEvent shay_loop_050 = getSoundEvent("row:shay_loop_050");
	public static final SoundEvent shay_loop_060 = getSoundEvent("row:shay_loop_060");
	public static final SoundEvent shay_loop_075 = getSoundEvent("row:shay_loop_075");
	public static final SoundEvent shay_loop_090 = getSoundEvent("row:shay_loop_090");
	public static final SoundEvent shay_loop_105 = getSoundEvent("row:shay_loop_105");
	public static final SoundEvent shay_loop_125 = getSoundEvent("row:shay_loop_125");
	public static final SoundEvent shay_loop_150 = getSoundEvent("row:shay_loop_150");
	public static final SoundEvent shay_loop_175 = getSoundEvent("row:shay_loop_175");
	public static final SoundEvent shay_loop_105b = getSoundEvent("row:shay_loop_105b");
	public static final SoundEvent shay_loop_125b = getSoundEvent("row:shay_loop_125b");
	public static final SoundEvent shay_loop_150b = getSoundEvent("row:shay_loop_150b");
	public static final SoundEvent shay_loop_175b = getSoundEvent("row:shay_loop_175b");
	public static final SoundEvent shay_loop_200b = getSoundEvent("row:shay_loop_200b");
	public static final SoundEvent shay_loop_250b = getSoundEvent("row:shay_loop_250b");
	public static final SoundEvent shay_loop_300b = getSoundEvent("row:shay_loop_300b");
	private LocoShay loco;
	private float volumeTarget;
	private float pitchTarget;

	public SoundShayEngine(LocoShay loco, SoundEvent e){
		super(e, SoundCategory.NEUTRAL);
		this.loco = loco;
		volume = volumeTarget = 0.001f;
		pitch = pitchTarget = 1.0f;
		repeat = true;
		repeatDelay = 0;
	}

	@Override
	public void update(){
		if(loco.isDead)
			donePlaying = true;
		else{
			xPosF = (float)loco.posX;
			yPosF = (float)loco.posY;
			zPosF = (float)loco.posZ;
			float dv = 0.06f;
			float dp = 0.03f;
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
}
