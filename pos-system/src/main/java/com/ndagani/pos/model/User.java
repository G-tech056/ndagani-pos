package com.ndagani.pos.model;

/** A row of the users table. */
public record User(int id, String username, String passwordHash, Role role) { }