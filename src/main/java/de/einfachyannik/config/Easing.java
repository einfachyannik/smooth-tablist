package de.einfachyannik.config;

public enum Easing {
    LINEAR, SINE, QUAD, CUBIC, QUART, QUINT, EXPO, CIRC;

    public float apply(float t) {
        float inv = 1f - t;
        return switch (this) {
            case LINEAR -> t;
            case SINE   -> (float) Math.sin(t * Math.PI / 2.0);
            case QUAD   -> 1f - inv * inv;
            case CUBIC  -> 1f - inv * inv * inv;
            case QUART  -> 1f - inv * inv * inv * inv;
            case QUINT  -> 1f - inv * inv * inv * inv * inv;
            case EXPO   -> t >= 1f ? 1f : 1f - (float) Math.pow(2, -10 * t);
            case CIRC   -> (float) Math.sqrt(1f - inv * inv);
        };
    }
}