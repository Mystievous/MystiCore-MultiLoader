package com.starseekstudios.mysticore.util;

/**
 * Stores a vector in 3d space.
 */
public record Vector3(double x, double y, double z) {

    public static final Vector3 ZERO = new Vector3(0, 0, 0);

    // TODO: More math functions, move distance from LocationWrapper to here

}
