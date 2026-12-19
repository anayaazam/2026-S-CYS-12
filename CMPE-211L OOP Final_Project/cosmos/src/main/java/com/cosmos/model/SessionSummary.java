package com.cosmos.model;

import java.time.LocalDateTime;

public record SessionSummary(int id, LocalDateTime startedAt, String location, int observationCount) {}
