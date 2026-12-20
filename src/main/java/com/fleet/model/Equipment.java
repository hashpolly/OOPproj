package com.fleet.model;

import java.util.Objects;

public class Equipment {
    private Long id;
    private String name;
    private String description;

    public Equipment(Long id, String name, String description) {
        this.id = id;
        setName(name);
        setDescription(description);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : "";
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipment equipment)) return false;
        return id != null ? Objects.equals(id, equipment.id) : Objects.equals(name, equipment.name);
    }

    @Override
    public int hashCode() {
        return id != null ? Objects.hash(id) : Objects.hash(name);
    }

    @Override
    public String toString() {
        return "Equipment{id=" + id + ", name='" + name + "'}";
    }
}
