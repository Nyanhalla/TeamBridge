package com.bentobox.bentobox.api.log;

public class Log {

    public static void info(String message) {
        System.out.println("[INFO] " + message);
    }

    public static void warning(String message) {
        System.out.println("[WARNING] " + message);
    }

    public static void debug(String message) {
        System.out.println("[DEBUG] " + message);
    }
}
