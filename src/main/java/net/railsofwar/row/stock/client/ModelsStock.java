package net.railsofwar.row.stock.client;

import net.minecraft.client.renderer.block.model.IBakedModel;

import static net.railsofwar.row.common.client.util.UtilModels.bake;
import static net.railsofwar.row.common.client.util.UtilModels.loadModel;
import static net.railsofwar.row.track.client.ModelsTrack.TLPixelOpacity100;

public class ModelsStock{
	public static IBakedModel wheelset12, wheelset10, couplerFree, couplerActive, couplerFreePlain, couplerActivePlain,
            couplerBase, couplerBuffer, couplerBeam, couplerHook, couplerEye, couplerLink, couplerLinkSide,
            couplerLNPLink;

	public static IBakedModel KofBody, KofReverse, KofRegulator, KofBrake, KofHorn, KofLightsOff, KofLightsOn;
	public static IBakedModel shayBody, shayTruck, shayWheelset, shayCrankshaft, shayConrod, shayPiston,
			shayJoint, shayShaftRear, shayShaftFront, shaySleeveRear, shaySleeveFront, shaySquareRear, shaySquareFront,
			shayRevEccentric1, shayRevEccentric2, shayRevEccentric3, shayRevExpo,
			shayRevRod1, shayRevRod2, shayRevShaft, shayRevSlider1, shayRevSlider2,
			shayArrows, shayRegA, shayRegB, shayRegC, shayRevLever, shayRevStand, shayRevLink, shayBrakeLoco, shayBrakeTrain;
	public static IBakedModel pakisbaruBody, pakisbaruTruck, pakisbaruPipeBody, pakisbaruPipeTruck, pakisbaruWheelset;
	public static IBakedModel fowlerBody, fowlerWheelset, fowlerWheelsetDriving, fowlerPiston, fowlerConrod, fowlerSiderod, fowlerLinkEcc,
			fowlerLinkLiftRight, fowlerLinkLiftLeft, fowlerLinkExpansion, fowlerValveRight, fowlerValveLeft,
			fowlerRevLever, fowlerRevLink, fowlerRevHandle, fowlerRegHandle, fowlerRegLink, fowlerWhistle;
	public static IBakedModel upnorBody, upnorWheelset, upnorRegulator, upnorReverse, upnorHandbrake;

	public static IBakedModel ovBody, ovWheelset124, getOvWheelset3, ovCylinders, ovPistonLeft, ovPistonRight, ovConrodLeft, ovConrodRight,
			ovSiderodLeft, ovSiderodRight, ovLinkExpansion, ovLinkEccentric, ovRevLever, ovLinkLiftLeft, ovLinkLiftRight, ovLinkRadius,
			ovLinkCombo, ovLinkUnion;
	public static IBakedModel minelokBody, minelokWheelset, minelokReverse, minelokRegulator, minelokBrake;
	public static IBakedModel flatbedBody, flatbedDoorsClosed, flatbedDoorsOpened, III2L8Body;
	public static IBakedModel guterwagenRegularBody, guterwagenBremsBody, guterwagenBremserhausBody;
	public static IBakedModel guterwagenBrakeHandleBrems, guterwagenBrakeHookBrems, guterwagenBrakeLinkStrap;
	public static IBakedModel guterwagenBrakeHandleBremserhaus, guterwagenBrakeHookBremserhaus;
	public static IBakedModel III2L8Door, III2L8FenceLeft, III2L8FenceRight, III2L8BrakeHook;
	public static IBakedModel spinecarBody, spinecarLogs, spinecarTruck, spinecarBrakeHandle;
	public static IBakedModel minecartFrame, minecartBody, minecartWheelset;

	public static IBakedModel personenwagenBody, feldbahnwagenBody, platformwagenBody,
			unterwagenFrame, unterwagenWheelset,
			brigadetenderBody, brigadetenderTruck, brigadetenderWheelset,
			brigadelokBody, brigadelokWheelset1, brigadelokWheelset2, brigadelokWheelset3, brigadelokWheelset4;

	public static IBakedModel boxcarBody1, boxcarBody2;

	public static IBakedModel axes;

	public static final String
			txWheelset12 = "row:stock/kof/wheelset_12",
			txWheelset10 = "row:stock/spinecar/wheelset_10",
			txBogie = "row:stock/spinecar/bogie",
			txCoupler = "row:stock/coupler",
            txCouplerLNP = "row:stock/coupler_lnp",
			txLights = "row:stock/kof/lights",
			txKof = "row:stock/kof/body",
			txFowler = "row:stock/fowler/body",
			txUpnor = "row:stock/upnor/body",
			txShay = "row:stock/shay/body",
			txOv = "row:stock/ov/loco_ov_frame",
			txOvWheelset = "row:stock/ov/loco_ov_wheelset",
			txMinelok = "row:stock/minelok/body",
			txFlatbed = "row:stock/flatbed/body",
			txGuterwagen = "row:stock/guterwagen/body",
			txIII2L8 = "row:stock/iii2l8/body",
			txSpinecar = "row:stock/spinecar/body",
			txSpinecarLogs = "row:stock/spinecar/logs",
			txMinecart = "row:stock/minecart/body",
			txMinecartWheelset = "row:stock/minecart/wheelset",
			txPersonenwagen = "row:stock/personenwagen/body",
			txFeldbahnwagen = "row:stock/feldbahnwagen/body",
			txPlatformwagen = "row:stock/platformwagen/body",
			txBrigadetender = "row:stock/brigadetender/body",
			txBrigadelok = "row:stock/brigadelok/body",
			txUnterwagen = "row:stock/unterwagen/frame",
			txBoxcar1 = "row:stock/boxcar/body_1",
			txBoxcar2 = "row:stock/boxcar/body_2";

	public static void onBake(){
		wheelset12 = bake(loadModel("row:stock/kof/wheelset_12.obj", txWheelset12));
		wheelset10 = bake(loadModel("row:stock/spinecar/wheelset_10.obj", txWheelset10));
		couplerFree = bake(loadModel("row:stock/coupler/coupler_free.obj", txCoupler));
		couplerActive = bake(loadModel("row:stock/coupler/coupler_active.obj", txCoupler));
		couplerFreePlain = bake(loadModel("row:stock/coupler/coupler_free.obj", TLPixelOpacity100));
		couplerActivePlain = bake(loadModel("row:stock/coupler/coupler_active.obj", TLPixelOpacity100));
		couplerBase = bake(loadModel("row:stock/coupler/base.obj", txCoupler));
		couplerBuffer = bake(loadModel("row:stock/coupler/buffer.obj", txCoupler));
		couplerBeam = bake(loadModel("row:stock/coupler/beam.obj", txCoupler));
		couplerHook = bake(loadModel("row:stock/coupler/hook.obj", txCoupler));
		couplerEye = bake(loadModel("row:stock/coupler/eye.obj", txCoupler));
		couplerLink = bake(loadModel("row:stock/coupler/link_middle.obj", txCoupler));
		couplerLinkSide = bake(loadModel("row:stock/coupler/link_side.obj", txCoupler));
        couplerLNPLink = bake(loadModel("row:stock/coupler/lnp_link.obj", txCouplerLNP));
		axes = bake(loadModel("row:stock/axes.obj", TLPixelOpacity100));

		KofBody = bake(loadModel("row:stock/kof/body.obj", txKof));
		KofReverse = bake(loadModel("row:stock/kof/reverse.obj", txKof));
		KofRegulator = bake(loadModel("row:stock/kof/regulator.obj", txKof));
		KofBrake = bake(loadModel("row:stock/kof/brake.obj", txKof));
		KofHorn = bake(loadModel("row:stock/kof/horn.obj", txKof));
		KofLightsOff = bake(loadModel("row:stock/kof/lights.obj", txKof));
		KofLightsOn = bake(loadModel("row:stock/kof/lights.obj", txLights));

		shayBody = bake(loadModel("row:stock/shay/body.obj", txShay));
		shayTruck = bake(loadModel("row:stock/shay/truck.obj", txShay));
		shayWheelset = bake(loadModel("row:stock/shay/wheelset.obj", txShay));
		shayCrankshaft = bake(loadModel("row:stock/shay/crankshaft.obj", txShay));
		shayConrod = bake(loadModel("row:stock/shay/conrod.obj", txShay));
		shayPiston = bake(loadModel("row:stock/shay/piston.obj", txShay));
		shayJoint = bake(loadModel("row:stock/shay/joint.obj", txShay));
		shayShaftRear = bake(loadModel("row:stock/shay/shaft-rear.obj", txShay));
		shayShaftFront = bake(loadModel("row:stock/shay/shaft-front.obj", txShay));
		shaySleeveRear = bake(loadModel("row:stock/shay/sleeve-rear.obj", txShay));
		shaySleeveFront = bake(loadModel("row:stock/shay/sleeve-front.obj", txShay));
		shaySquareRear = bake(loadModel("row:stock/shay/square-rear.obj", txShay));
		shaySquareFront = bake(loadModel("row:stock/shay/square-front.obj", txShay));
		shayRevEccentric1 = bake(loadModel("row:stock/shay/rev-eccentric-1.obj", txShay));
		shayRevEccentric2 = bake(loadModel("row:stock/shay/rev-eccentric-2.obj", txShay));
		shayRevEccentric3 = bake(loadModel("row:stock/shay/rev-eccentric-3.obj", txShay));
		shayRevExpo = bake(loadModel("row:stock/shay/rev-expo.obj", txShay));
		shayRevRod1 = bake(loadModel("row:stock/shay/rev-rod-1.obj", txShay));
		shayRevRod2 = bake(loadModel("row:stock/shay/rev-rod-2.obj", txShay));
		shayRevShaft = bake(loadModel("row:stock/shay/rev-shaft.obj", txShay));
		shayRevSlider1 = bake(loadModel("row:stock/shay/rev-slider-1.obj", txShay));
		shayRevSlider2 = bake(loadModel("row:stock/shay/rev-slider-2.obj", txShay));

		shayArrows = bake(loadModel("row:stock/shay/cab-arrows.obj", txShay));
		shayRegA = bake(loadModel("row:stock/shay/cab-reg-a.obj", txShay));
		shayRegB = bake(loadModel("row:stock/shay/cab-reg-b.obj", txShay));
		shayRegC = bake(loadModel("row:stock/shay/cab-reg-c.obj", txShay));
		shayRevLever = bake(loadModel("row:stock/shay/cab-rev-lever.obj", txShay));
		shayRevStand = bake(loadModel("row:stock/shay/cab-rev-stand.obj", txShay));
		shayRevLink = bake(loadModel("row:stock/shay/cab-rev-link.obj", txShay));
		shayBrakeLoco = bake(loadModel("row:stock/shay/cab-brake-loco.obj", txShay));
		shayBrakeTrain = bake(loadModel("row:stock/shay/cab-brake-train.obj", txShay));

//		pakisbaruBody = bake(loadModel("row:stock/pakisbaru/pakisbarubody.obj", TLPixelOpacity100));
//		pakisbaruTruck = bake(loadModel("row:stock/pakisbaru/pakisbarutruck.obj", TLPixelOpacity100));
//		pakisbaruPipeBody = bake(loadModel("row:stock/pakisbaru/pakisbarupipebody.obj", TLPixelOpacity100));
//		pakisbaruPipeTruck = bake(loadModel("row:stock/pakisbaru/pakisbarupipetruck.obj", TLPixelOpacity100));
//		pakisbaruWheelset = bake(loadModel("row:stock/kof/wheelset_12.obj", TLPixelOpacity100));

		fowlerBody = bake(loadModel("row:stock/fowler/body.obj", txFowler));
		fowlerWheelset = bake(loadModel("row:stock/fowler/wheelset.obj", txFowler));
		fowlerWheelsetDriving = bake(loadModel("row:stock/fowler/wheelset-driving.obj", txFowler));
		fowlerPiston = bake(loadModel("row:stock/fowler/piston.obj", txFowler));
		fowlerConrod = bake(loadModel("row:stock/fowler/conrod.obj", txFowler));
		fowlerSiderod = bake(loadModel("row:stock/fowler/siderod.obj", txFowler));
		fowlerLinkEcc = bake(loadModel("row:stock/fowler/link-eccentric.obj", txFowler));
		fowlerLinkLiftRight = bake(loadModel("row:stock/fowler/link-lift-right.obj", txFowler));
		fowlerLinkLiftLeft = bake(loadModel("row:stock/fowler/link-lift-left.obj", txFowler));
		fowlerLinkExpansion = bake(loadModel("row:stock/fowler/link-expansion.obj", txFowler));
		fowlerValveRight = bake(loadModel("row:stock/fowler/valve-right.obj", txFowler));
		fowlerValveLeft = bake(loadModel("row:stock/fowler/valve-left.obj", txFowler));
		fowlerRevLever = bake(loadModel("row:stock/fowler/reverse-lever.obj", txFowler));
		fowlerRevLink = bake(loadModel("row:stock/fowler/reverse-link.obj", txFowler));
		fowlerRevHandle = bake(loadModel("row:stock/fowler/reverse-handle.obj", txFowler));
		fowlerRegHandle = bake(loadModel("row:stock/fowler/regulator-handle.obj", txFowler));
		fowlerRegLink = bake(loadModel("row:stock/fowler/regulator-link.obj", txFowler));
		fowlerWhistle = bake(loadModel("row:stock/fowler/whistle-link.obj", txFowler));

		upnorBody = bake(loadModel("row:stock/upnor/body.obj", txUpnor));
		upnorWheelset = bake(loadModel("row:stock/upnor/wheelset.obj", txUpnor));
		upnorRegulator = bake(loadModel("row:stock/upnor/regulator.obj", txUpnor));
		upnorReverse = bake(loadModel("row:stock/upnor/reverse.obj", txUpnor));
		upnorHandbrake = bake(loadModel("row:stock/upnor/handbrake.obj", txUpnor));

//		ovBody = bake(loadModel("row:stock/ov/body.obj", txOv));
//		ovWheelset124 = bake(loadModel("row:stock/ov/wheelset124.obj", txOvWheelset));
//		getOvWheelset3 = bake(loadModel("row:stock/ov/wheelset3.obj", txOvWheelset));
//		ovCylinders = bake(loadModel("row:stock/ov/cylinders.obj", txOv));
//		ovPistonLeft = bake(loadModel("row:stock/ov/piston-left.obj", txOv));
//		ovPistonRight = bake(loadModel("row:stock/ov/piston-right.obj", txOv));
//		ovConrodLeft = bake(loadModel("row:stock/ov/conrod-left.obj", txOv));
//		ovConrodRight = bake(loadModel("row:stock/ov/conrod-right.obj", txOv));
//		ovSiderodLeft = bake(loadModel("row:stock/ov/siderod-left.obj", txOv));
//		ovSiderodRight = bake(loadModel("row:stock/ov/siderod-right.obj", txOv));
//		ovLinkExpansion = bake(loadModel("row:stock/ov/link-expansion.obj", txOv));
//		ovLinkEccentric = bake(loadModel("row:stock/ov/link-eccentric.obj", txOv));
//		ovRevLever = bake(loadModel("row:stock/ov/rev-lever.obj", txOv));
//		ovLinkLiftLeft = bake(loadModel("row:stock/ov/link-lift-left.obj", txOv));
//		ovLinkLiftRight = bake(loadModel("row:stock/ov/link-lift-right.obj", txOv));
//		ovLinkRadius = bake(loadModel("row:stock/ov/link-radius.obj", txOv));
//		ovLinkCombo = bake(loadModel("row:stock/ov/link-combo.obj", txOv));
//		ovLinkUnion = bake(loadModel("row:stock/ov/link-union.obj", txOv));

		minelokBody = bake(loadModel("row:stock/minelok/body.obj", txMinelok));
		minelokReverse = bake(loadModel("row:stock/minelok/reverse.obj", txMinelok));
		minelokRegulator = bake(loadModel("row:stock/minelok/regulator.obj", txMinelok));
		minelokBrake = bake(loadModel("row:stock/minelok/brake.obj", txMinelok));
		minelokWheelset = bake(loadModel("row:stock/minelok/wheelset.obj", txMinecartWheelset));

		flatbedBody = bake(loadModel("row:stock/flatbed/body.obj", ModelsStock.txFlatbed));
		flatbedDoorsClosed = bake(loadModel("row:stock/flatbed/doors_closed.obj", txFlatbed));
		flatbedDoorsOpened = bake(loadModel("row:stock/flatbed/doors_opened.obj", txFlatbed));

		guterwagenRegularBody = bake(loadModel("row:stock/guterwagen/body.obj", ModelsStock.txGuterwagen));
		guterwagenBremsBody = bake(loadModel("row:stock/guterwagen/brems-body.obj", ModelsStock.txGuterwagen));
		guterwagenBremserhausBody = bake(loadModel("row:stock/guterwagen/bremserhaus-body.obj", ModelsStock.txGuterwagen));
		guterwagenBrakeHandleBrems = bake(loadModel("row:stock/guterwagen/brems-brake-handle.obj", ModelsStock.txGuterwagen));
		guterwagenBrakeHookBrems = bake(loadModel("row:stock/guterwagen/brems-brake-hook.obj", ModelsStock.txGuterwagen));
		guterwagenBrakeLinkStrap = bake(loadModel("row:stock/guterwagen/brems-brake-link-strap.obj", ModelsStock.txGuterwagen));
		guterwagenBrakeHandleBremserhaus = bake(loadModel("row:stock/guterwagen/bremserhaus-brake-handle.obj", ModelsStock.txGuterwagen));
		guterwagenBrakeHookBremserhaus = bake(loadModel("row:stock/guterwagen/bremserhaus-brake-hook.obj", ModelsStock.txGuterwagen));

		III2L8Body = bake(loadModel("row:stock/iii2l8/body.obj", txIII2L8));
		III2L8Door = bake(loadModel("row:stock/iii2l8/door.obj", txIII2L8));
		III2L8FenceLeft = bake(loadModel("row:stock/iii2l8/fence_left.obj", txIII2L8));
		III2L8FenceRight = bake(loadModel("row:stock/iii2l8/fence_right.obj", txIII2L8));
		III2L8BrakeHook = bake(loadModel("row:stock/iii2l8/brake_hook.obj", txIII2L8));

		spinecarBody = bake(loadModel("row:stock/spinecar/body.obj", txSpinecar));
		spinecarLogs = bake(loadModel("row:stock/spinecar/logs.obj", txSpinecarLogs));
		spinecarTruck = bake(loadModel("row:stock/spinecar/truck.obj", txBogie));
		spinecarBrakeHandle = bake(loadModel("row:stock/spinecar/brake-handle.obj", txSpinecar));

		minecartFrame = bake(loadModel("row:stock/minecart/frame.obj", txMinecart));
		minecartBody = bake(loadModel("row:stock/minecart/body.obj", txMinecart));
		minecartWheelset = bake(loadModel("row:stock/minecart/wheelset.obj", txMinecartWheelset));

		personenwagenBody = bake(loadModel("row:stock/personenwagen/body.obj", txPersonenwagen));
		feldbahnwagenBody = bake(loadModel("row:stock/feldbahnwagen/body.obj", txFeldbahnwagen));
		platformwagenBody = bake(loadModel("row:stock/platformwagen/body.obj", txPlatformwagen));
		brigadetenderBody = bake(loadModel("row:stock/brigadetender/body.obj", txBrigadetender));
		brigadetenderTruck = bake(loadModel("row:stock/brigadetender/truck.obj", txBrigadetender));
		brigadetenderWheelset = bake(loadModel("row:stock/brigadetender/wheelset.obj", txBrigadetender));
		brigadelokBody = bake(loadModel("row:stock/brigadelok/body.obj", txBrigadelok));
		brigadelokWheelset1 = bake(loadModel("row:stock/brigadelok/wheelset_1.obj", txBrigadelok));
		brigadelokWheelset2 = bake(loadModel("row:stock/brigadelok/wheelset_2.obj", txBrigadelok));
		brigadelokWheelset3 = bake(loadModel("row:stock/brigadelok/wheelset_3.obj", txBrigadelok));
		brigadelokWheelset4 = bake(loadModel("row:stock/brigadelok/wheelset_4.obj", txBrigadelok));


		unterwagenFrame = bake(loadModel("row:stock/unterwagen/frame.obj", txUnterwagen));
		unterwagenWheelset = bake(loadModel("row:stock/unterwagen/wheelset.obj", txUnterwagen));

		boxcarBody1 = bake(loadModel("row:stock/boxcar/body_1.obj", txBoxcar1));
		boxcarBody2 = bake(loadModel("row:stock/boxcar/body_2.obj", txBoxcar2));
	}
}
