package com.wolfdrache.lobbysecret.Dancefloor;

public enum FloorMode {

    RANDOM(5),
    CHECKERBOARD(2),

    CENTER_OUT(4),
    CENTER_IN(4),
    CENTER_PULSE(5),

    CROSS(3),
    X(3),
    DIAMOND(4),

    BORDER(2),
    CORNERS(3),

    WAVE_UP(2),
    WAVE_DOWN(2),
    WAVE_LEFT(2),
    WAVE_RIGHT(2),

    DIAGONAL_RIGHT_UP(3),
    DIAGONAL_RIGHT_DOWN(3),
    DIAGONAL_LEFT_UP(3),
    DIAGONAL_LEFT_DOWN(3),

    SPIRAL(6),
    RAIN(5);

    private final int weight;

    FloorMode(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}