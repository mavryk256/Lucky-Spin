package com.beans.lucky_spin.common;

public final class DashboardConstants {

    private DashboardConstants() {}

    public static final String WINNERS_CACHE_KEY = "dashboard:winners";

    public static final int MAX_WINNERS = 20;

    public static final long CACHE_TTL_SECONDS = 600;

    public static final int LIMIT_PER_TIER = 5;
}