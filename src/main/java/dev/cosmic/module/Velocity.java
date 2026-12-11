package dev.cosmic.module;

public class Velocity extends Module {
    public static Velocity I;
    public Velocity() { super("Velocity", "Combat", "Ignores server knockback"); I = this; }
    public static boolean active() { return I != null && I.enabled; }
}
