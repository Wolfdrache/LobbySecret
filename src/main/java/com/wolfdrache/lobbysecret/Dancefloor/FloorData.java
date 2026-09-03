package com.wolfdrache.lobbysecret.Dancefloor;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.Location;

public class FloorData {

    public static class FloorArea {
        public final Location cornerMax;
        public final Location cornerMin;
        public final Location center;

        public FloorArea(Location corner1, Location corner2) {
            this.cornerMax = new Location(
                corner1.getWorld(),
                Math.max(corner1.getX(), corner2.getX()),
                Math.max(corner1.getY(), corner2.getY()),
                Math.max(corner1.getZ(), corner2.getZ())
            );

            this.cornerMin = new Location(
                corner1.getWorld(),
                Math.min(corner1.getX(), corner2.getX()),
                Math.min(corner1.getY(), corner2.getY()),
                Math.min(corner1.getZ(), corner2.getZ())
            );

            this.center = new Location(
                corner1.getWorld(),
                (cornerMin.getX() + cornerMax.getX()) / 2,
                (cornerMin.getY() + cornerMax.getY()) / 2,
                (cornerMin.getZ() + cornerMax.getZ()) / 2
            ).toBlockLocation();
        }

        public boolean isInside(Location location) {
            if (location.getWorld() == null
                    || cornerMin.getWorld() == null
                    || !location.getWorld().equals(cornerMin.getWorld())) {
                return false;
            }

            double x = location.getX();
            double y = location.getY();
            double z = location.getZ();

            return x >= cornerMin.getX() && x <= cornerMax.getX()
                && y >= cornerMin.getY() && y <= cornerMax.getY()
                && z >= cornerMin.getZ() && z <= cornerMax.getZ();
        }
    }

    public final FloorArea area;
    public final FloorArea detectionArea;

    /**
     * Last animation played on this floor.
     * Used to prevent the same animation from playing twice in a row.
     */
    public FloorMode lastFloorMode;

    /**
     * Currently active lamps.
     */
    public final Set<Location> activeLamps = new HashSet<>();

    /**
     * Cached locations of all lamps belonging to this floor.
     *
     * This prevents us from creating thousands of Location objects
     * every animation frame.
     */
    public final Set<Location> floorLocations = new HashSet<>();

    public FloorData(FloorArea area, FloorArea detectionArea) {
        this.area = area;
        this.detectionArea = detectionArea;
    }
}