package net.railsofwar.row.track.client;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModel;

import static net.railsofwar.row.common.client.util.UtilModels.bake;
import static net.railsofwar.row.common.client.util.UtilModels.loadModel;

public class ModelsTrack{
	public static IModel rail1vxLeft, rail1vxRight, rail2vxLeft, rail2vxRight, rail4vxLeft, rail4vxRight,
			rail8vxLeft, rail8vxRight, rail16vxLeft, rail16vxRight, railButt;
	public static IModel rail750SwitchCounterLeft, rail750SwitchCounterRight, rail750SwitchCounterInLeft, rail750SwitchCounterInRight;
	public static IModel rail750SwitchFrogLeft, rail750SwitchFrogRight, rail750SwitchPlateLeft, rail750SwitchPlateRight;
	public static IModel rail750SwitchFrogWye, rail750SwitchPlateWye;
	public static IBakedModel rail750SwitchBlade_wr, rail750SwitchBlade_wl;
	public static IBakedModel rail750SwitchBlade_sl, rail750SwitchBlade_sr, rail750SwitchBlade_cl, rail750SwitchBlade_cr;
	public static IBakedModel rail750SwitchFiller_l, rail750SwitchFiller_r;
	public static IModel sleeper20vx, sleeper22vx, sleeper24vx, sleeper26vx, sleeper28vx, sleeper30vx, sleeper32vx, sleeper34vx, sleeper36vx,
			sleeper38vx, sleeper40vx, sleeper42vx, sleeper44vx, sleeper46vx, sleeper48vx, sleeper64vx;
	public static IModel diamondStraight, diamondSharpRight, diamondSharpLeft, diamondDiagonal;
	public static IModel spikes, spike, markupBoard, trackGag, theodolite, trackMarker;
	public static IBakedModel pointerBase, pointerLamp, pointerLever, pointerFork, pointerLink, pointerLinkBar, pointerSleeperLong, pointerSleeperShort;
	public static IModel ttBase, ttRailsFixed;
	public static IBakedModel ttPlate, ttRails, ttLock;

	public static final String TLTrack = "row:block/blockTrack750mm";
	public static final String TLTurntable = "row:block/turntable_mini";
	public static final String TLTrackDamageSprite = "row:block/blocktrackdamagesprite";
	public static final String TLPointer = "row:block/pointer";
	public static final String TLPixelOpacity100 = "row:block/pixel_opaque";
	public static final String TLPixelOpacity50 = "row:block/pixel_transparent";
	public static final String TLDummy = "row:dummy16";

	public static void init(){
		trackMarker = loadModel(new ResourceLocation("row:block/track/750-marker.obj"), TLTrack);

		rail1vxLeft = loadModel(new ResourceLocation("row:block/track/750-rail-regular-shell-1vx-left.obj"), TLTrack);
		rail1vxRight = loadModel(new ResourceLocation("row:block/track/750-rail-regular-shell-1vx-right.obj"), TLTrack);
		rail2vxLeft = loadModel(new ResourceLocation("row:block/track/750-rail-regular-shell-2vx-left.obj"), TLTrack);
		rail2vxRight = loadModel(new ResourceLocation("row:block/track/750-rail-regular-shell-2vx-right.obj"), TLTrack);
		rail4vxLeft = loadModel(new ResourceLocation("row:block/track/750-rail-regular-shell-4vx-left.obj"), TLTrack);
		rail4vxRight = loadModel(new ResourceLocation("row:block/track/750-rail-regular-shell-4vx-right.obj"), TLTrack);
		rail8vxLeft = loadModel(new ResourceLocation("row:block/track/750-rail-regular-shell-8vx-left.obj"), TLTrack);
		rail8vxRight = loadModel(new ResourceLocation("row:block/track/750-rail-regular-shell-8vx-right.obj"), TLTrack);
		rail16vxLeft = loadModel(new ResourceLocation("row:block/track/750-rail-regular-shell-16vx-left.obj"), TLTrack);
		rail16vxRight = loadModel(new ResourceLocation("row:block/track/750-rail-regular-shell-16vx-right.obj"), TLTrack);
		railButt = loadModel(new ResourceLocation("row:block/track/750-rail-regular-butt.obj"), TLTrack);

		rail750SwitchCounterLeft = loadModel(new ResourceLocation("row:block/track/switch/counter-l.obj"), TLTrack);
		rail750SwitchCounterRight = loadModel(new ResourceLocation("row:block/track/switch/counter-r.obj"), TLTrack);
		rail750SwitchCounterInLeft = loadModel(new ResourceLocation("row:block/track/switch/counter-in-l.obj"), TLTrack);
		rail750SwitchCounterInRight = loadModel(new ResourceLocation("row:block/track/switch/counter-in-r.obj"), TLTrack);
		rail750SwitchFrogLeft = loadModel(new ResourceLocation("row:block/track/switch/frog-l.obj"), TLTrack);
		rail750SwitchFrogRight = loadModel(new ResourceLocation("row:block/track/switch/frog-r.obj"), TLTrack);
		rail750SwitchPlateLeft = loadModel(new ResourceLocation("row:block/track/switch/plate-l.obj"), TLTrack);
		rail750SwitchPlateRight = loadModel(new ResourceLocation("row:block/track/switch/plate-r.obj"), TLTrack);

		rail750SwitchFrogWye = loadModel(new ResourceLocation("row:block/track/switch/frog-w.obj"), TLTrack);
		rail750SwitchPlateWye = loadModel(new ResourceLocation("row:block/track/switch/plate-w.obj"), TLTrack);

		sleeper20vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-20vx.obj"), TLTrack);
		sleeper22vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-22vx.obj"), TLTrack);
		sleeper24vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-24vx.obj"), TLTrack);
		sleeper26vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-26vx.obj"), TLTrack);
		sleeper28vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-28vx.obj"), TLTrack);
		sleeper30vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-30vx.obj"), TLTrack);
		sleeper32vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-32vx.obj"), TLTrack);
		sleeper34vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-34vx.obj"), TLTrack);
		sleeper36vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-36vx.obj"), TLTrack);
		sleeper38vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-38vx.obj"), TLTrack);
		sleeper40vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-40vx.obj"), TLTrack);
		sleeper42vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-42vx.obj"), TLTrack);
		sleeper44vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-44vx.obj"), TLTrack);
		sleeper46vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-46vx.obj"), TLTrack);
		sleeper48vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-48vx.obj"), TLTrack);
		sleeper64vx = loadModel(new ResourceLocation("row:block/track/750-sleeper-64vx.obj"), TLTrack);

		diamondStraight = loadModel(new ResourceLocation("row:block/track/750-diamond-straight.obj"), TLTrack);
		diamondDiagonal = loadModel(new ResourceLocation("row:block/track/750-diamond-diagonal.obj"), TLTrack);
		diamondSharpRight = loadModel(new ResourceLocation("row:block/track/750-diamond-sharp-right.obj"), TLTrack);
		diamondSharpLeft = loadModel(new ResourceLocation("row:block/track/750-diamond-sharp-left.obj"), TLTrack);

		spikes = loadModel(new ResourceLocation("row:block/track/750-spikes.obj"), TLTrack);
		spike = loadModel(new ResourceLocation("row:block/track/750-spike.obj"), TLTrack);
		markupBoard = loadModel(new ResourceLocation("row:block/markup_board.obj"), TLTrack);
		trackGag = loadModel(new ResourceLocation("row:block/track_gag.obj"), TLPixelOpacity50);
		theodolite = loadModel(new ResourceLocation("row:block/theodolite.obj"), TLPixelOpacity100);

		ttBase = loadModel(new ResourceLocation("row:block/track/turntable/mini/base.obj"), TLTurntable);
		ttRailsFixed = loadModel(new ResourceLocation("row:block/track/turntable/mini/rails_fixed.obj"), TLTrack);
	}

	public static void onBake(){
		rail750SwitchBlade_sl = bake(loadModel("row:block/track/switch/blade-sl.obj", TLTrack));
		rail750SwitchBlade_sr = bake(loadModel("row:block/track/switch/blade-sr.obj", TLTrack));
		rail750SwitchBlade_cl = bake(loadModel("row:block/track/switch/blade-cl.obj", TLTrack));
		rail750SwitchBlade_cr = bake(loadModel("row:block/track/switch/blade-cr.obj", TLTrack));
		rail750SwitchFiller_l = bake(loadModel("row:block/track/switch/filler-8-l.obj", TLTrack));
		rail750SwitchFiller_r = bake(loadModel("row:block/track/switch/filler-8-r.obj", TLTrack));

		rail750SwitchBlade_wl = bake(loadModel("row:block/track/switch/blade-wl.obj", TLTrack));
		rail750SwitchBlade_wr = bake(loadModel("row:block/track/switch/blade-wr.obj", TLTrack));

		pointerBase = bake(loadModel("row:block/pointer_base.obj", TLPointer));
		pointerLamp = bake(loadModel("row:block/pointer_lamp.obj", TLPointer));
		pointerLever = bake(loadModel("row:block/pointer_lever.obj", TLPointer));
		pointerFork = bake(loadModel("row:block/pointer_fork.obj", TLPointer));
		pointerLink = bake(loadModel("row:block/pointer_link.obj", TLPointer));
		pointerLinkBar = bake(loadModel("row:block/pointer_link_bar.obj", TLTrack));
		pointerSleeperLong = bake(loadModel("row:block/pointer_sleeper_long.obj", TLTrack));
		pointerSleeperShort = bake(loadModel("row:block/pointer_sleeper_short.obj", TLTrack));

		ttPlate = bake(loadModel("row:block/track/turntable/mini/plate.obj", TLTurntable));
		ttRails = bake(loadModel("row:block/track/turntable/mini/rails.obj", TLTrack));
		ttLock = bake(loadModel("row:block/track/turntable/mini/lock.obj", TLTurntable));
	}
}
