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

    public String toHex() {
        return switch (this) {
            case RED -> "FF0000";
            case BLUE -> "FF00FF";
            case GREEN -> "00FF00";
            case YELLOW -> "FFFF00";
            case ORANGE -> "0000FF";
        };
    }

    public String toString() {
        return super.toString().toUpperCase();
    }
}
