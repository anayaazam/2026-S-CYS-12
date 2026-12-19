package com.cosmos.model;

public class Mount extends Equipment implements Compatible<Telescope> {
    private static final double SAFE_LOAD = 0.7; // visual rule of thumb: stay under 70% of rated payload
    private final double payloadKg;
    public Mount(int id, String name, String brand, double payloadKg) { super(id, name, brand); this.payloadKg = payloadKg; }
    public double getPayloadKg() { return payloadKg; }

    @Override public CompatibilityResult checkWith(Telescope t) {
        double limit = payloadKg * SAFE_LOAD;
        if (t.getWeightKg() > limit)
            return new CompatibilityResult(false, String.format("Mount too weak: telescope is %.1f kg, safe limit is %.1f kg.", t.getWeightKg(), limit));
        return new CompatibilityResult(true, String.format("OK: telescope %.1f kg within safe limit %.1f kg.", t.getWeightKg(), limit));
    }
}
