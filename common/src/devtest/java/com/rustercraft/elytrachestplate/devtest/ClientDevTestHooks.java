package com.rustercraft.elytrachestplate.devtest;

/**
 * DEVELOPMENT ONLY. The few things the shared client self-test needs that work differently on each loader.
 * (Since 1.21.2 the wings, their trim and "trim on wings only" are drawn by vanilla plus a shared mixin, so the old
 * loader-specific model questions are gone.)
 */
public interface ClientDevTestHooks {
    /** The checks that need Advanced Netherite's client config (only called when it is installed). */
    void advancedNetheriteClientChecks();
}
