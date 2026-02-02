package com.renderoptimizer.util;

public class ChunkRebuildTask {
    public double distanceSquared;
    public Runnable task;
    
    public ChunkRebuildTask(double dist, Runnable r) {
        this.distanceSquared = dist;
        this.task = r;
    }
}
