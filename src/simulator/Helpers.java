package simulator;

import java.awt.Color;
import java.util.function.Supplier;

public class Helpers {

    private Helpers() {}

    public static String getString(Supplier<String> getter, String fallback) {
        try {
            String value = getter.get();
            return value != null ? value : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    public static String getStringOrError(Supplier<String> getter) {
        try {
            String value = getter.get();
            if (value == null) {
                throw new IllegalArgumentException("Function cannot return null values");
            }
            return value;
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public static Color getColorSegment(int id, int range) {
        if (range <= 0) throw new IllegalArgumentException("Range must be positive");
        int stride = getCoprimeStride(range);
        int segment = (int) ((long) Math.floorMod(id, range) * stride % range);
        float hue = segment / (float) range;
        return Color.getHSBColor(hue, 0.65f, 0.80f);
    }

    private static int getCoprimeStride(int range) {
        int stride = (int) Math.round(range * 0.382);
        while (gcd(stride, range) != 1) stride++;
        return stride;
    }

    private static int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }
}