package com.swordpattern.madcadence.time;

public class Clock {
    private double elapsedSeconds;

    public double elapsed() {
        return elapsedSeconds;
    }

    public void advance(double dt) {
        if (dt < 0) {
            throw new IllegalArgumentException("dt must not be negative: " + dt);
        }
        if (Double.isNaN(dt)) {
            throw new IllegalArgumentException("dt must not be NaN");
        }
        elapsedSeconds += dt;
    }
}
