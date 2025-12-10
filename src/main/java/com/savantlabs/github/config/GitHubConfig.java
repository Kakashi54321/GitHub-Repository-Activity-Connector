package com.savantlabs.github.config;

/**
 * Configuration class for GitHub API settings
 */
public class GitHubConfig {
    
    public static final String GITHUB_API_BASE_URL = "https://api.github.com";
    public static final String USER_AGENT = "GitHubActivityConnector/1.0";
    public static final int DEFAULT_PAGE_SIZE = 30;
    public static final int MAX_COMMITS_PER_REPO = 20;
    public static final int DEFAULT_TIMEOUT_SECONDS = 30;
    public static final int MAX_RETRIES = 3;
    public static final int RETRY_DELAY_MS = 1000;
    
    // Rate limiting
    public static final int RATE_LIMIT_REQUESTS_PER_HOUR = 5000; // For authenticated requests
    public static final int RATE_LIMIT_BUFFER_REQUESTS = 100; // Buffer to avoid hitting exact limit
    
    private final String accessToken;
    private final int pageSize;
    private final int maxCommitsPerRepo;
    private final int timeoutSeconds;
    private final int maxRetries;
    private final int retryDelayMs;

    public GitHubConfig(String accessToken) {
        this(accessToken, DEFAULT_PAGE_SIZE, MAX_COMMITS_PER_REPO, DEFAULT_TIMEOUT_SECONDS, MAX_RETRIES, RETRY_DELAY_MS);
    }

    public GitHubConfig(String accessToken, int pageSize, int maxCommitsPerRepo, int timeoutSeconds, int maxRetries, int retryDelayMs) {
        this.accessToken = accessToken;
        this.pageSize = pageSize;
        this.maxCommitsPerRepo = maxCommitsPerRepo;
        this.timeoutSeconds = timeoutSeconds;
        this.maxRetries = maxRetries;
        this.retryDelayMs = retryDelayMs;
    }

    public String getAccessToken() { return accessToken; }
    public int getPageSize() { return pageSize; }
    public int getMaxCommitsPerRepo() { return maxCommitsPerRepo; }
    public int getTimeoutSeconds() { return timeoutSeconds; }
    public int getMaxRetries() { return maxRetries; }
    public int getRetryDelayMs() { return retryDelayMs; }

    @Override
    public String toString() {
        return "GitHubConfig{" +
                "accessToken='" + (accessToken != null ? "***" : "null") + '\'' +
                ", pageSize=" + pageSize +
                ", maxCommitsPerRepo=" + maxCommitsPerRepo +
                ", timeoutSeconds=" + timeoutSeconds +
                ", maxRetries=" + maxRetries +
                ", retryDelayMs=" + retryDelayMs +
                '}';
    }
} 