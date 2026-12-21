package hepl.faad.api.util;

public class Trace {
    private Trace() {

    }

    public static void log(String layer, String message) {
        System.out.printf("[%s] [%-10s] %s%n", Thread.currentThread().getName(), layer, message);
    }
}
