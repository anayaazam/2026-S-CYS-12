package com.cosmos.model;

import java.time.LocalDateTime;

public record Estimate(LocalDateTime observedAt, double magnitude) {}
