package com.fleet.model;

import java.util.Objects;

public class Engine {
    private final EngineType type;
    private final int horsepower;

    public Engine(EngineType type, int horsepower) {
        this.type = type != null ? type : EngineType.UNKNOWN;
        this.horsepower = Math.max(horsepower, 1);
    }

    public EngineType getType() {
        return type;
    }

    public int getHorsepower() {
        return horsepower;
    }

    public void start() {
        System.out.println("Engine (" + type + ", " + horsepower + " HP) is running.");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Engine engine)) return false;
        return horsepower == engine.horsepower && type == engine.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, horsepower);
    }

    @Override
    public String toString() {
        return type + " (" + horsepower + " HP)";
    }
}
