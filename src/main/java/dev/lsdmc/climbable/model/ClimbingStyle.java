package dev.lsdmc.climbable.model;

public enum ClimbingStyle {
    CIRCULAR(0.4, true),
    FLAT(0.3, false),
    LADDER(0.2, false);

    private final double grabRadius;
    private final boolean circular;

    ClimbingStyle(double r, boolean c) {
        this.grabRadius = r;
        this.circular = c;
    }

    public double radius() { return grabRadius; }
    public boolean circular() { return circular; }

    public static ClimbingStyle from(String s) {
        if (s == null) return CIRCULAR;
        try {
            return valueOf(s.toUpperCase());
        } catch (Exception e) {
            return CIRCULAR;
        }
    }
}
