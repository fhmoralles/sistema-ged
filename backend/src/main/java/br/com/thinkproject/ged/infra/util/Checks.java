package br.com.thinkproject.ged.infra.util;

public class Checks {

    private Checks() {
    }

    public static void checkArgument(boolean isValid) {
        if (!isValid) {
            throw new IllegalArgumentException();
        }
    }

    public static void checkArgument(boolean isValid, String message) {
        if (!isValid) {
            throw new IllegalArgumentException(message);
        }
    }

    public static void checkNotNull(Object obj) {
        if (obj == null) {
            throw new NullPointerException();
        }
    }

    public static void checkNotNull(Object obj, String message) {
        if (obj == null) {
            throw new NullPointerException(message);
        }
    }

    public static void checkState(boolean isValid) {
        if (!isValid) {
            throw new IllegalStateException();
        }
    }

    public static void checkState(boolean isValid, String message) {
        if (!isValid) {
            throw new IllegalStateException(message);
        }
    }

}
