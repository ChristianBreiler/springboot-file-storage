package com.example.springbootfilestorage.dao;

/**
 * Color of a Folder in the frontend
 */

public enum Color {
    RED,
    BLUE,
    GREEN,
    YELLOW,
    ORANGE;

    public String toString() {
        return super.toString().toUpperCase();
    }
}
