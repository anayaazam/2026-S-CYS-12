package com.cosmos.model;

import java.time.LocalDateTime;

public record MeteorSession(int id, LocalDateTime startedAt, double limitingMag, double latitude, double longitude,
                            String showerName, int expectedZhr, double radiantRaHours, double radiantDecDeg) {}
