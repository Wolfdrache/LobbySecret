package com.wolfdrache.lobbysecret.Dancefloor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Lightable;
import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.LobbySecret;

public class FloorManager {

    private final FloorTimer floorTimer;

    public final Set<FloorData> floors = new HashSet<>();

    /**
     * Animations that can be selected.
     */
    private final Set<FloorMode> floorModes = new HashSet<>();

    public FloorManager() {
        this.floorTimer = new FloorTimer(this);

        /*
         * Add all available animations.
         */
        for (FloorMode mode : FloorMode.values()) {
            floorModes.add(mode);
        }
    }

    // =========================================================
    // FLOOR MANAGEMENT
    // =========================================================

    public void addFloor(FloorData floorData) {
        if (floorData == null) {
            return;
        }

        floors.add(floorData);

        /*
         * Build the lamp cache once.
         */
        cacheFloorLocations(floorData);

        /*
         * Make sure the floor starts turned off.
         */
        resetFloor(floorData);
    }

    public void removeFloor(FloorData floorData) {
        if (floorData == null) {
            return;
        }

        floorTimer.stopFloorDetection(floorData);
        resetFloor(floorData);

        floors.remove(floorData);
    }

    public Set<FloorData> getFloors() {
        return floors;
    }

    // =========================================================
    // FLOOR LOCATION CACHE
    // =========================================================

    /**
     * Finds all redstone lamps belonging to this floor and caches them.
     *
     * This should only need to run when the floor is created/reloaded.
     */
    public void cacheFloorLocations(FloorData data) {
        data.floorLocations.clear();

        int minX = data.area.cornerMin.getBlockX();
        int maxX = data.area.cornerMax.getBlockX();

        int minY = data.area.cornerMin.getBlockY();
        int maxY = data.area.cornerMax.getBlockY();

        int minZ = data.area.cornerMin.getBlockZ();
        int maxZ = data.area.cornerMax.getBlockZ();

        World world = data.area.cornerMin.getWorld();

        if (world == null) {
            return;
        }

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {

                    Block block = world.getBlockAt(x, y, z);

                    if (block.getType() == Material.REDSTONE_LAMP) {
                        data.floorLocations.add(
                            block.getLocation()
                        );
                    }
                }
            }
        }
    }

    public Set<Location> getFloorLocations(FloorData data) {
        return data.floorLocations;
    }

    // =========================================================
    // PLAYER DETECTION
    // =========================================================

    public boolean isPlayerInDetection(FloorData data) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (data.detectionArea.isInside(player.getLocation())) {
                return true;
            }
        }

        return false;
    }

    // =========================================================
    // RANDOM MODE SELECTION
    // =========================================================

    /**
     * Selects a random animation using its weight.
     *
     * The previous animation is excluded, so the same animation
     * can never play twice in a row.
     */
    public FloorMode getRandomFloorMode(FloorData data) {

        if (floorModes.isEmpty()) {
            return null;
        }

        /*
         * If there is only one available animation, we have no
         * alternative and have to use it.
         */
        if (floorModes.size() == 1) {
            FloorMode mode = floorModes.iterator().next();
            data.lastFloorMode = mode;
            return mode;
        }

        int totalWeight = 0;

        for (FloorMode mode : floorModes) {

            if (mode == data.lastFloorMode) {
                continue;
            }

            totalWeight += mode.getWeight();
        }

        if (totalWeight <= 0) {
            return null;
        }

        int random = ThreadLocalRandom.current()
            .nextInt(totalWeight);

        for (FloorMode mode : floorModes) {

            if (mode == data.lastFloorMode) {
                continue;
            }

            random -= mode.getWeight();

            if (random < 0) {
                data.lastFloorMode = mode;
                return mode;
            }
        }

        return null;
    }

    // =========================================================
    // ANIMATION START
    // =========================================================

    public void doFloorAction(
            FloorData data,
            FloorMode mode,
            Runnable onDone
    ) {
        doFloorAction(data, mode, onDone, true);
    }

    private void doFloorAction(
            FloorData data,
            FloorMode mode,
            Runnable onDone,
            boolean transition
    ) {

        if (data == null || mode == null) {
            if (onDone != null) {
                onDone.run();
            }

            return;
        }

        /*
         * Transition between animations by briefly turning
         * everything off.
         */
        if (transition) {

            resetFloor(data);

            /*
             * Three ticks gives a short visual blackout.
             */
            Bukkit.getScheduler().runTaskLater(
                LobbySecret.getInstance(),
                () -> startFloorAnimation(data, mode, onDone),
                3L
            );

            return;
        }

        startFloorAnimation(data, mode, onDone);
    }

    private void startFloorAnimation(
            FloorData data,
            FloorMode mode,
            Runnable onDone
    ) {

        switch (mode) {

            case RANDOM:
                doRandom(data, onDone);
                break;

            case CHECKERBOARD:
                doCheckerboard(data, onDone);
                break;

            case CENTER_OUT:
                doCenterOut(data, onDone);
                break;

            case CENTER_IN:
                doCenterIn(data, onDone);
                break;

            case CENTER_PULSE:
                doCenterPulse(data, onDone);
                break;

            case CROSS:
                doCross(data, onDone);
                break;

            case X:
                doX(data, onDone);
                break;

            case DIAMOND:
                doDiamond(data, onDone);
                break;

            case BORDER:
                doBorder(data, onDone);
                break;

            case CORNERS:
                doCorners(data, onDone);
                break;

            case WAVE_UP:
                doWave(data, FloorMode.WAVE_UP, onDone);
                break;

            case WAVE_DOWN:
                doWave(data, FloorMode.WAVE_DOWN, onDone);
                break;

            case WAVE_LEFT:
                doWave(data, FloorMode.WAVE_LEFT, onDone);
                break;

            case WAVE_RIGHT:
                doWave(data, FloorMode.WAVE_RIGHT, onDone);
                break;

            case DIAGONAL_RIGHT_UP:
                doWave(data, FloorMode.DIAGONAL_RIGHT_UP, onDone);
                break;

            case DIAGONAL_RIGHT_DOWN:
                doWave(data, FloorMode.DIAGONAL_RIGHT_DOWN, onDone);
                break;

            case DIAGONAL_LEFT_UP:
                doWave(data, FloorMode.DIAGONAL_LEFT_UP, onDone);
                break;

            case DIAGONAL_LEFT_DOWN:
                doWave(data, FloorMode.DIAGONAL_LEFT_DOWN, onDone);
                break;

            case SPIRAL:
                doSpiral(data, onDone);
                break;

            case RAIN:
                doRain(data, onDone);
                break;
        }
    }

    // =========================================================
    // RANDOM
    // =========================================================

    private void doRandom(
            FloorData data,
            Runnable onDone
    ) {

        List<Location> locations =
            new ArrayList<>(getFloorLocations(data));

        if (locations.isEmpty()) {
            finish(onDone);
            return;
        }

        int frames = 15;

        playRandomFrame(
            data,
            locations,
            0,
            frames,
            onDone
        );
    }

    private void playRandomFrame(
            FloorData data,
            List<Location> locations,
            int frame,
            int maxFrames,
            Runnable onDone
    ) {

        if (frame >= maxFrames) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        int amount = Math.max(
            1,
            locations.size() / 4
        );

        for (int i = 0; i < amount; i++) {

            Location location =
                locations.get(
                    ThreadLocalRandom.current().nextInt(
                        locations.size()
                    )
                );

            lamps.add(location);

            /*
             * Add neighboring lamps to create clusters.
             */
            addRandomNeighbor(data, location, lamps);
            addRandomNeighbor(data, location, lamps);
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playRandomFrame(
                data,
                locations,
                frame + 1,
                maxFrames,
                onDone
            ),
            5L
        );
    }

    private void addRandomNeighbor(
            FloorData data,
            Location location,
            Set<Location> lamps
    ) {

        int[][] directions = {
            { 1, 0 },
            { -1, 0 },
            { 0, 1 },
            { 0, -1 }
        };

        int[] direction =
            directions[
                ThreadLocalRandom.current().nextInt(
                    directions.length
                )
            ];

        Location neighbor = location.clone().add(
            direction[0],
            0,
            direction[1]
        );

        if (data.floorLocations.contains(neighbor)) {
            lamps.add(neighbor);
        }
    }

    // =========================================================
    // CHECKERBOARD
    // =========================================================

    private void doCheckerboard(
            FloorData data,
            Runnable onDone
    ) {

        List<Location> locations =
            new ArrayList<>(getFloorLocations(data));

        playCheckerboardFrame(
            data,
            locations,
            0,
            onDone
        );
    }

    private void playCheckerboardFrame(
            FloorData data,
            List<Location> locations,
            int frame,
            Runnable onDone
    ) {

        if (frame >= 8) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        for (Location location : locations) {

            int x = location.getBlockX();
            int z = location.getBlockZ();

            if (((x + z + frame) & 1) == 0) {
                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playCheckerboardFrame(
                data,
                locations,
                frame + 1,
                onDone
            ),
            7L
        );
    }

    // =========================================================
    // CENTER OUT
    // =========================================================

    private void doCenterOut(
            FloorData data,
            Runnable onDone
    ) {

        int maxDistance =
            getCenterMaxDistance(data);

        playCenterOutFrame(
            data,
            0,
            maxDistance,
            onDone
        );
    }

    private void playCenterOutFrame(
            FloorData data,
            int step,
            int maxDistance,
            Runnable onDone
    ) {

        if (step > maxDistance + 2) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        for (Location location : getFloorLocations(data)) {

            int distance =
                Math.max(
                    Math.abs(
                        location.getBlockX()
                            - data.area.center.getBlockX()
                    ),
                    Math.abs(
                        location.getBlockZ()
                            - data.area.center.getBlockZ()
                    )
                );

            /*
             * Two-block-wide moving ring.
             */
            if (distance >= step - 1
                    && distance <= step) {

                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playCenterOutFrame(
                data,
                step + 2,
                maxDistance,
                onDone
            ),
            4L
        );
    }

    // =========================================================
    // CENTER IN
    // =========================================================

    private void doCenterIn(
            FloorData data,
            Runnable onDone
    ) {

        int maxDistance =
            getCenterMaxDistance(data);

        playCenterInFrame(
            data,
            maxDistance,
            onDone
        );
    }

    private void playCenterInFrame(
            FloorData data,
            int step,
            Runnable onDone
    ) {

        if (step < 0) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        for (Location location : getFloorLocations(data)) {

            int distance =
                Math.max(
                    Math.abs(
                        location.getBlockX()
                            - data.area.center.getBlockX()
                    ),
                    Math.abs(
                        location.getBlockZ()
                            - data.area.center.getBlockZ()
                    )
                );

            if (distance >= step - 1
                    && distance <= step) {

                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playCenterInFrame(
                data,
                step - 2,
                onDone
            ),
            4L
        );
    }

    // =========================================================
    // CENTER PULSE
    // =========================================================

    private void doCenterPulse(
            FloorData data,
            Runnable onDone
    ) {

        int maxDistance =
            getCenterMaxDistance(data);

        playCenterPulseFrame(
            data,
            0,
            maxDistance,
            false,
            0,
            onDone
        );
    }

    private void playCenterPulseFrame(
            FloorData data,
            int step,
            int maxDistance,
            boolean returning,
            int repeat,
            Runnable onDone
    ) {

        if (repeat >= 3) {
            finish(onDone);
            return;
        }

        if (!returning && step > maxDistance) {
            playCenterPulseFrame(
                data,
                maxDistance,
                maxDistance,
                true,
                repeat,
                onDone
            );
            return;
        }

        if (returning && step < 0) {
            playCenterPulseFrame(
                data,
                0,
                maxDistance,
                false,
                repeat + 1,
                onDone
            );
            return;
        }

        Set<Location> lamps = new HashSet<>();

        for (Location location : getFloorLocations(data)) {

            int distance =
                Math.max(
                    Math.abs(
                        location.getBlockX()
                            - data.area.center.getBlockX()
                    ),
                    Math.abs(
                        location.getBlockZ()
                            - data.area.center.getBlockZ()
                    )
                );

            if (distance >= step - 1
                    && distance <= step) {

                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        int nextStep =
            returning
                ? step - 2
                : step + 2;

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playCenterPulseFrame(
                data,
                nextStep,
                maxDistance,
                returning,
                repeat,
                onDone
            ),
            3L
        );
    }

    // =========================================================
    // CROSS
    // =========================================================

    private void doCross(
            FloorData data,
            Runnable onDone
    ) {

        int maxDistance =
            getCenterMaxDistance(data);

        playCrossFrame(
            data,
            0,
            maxDistance,
            onDone
        );
    }

    private void playCrossFrame(
            FloorData data,
            int step,
            int maxDistance,
            Runnable onDone
    ) {

        if (step > maxDistance) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        int centerX =
            data.area.center.getBlockX();

        int centerZ =
            data.area.center.getBlockZ();

        for (Location location : getFloorLocations(data)) {

            int dx =
                Math.abs(location.getBlockX() - centerX);

            int dz =
                Math.abs(location.getBlockZ() - centerZ);

            if ((dx <= 1 && dz <= step)
                    || (dz <= 1 && dx <= step)) {

                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playCrossFrame(
                data,
                step + 2,
                maxDistance,
                onDone
            ),
            4L
        );
    }

    // =========================================================
    // X
    // =========================================================

    private void doX(
            FloorData data,
            Runnable onDone
    ) {

        int maxDistance =
            getCenterMaxDistance(data);

        playXFrame(
            data,
            0,
            maxDistance,
            onDone
        );
    }

    private void playXFrame(
            FloorData data,
            int step,
            int maxDistance,
            Runnable onDone
    ) {

        if (step > maxDistance) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        int centerX =
            data.area.center.getBlockX();

        int centerZ =
            data.area.center.getBlockZ();

        for (Location location : getFloorLocations(data)) {

            int dx =
                Math.abs(location.getBlockX() - centerX);

            int dz =
                Math.abs(location.getBlockZ() - centerZ);

            if (Math.abs(dx - dz) <= 1
                    && Math.max(dx, dz) <= step) {

                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playXFrame(
                data,
                step + 2,
                maxDistance,
                onDone
            ),
            4L
        );
    }

    // =========================================================
    // DIAMOND
    // =========================================================

    private void doDiamond(
            FloorData data,
            Runnable onDone
    ) {

        int maxDistance =
            getCenterManhattanDistance(data);

        playDiamondFrame(
            data,
            0,
            maxDistance,
            onDone
        );
    }

    private void playDiamondFrame(
            FloorData data,
            int step,
            int maxDistance,
            Runnable onDone
    ) {

        if (step > maxDistance + 2) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        int centerX =
            data.area.center.getBlockX();

        int centerZ =
            data.area.center.getBlockZ();

        for (Location location : getFloorLocations(data)) {

            int distance =
                Math.abs(
                    location.getBlockX() - centerX
                )
                +
                Math.abs(
                    location.getBlockZ() - centerZ
                );

            if (distance >= step - 1
                    && distance <= step) {

                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playDiamondFrame(
                data,
                step + 2,
                maxDistance,
                onDone
            ),
            4L
        );
    }

    // =========================================================
    // BORDER
    // =========================================================

    private void doBorder(
            FloorData data,
            Runnable onDone
    ) {

        int width =
            data.area.cornerMax.getBlockX()
                - data.area.cornerMin.getBlockX();

        int height =
            data.area.cornerMax.getBlockZ()
                - data.area.cornerMin.getBlockZ();

        int maxStep =
            Math.min(width, height) / 2;

        playBorderFrame(
            data,
            0,
            maxStep,
            onDone
        );
    }

    private void playBorderFrame(
            FloorData data,
            int step,
            int maxStep,
            Runnable onDone
    ) {

        if (step > maxStep) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        int minX =
            data.area.cornerMin.getBlockX();

        int maxX =
            data.area.cornerMax.getBlockX();

        int minZ =
            data.area.cornerMin.getBlockZ();

        int maxZ =
            data.area.cornerMax.getBlockZ();

        for (Location location : getFloorLocations(data)) {

            int x = location.getBlockX();
            int z = location.getBlockZ();

            int distanceToEdge =
                Math.min(
                    Math.min(x - minX, maxX - x),
                    Math.min(z - minZ, maxZ - z)
                );

            if (distanceToEdge >= step
                    && distanceToEdge <= step + 1) {

                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playBorderFrame(
                data,
                step + 2,
                maxStep,
                onDone
            ),
            4L
        );
    }

    // =========================================================
    // CORNERS
    // =========================================================

    private void doCorners(
            FloorData data,
            Runnable onDone
    ) {

        int maxStep = 6;

        playCornersFrame(
            data,
            0,
            maxStep,
            onDone
        );
    }

    private void playCornersFrame(
            FloorData data,
            int step,
            int maxStep,
            Runnable onDone
    ) {

        if (step > maxStep) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        int minX =
            data.area.cornerMin.getBlockX();

        int maxX =
            data.area.cornerMax.getBlockX();

        int minZ =
            data.area.cornerMin.getBlockZ();

        int maxZ =
            data.area.cornerMax.getBlockZ();

        for (Location location : getFloorLocations(data)) {

            int x = location.getBlockX();
            int z = location.getBlockZ();

            boolean corner =
                (x <= minX + step && z <= minZ + step)
                ||
                (x <= minX + step && z >= maxZ - step)
                ||
                (x >= maxX - step && z <= minZ + step)
                ||
                (x >= maxX - step && z >= maxZ - step);

            if (corner) {
                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playCornersFrame(
                data,
                step + 1,
                maxStep,
                onDone
            ),
            5L
        );
    }

    // =========================================================
    // WAVES
    // =========================================================

    private void doWave(
            FloorData data,
            FloorMode mode,
            Runnable onDone
    ) {

        int maxDistance = 0;

        for (Location location : getFloorLocations(data)) {

            maxDistance = Math.max(
                maxDistance,
                getWaveDistance(
                    data,
                    location,
                    mode
                )
            );
        }

        playWaveFrame(
            data,
            mode,
            0,
            maxDistance,
            onDone
        );
    }

    private void playWaveFrame(
            FloorData data,
            FloorMode mode,
            int step,
            int maxDistance,
            Runnable onDone
    ) {

        if (step > maxDistance + 1) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        for (Location location : getFloorLocations(data)) {

            int distance =
                getWaveDistance(
                    data,
                    location,
                    mode
                );

            /*
             * Only light the current band.
             * This makes the wave move instead of accumulating.
             */
            if (distance >= step - 1
                    && distance <= step) {

                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playWaveFrame(
                data,
                mode,
                step + 2,
                maxDistance,
                onDone
            ),
            4L
        );
    }

    private int getWaveDistance(
            FloorData data,
            Location location,
            FloorMode mode
    ) {

        int x = location.getBlockX();
        int z = location.getBlockZ();

        int minX =
            data.area.cornerMin.getBlockX();

        int maxX =
            data.area.cornerMax.getBlockX();

        int minZ =
            data.area.cornerMin.getBlockZ();

        int maxZ =
            data.area.cornerMax.getBlockZ();

        switch (mode) {

            case WAVE_UP:
                return maxZ - z;

            case WAVE_DOWN:
                return z - minZ;

            case WAVE_LEFT:
                return maxX - x;

            case WAVE_RIGHT:
                return x - minX;

            case DIAGONAL_RIGHT_UP:
                return (x - minX) + (maxZ - z);

            case DIAGONAL_RIGHT_DOWN:
                return (x - minX) + (z - minZ);

            case DIAGONAL_LEFT_UP:
                return (maxX - x) + (maxZ - z);

            case DIAGONAL_LEFT_DOWN:
                return (maxX - x) + (z - minZ);

            default:
                return 0;
        }
    }

    // =========================================================
    // SPIRAL
    // =========================================================

    private void doSpiral(
            FloorData data,
            Runnable onDone
    ) {

        int maxDistance =
            getCenterMaxDistance(data);

        playSpiralFrame(
            data,
            0,
            maxDistance * 4,
            onDone
        );
    }

    private void playSpiralFrame(
            FloorData data,
            int step,
            int maxStep,
            Runnable onDone
    ) {

        if (step > maxStep) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        double angle =
            step * 0.35;

        double radius =
            step / 7.0;

        int centerX =
            data.area.center.getBlockX();

        int centerZ =
            data.area.center.getBlockZ();

        int targetX =
            centerX
                + (int) Math.round(
                    Math.cos(angle) * radius
                );

        int targetZ =
            centerZ
                + (int) Math.round(
                    Math.sin(angle) * radius
                );

        for (Location location : getFloorLocations(data)) {

            int dx =
                Math.abs(
                    location.getBlockX() - targetX
                );

            int dz =
                Math.abs(
                    location.getBlockZ() - targetZ
                );

            /*
             * Small moving cluster.
             */
            if (dx <= 1 && dz <= 1) {
                lamps.add(location);
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playSpiralFrame(
                data,
                step + 1,
                maxStep,
                onDone
            ),
            2L
        );
    }

    // =========================================================
    // RAIN
    // =========================================================

    private void doRain(
            FloorData data,
            Runnable onDone
    ) {

        int minX =
            data.area.cornerMin.getBlockX();

        int maxX =
            data.area.cornerMax.getBlockX();

        int minZ =
            data.area.cornerMin.getBlockZ();

        int maxZ =
            data.area.cornerMax.getBlockZ();

        int height =
            maxZ - minZ + 1;

        playRainFrame(
            data,
            minX,
            maxX,
            minZ,
            maxZ,
            height,
            0,
            onDone
        );
    }

    private void playRainFrame(
            FloorData data,
            int minX,
            int maxX,
            int minZ,
            int maxZ,
            int height,
            int frame,
            Runnable onDone
    ) {

        if (frame >= height + 12) {
            finish(onDone);
            return;
        }

        Set<Location> lamps = new HashSet<>();

        for (int x = minX; x <= maxX; x++) {

            /*
             * Each column gets a different offset.
             */
            int offset =
                Math.floorMod(
                    x * 7,
                    height + 5
                );

            int z =
                maxZ
                    - Math.floorMod(
                        frame + offset,
                        height + 5
                    );

            for (Location location : getFloorLocations(data)) {

                if (location.getBlockX() != x) {
                    continue;
                }

                int locationZ =
                    location.getBlockZ();

                /*
                 * Main falling lamp.
                 */
                if (locationZ == z) {
                    lamps.add(location);
                }

                /*
                 * Small tail behind the falling lamp.
                 */
                if (locationZ == z + 1) {
                    lamps.add(location);
                }
            }
        }

        setActiveLamps(data, lamps);

        Bukkit.getScheduler().runTaskLater(
            LobbySecret.getInstance(),
            () -> playRainFrame(
                data,
                minX,
                maxX,
                minZ,
                maxZ,
                height,
                frame + 1,
                onDone
            ),
            2L
        );
    }

    // =========================================================
    // LAMP CONTROL
    // =========================================================

    /**
     * Changes the current lamp frame.
     *
     * Lamps that were active in the previous frame but aren't
     * in the new frame are turned off.
     */
    private void setActiveLamps(
            FloorData data,
            Set<Location> newLamps
    ) {

        /*
         * Turn off lamps that are no longer active.
         */
        for (Location location :
                new HashSet<>(data.activeLamps)) {

            if (!newLamps.contains(location)) {
                setLamp(location, false);
            }
        }

        /*
         * Turn on new lamps.
         */
        for (Location location : newLamps) {

            if (!data.activeLamps.contains(location)) {
                setLamp(location, true);
            }
        }

        data.activeLamps.clear();
        data.activeLamps.addAll(newLamps);
    }

    private void setLamp(
            Location location,
            boolean state
    ) {

        Block block =
            location.getBlock();

        if (block.getType() != Material.REDSTONE_LAMP) {
            return;
        }

        if (!(block.getBlockData() instanceof Lightable)) {
            return;
        }

        Lightable lightable =
            (Lightable) block.getBlockData();

        if (lightable.isLit() == state) {
            return;
        }

        lightable.setLit(state);

        block.setBlockData(lightable);
    }

    /**
     * Turns all lamps off.
     */
    public void resetFloor(FloorData data) {

        if (data == null) {
            return;
        }

        /*
         * Turn off currently active lamps.
         */
        for (Location location :
                new HashSet<>(data.activeLamps)) {

            setLamp(location, false);
        }

        /*
         * Also make absolutely sure every cached lamp is off.
         * This handles cases where a lamp was changed externally.
         */
        for (Location location :
                data.floorLocations) {

            setLamp(location, false);
        }

        data.activeLamps.clear();
    }

    // =========================================================
    // DISTANCE HELPERS
    // =========================================================

    private int getCenterMaxDistance(
            FloorData data
    ) {

        int centerX =
            data.area.center.getBlockX();

        int centerZ =
            data.area.center.getBlockZ();

        int minX =
            data.area.cornerMin.getBlockX();

        int maxX =
            data.area.cornerMax.getBlockX();

        int minZ =
            data.area.cornerMin.getBlockZ();

        int maxZ =
            data.area.cornerMax.getBlockZ();

        int left =
            Math.abs(centerX - minX);

        int right =
            Math.abs(maxX - centerX);

        int top =
            Math.abs(centerZ - minZ);

        int bottom =
            Math.abs(maxZ - centerZ);

        return Math.max(
            Math.max(left, right),
            Math.max(top, bottom)
        );
    }

    private int getCenterManhattanDistance(
            FloorData data
    ) {

        int centerX =
            data.area.center.getBlockX();

        int centerZ =
            data.area.center.getBlockZ();

        int minX =
            data.area.cornerMin.getBlockX();

        int maxX =
            data.area.cornerMax.getBlockX();

        int minZ =
            data.area.cornerMin.getBlockZ();

        int maxZ =
            data.area.cornerMax.getBlockZ();

        int d1 =
            Math.abs(centerX - minX)
                + Math.abs(centerZ - minZ);

        int d2 =
            Math.abs(centerX - minX)
                + Math.abs(centerZ - maxZ);

        int d3 =
            Math.abs(centerX - maxX)
                + Math.abs(centerZ - minZ);

        int d4 =
            Math.abs(centerX - maxX)
                + Math.abs(centerZ - maxZ);

        return Math.max(
            Math.max(d1, d2),
            Math.max(d3, d4)
        );
    }

    // =========================================================
    // FINISH / TIMER CONTROL
    // =========================================================

    private void finish(Runnable onDone) {

        if (onDone != null) {
            onDone.run();
        }
    }

    public FloorTimer getFloorTimer() {
        return floorTimer;
    }
}