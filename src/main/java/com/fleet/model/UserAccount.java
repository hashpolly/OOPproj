package com.fleet.model;

public record UserAccount(String username, String passwordHash, String role) {
}
