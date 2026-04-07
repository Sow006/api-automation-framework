package com.saisowmya.api.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ApiConfig — centralised configuration for the API automation framework.
 * Reads from environment-specific properties files.
 * All values can be overridden via Maven -D system properties for CI flexibility.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class ApiConfig {

    private static final Logger log = LogManager.getLogger(ApiConfig.class);
    private static final Properties props = new Properties();
    private static ApiConfig instance;

    private ApiConfig() {
        String env = System.getProperty("env", "staging");
        String file = "config/api-config-" + env + ".properties";
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(file)) {
            if (is != null) {
                props.load(is);
                log.info("API config loaded for env: {}", env);
            } else {
                log.warn("Config file not found: {}", file);
            }
        } catch (IOException e) {
            log.error("Failed to load API config: {}", e.getMessage());
        }
    }

    public static synchronized ApiConfig getInstance() {
        if (instance == null) instance = new ApiConfig();
        return instance;
    }

    private String get(String key) {
        return System.getProperty(key, props.getProperty(key, ""));
    }

    public String getBaseUrl()           { return get("api.base.url"); }
    public String getApiVersion()        { return get("api.version"); }
    public int    getConnectionTimeout() { return Integer.parseInt(props.getProperty("connection.timeout", "10000")); }
    public int    getReadTimeout()       { return Integer.parseInt(props.getProperty("read.timeout", "15000")); }
    public String getReportPath()        { return props.getProperty("report.path", "test-output/reports/"); }
    public boolean isLoggingEnabled()    { return Boolean.parseBoolean(props.getProperty("logging.enabled", "true")); }
}
