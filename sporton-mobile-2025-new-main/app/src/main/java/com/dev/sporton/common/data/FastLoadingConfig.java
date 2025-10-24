package com.dev.sporton.common.data;

/**
 * Configuration for fast loading mode
 * Set FAST_LOADING_ENABLED to true for instant loading on slower devices
 */
public class FastLoadingConfig {
    
    // Enable fast loading mode for slower devices
    public static final boolean FAST_LOADING_ENABLED = true;
    
    // Show sample data immediately instead of waiting for server
    public static final boolean SHOW_SAMPLE_DATA_IMMEDIATELY = true;
    
    // Skip location services for faster startup
    public static final boolean SKIP_LOCATION_SERVICES = true;
    
    // Skip Google Play Services check for faster startup
    public static final boolean SKIP_GOOGLE_SERVICES_CHECK = true;
    
    // Ultra fast splash screen (800ms)
    public static final boolean ULTRA_FAST_SPLASH = true;
    
    // Show loading indicators
    public static final boolean SHOW_LOADING_INDICATORS = false;
}
