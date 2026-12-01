package net.railsofwar.row.track.util;

import net.minecraft.util.math.BlockPos;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.track.enumeration.EnumDiagonal;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.tileentity.TileTrackSWNE;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

import static net.railsofwar.row.common.math.RotationHelper.rotateByDir;

public class TrackModelPart {
    private List<Pair<PieceProperty, Integer>> sleepers = new ArrayList<>();
    private ArrayList<PieceProperty> railsLeft = new ArrayList<>();
    private ArrayList<PieceProperty> railsRight = new ArrayList<>();
    public EnumDirectionSWNE direction = EnumDirectionSWNE.SOUTH;
//    public float spacer;

    public TrackModelPart(TileTrackSWNE track, BlockPos pos) {
        this(track.railway, track.shape, track.scalarA, track.scalarB, track.mirrored, track.getPos(), track.direction, pos);
    }


    public TrackModelPart(EnumRailway railway, EnumTrackShape shape, int scalarA, int scalarB, boolean mirrored,
                          BlockPos origin, EnumDirectionSWNE dir, BlockPos pos) {
        this.direction = dir;
        List<Pair<PieceProperty, Integer>> sleepersAll = UtilTrackGeometry.getSleepers(railway, shape, scalarA, scalarB, mirrored, UtilTrackGeometry.getGenerator(origin));
        Pair<List<PieceProperty>, List<PieceProperty>> railsAll = UtilTrackGeometry.getRails(railway, shape, scalarA, scalarB, mirrored);
        float offsetX = pos.getX() - origin.getX();
        float offsetZ = pos.getZ() - origin.getZ();
//        float[] rotatedOffset = rotateByDir(offsetX, offsetZ, dir);
        float[] rotatedOffset = {offsetX, offsetZ};
//        if(shape == EnumTrackShape.CIRCULAR || shape == EnumTrackShape.SWITCH_CIRCULAR || shape == EnumTrackShape.SWITCH_WYE)
//            spacer = UtilTrackGeometry.getCircularGap(scalarA+0.5F, EnumDiagonal.byOrdinal(scalarB).getRadian());
//        else spacer = 0F;
        if (sleepersAll != null) {
            for (Pair<PieceProperty, Integer> p : sleepersAll) {
                PieceProperty pp = p.getLeft();
                float[] rotatedCoords = rotateByDir(p.getLeft().getPX(), p.getLeft().getPZ(), dir);
                float x = origin.getX() + 8f / 16 + rotatedCoords[0];
                float z = origin.getZ() + 8f / 16 + rotatedCoords[1];
                if (Math.floor(x) == pos.getX() && Math.floor(z) == pos.getZ()) {
                    sleepers.add(Pair.of(PieceProperty.byPosAndAngles(
                            rotatedCoords[0] - offsetX, pp.getPY(), rotatedCoords[1] - offsetZ,
                            dir.getAzimuth() + pp.getAzimuth(), pp.getPitch(), pp.getRoll()), p.getRight()));

                }
            }
        }
        if (railsAll != null) {
            for(int i = 0; i < railsAll.getLeft().size()-1; i++){
                PieceProperty p = railsAll.getLeft().get(i);
                float[] rotatedCoords = rotateByDir(p.getPX(), p.getPZ(), dir);
                float x = origin.getX() + 8f / 16 + rotatedCoords[0];
                float z = origin.getZ() + 8f / 16 + rotatedCoords[1];
                if (Math.abs(Math.floor(x) - pos.getX()) <= 1 && Math.abs(Math.floor(z) - pos.getZ()) <= 1) {
                    railsLeft.add(PieceProperty.byPosAndAngles(
                            x - (pos.getX() + 0.5f), p.getPY(), z - (pos.getZ() + 0.5f),
                            dir.getAzimuth() + p.getAzimuth(), p.getPitch(), p.getRoll()));
                }
            }
            for(int i = 0; i < railsAll.getRight().size()-1; i++){
                PieceProperty p = railsAll.getRight().get(i);
                float[] rotatedCoords = rotateByDir(p.getPX(), p.getPZ(), dir);
                float x = origin.getX() + 8f / 16 + rotatedCoords[0];
                float z = origin.getZ() + 8f / 16 + rotatedCoords[1];
                if (Math.abs(Math.floor(x) - pos.getX()) <= 1 && Math.abs(Math.floor(z) - pos.getZ()) <= 1) {
                    railsRight.add(PieceProperty.byPosAndAngles(
                            x - (pos.getX() + 0.5f), p.getPY(), z - (pos.getZ() + 0.5f),
                            dir.getAzimuth() + p.getAzimuth(), p.getPitch(), p.getRoll()));
                }
            }
        }
    }

    public List<Pair<PieceProperty, Integer>> getSleepers() {
        return sleepers;
    }

    public ArrayList<PieceProperty> getRailsLeft() {
        return railsLeft;
    }

    public ArrayList<PieceProperty> getRailsRight() {
        return railsRight;
    }
}
