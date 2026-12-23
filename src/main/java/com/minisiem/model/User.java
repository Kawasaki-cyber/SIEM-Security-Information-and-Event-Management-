package com.minisiem.model;

public record User(int id, String username, String passwordHash, Role role) {
}
