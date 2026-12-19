package com.cosmos.model;

/** Interface: an item that can judge whether it works with another kind of equipment. */
public interface Compatible<T extends Equipment> { CompatibilityResult checkWith(T other); }
