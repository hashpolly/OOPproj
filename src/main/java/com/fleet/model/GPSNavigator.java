package com.fleet.model;

import java.util.Objects;

public class GPSNavigator {
    private final String model;

    public GPSNavigator(String model) {
        this.model = model != null ? model.trim() : "";
    }

    public String getModel() {
        return model;
    }

    public void buildRoute(String destination) {
        System.out.println("GPS (" + model + "): Routing to " + destination);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GPSNavigator that)) return false;
        return Objects.equals(model, that.model);
    }

    @Override
    public int hashCode() {
        return Objects.hash(model);
    }

    @Override
    public String toString() {
        return "GPSNavigator{model='" + model + "'}";
    }
}
