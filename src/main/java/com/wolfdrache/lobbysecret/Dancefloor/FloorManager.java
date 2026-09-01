package com.wolfdrache.lobbysecret.Dancefloor;

import java.util.HashSet;
import java.util.Set;

import com.wolfdrache.lobbysecret.General.manager.FileManager;

public class FloorManager {
    private final FileManager fileManager;

    private final Set<FloorData> floors = new HashSet<>();

    public FloorManager(FileManager fileManager) {
        this.fileManager = fileManager;
    }
}
