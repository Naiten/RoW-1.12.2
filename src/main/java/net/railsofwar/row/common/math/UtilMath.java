package net.railsofwar.row.common.math;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.railsofwar.row.common.math.rota.RotaVec;

import javax.vecmath.Vector3f;

public class UtilMath {

    public static AxisAlignedBB getAABB(RotaVec o, double r){
        return new AxisAlignedBB(
                o.getX() - r,
                o.getY() - r,
                o.getZ() - r,
                o.getX() + r,
                o.getY() + r,
                o.getZ() + r);
    }

    public static AxisAlignedBB getAABB(RotaVec o, double offX, double offY, double offZ, double r){
        return new AxisAlignedBB(
                o.getX() + offX - r,
                o.getY() + offY - r,
                o.getZ() + offZ - r,
                o.getX() + offX + r,
                o.getY() + offY + r,
                o.getZ() + offZ + r);
    }

    public static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }

    public static <N extends Number> double hyp(N x, N y, N z) {
        return Math.sqrt(Math.pow(x.doubleValue(), 2) + Math.pow(y.doubleValue(), 2) + Math.pow(z.doubleValue(), 2));
    }

    public static <N extends Number> float sqrt(N subradical) {
        return (float) Math.sqrt(subradical.floatValue());
    }

    public static float sqr(float base) {
        return base * base;
    }

    public static float dist(Vector3f a, Vector3f b) {
        return sqrt(sqr(a.x - b.x) + sqr(a.y - b.y) + sqr(a.z - b.z));
    }

    public static float dist(RotaVec a, RotaVec b) {
        return sqrt(sqr(a.getX() - b.getX()) + sqr(a.getY() - b.getY()) + sqr(a.getZ() - b.getZ()));
    }

    public static double dist(double px, double py, double pz, Vec3d o, Vec3d d) {
        Vec3d m01 = new Vec3d(px - o.x, py - o.y, pz - o.z);
        Vec3d cross = m01.crossProduct(d);
        return cross.lengthVector() / d.lengthVector();
    }

    public static double getProjT(double px, double py, double pz, Vec3d o, Vec3d d) {
        double dis = -d.x * o.x - d.y * o.y - d.z * o.z;
        return (-dis - d.x * px - d.y * py - d.z * pz) / (d.x * d.x + d.y * d.y + d.z * d.z);
    }

    public static double getProjX(double t, Vec3d o, Vec3d d) {
        return o.x - d.x * t;
    }

    public static double getProjY(double t, Vec3d o, Vec3d d) {
        return o.y - d.y * t;
    }

    public static double getProjZ(double t, Vec3d o, Vec3d d) {
        return o.z - d.z * t;
    }

    public static boolean isInVec(Vec3d p, Vec3d o, Vec3d e) {
        double t = o.distanceTo(p) / o.distanceTo(e);
        return t >= 0 && t <= 1;
    }

    /* Conversion */
    public static <N extends Number> float toRadians(N degree) {
        return degree.floatValue() * (float) Math.PI / 180f;
    }

    public static <N extends Number> float toDegrees(N radian) {
        return radian.floatValue() * 180f / (float) Math.PI;
    }

    public static <N extends Number> float toRevolutions(N radian) {
        return 0.5f * radian.floatValue() / (float) Math.PI;
    }

    /* sin */
    public static <N extends Number> float sin(N radian) {
        return (float) Math.sin(radian.floatValue());
    }

    public static <N extends Number> float sind(N degree) {
        return (float) Math.sin(toRadians(degree.floatValue()));
    }

    /* cos */
    public static <N extends Number> float cos(N radian) {
        return (float) Math.cos(radian.floatValue());
    }

    public static <N extends Number> float cosd(N degree) {
        return (float) Math.cos(toRadians(degree.floatValue()));
    }

    /* tan */
    public static <N extends Number> float tan(N radian) {
        return (float) Math.tan(radian.floatValue());
    }

    public static <N extends Number> float tand(N degree) {
        return (float) Math.tan(toRadians(degree.floatValue()));
    }

    /* Interpolate */
    public static float inp(float f1, float f0, float partial) {
        return f0 + (f1 - f0) * partial;
    }

    public static float inpDeg(float f1, float f0, float partial) {
        return f0 + MathHelper.wrapDegrees(f1 - f0) * partial;
    }

    /* Interpolate entity */
    public static float inpEX(Entity e, float partial) {
        return inp((float) e.posX, (float) e.prevPosX, partial);
    }

    public static float inpEY(Entity e, float partial) {
        return inp((float) e.posY, (float) e.prevPosY, partial);
    }

    public static float inpEZ(Entity e, float partial) {
        return inp((float) e.posZ, (float) e.prevPosZ, partial);
    }
}
