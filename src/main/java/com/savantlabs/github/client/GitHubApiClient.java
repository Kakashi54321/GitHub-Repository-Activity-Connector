package com.savantlabs.github.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.savantlabs.github.config.GitHubConfig;
import com.savantlabs.github.exception.GitHubAuthenticationException;
import com.savantlabs.github.exception.GitHubConnectorException;
import com.savantlabs.github.exception.GitHubRateLimitException;
import com.savantlabs.github.model.Commit;
import com.savantlabs.github.model.Repository;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * GitHub API client with built-in rate limiting and error handling
 */
public class GitHubApiClient {
    
    private static final Logger logger = LoggerFactory.getLogger(GitHubApiClient.class);
    
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final GitHubConfig config;
    private final AtomicInteger requestCount = new AtomicInteger(0);
    private volatile long lastRequestTime = 0;
    private volatile int remainingRequests = GitHubConfig.RATE_LIMIT_REQUESTS_PER_HOUR;
    private volatile long rateLimitResetTime = 0;

    public GitHubApiClient(GitHubConfig config) {
        this.config = config;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(Duration.ofSeconds(config.getTimeoutSeconds()))
                .readTimeout(Duration.ofSeconds(config.getTimeoutSeconds()))
                .writeTimeout(Duration.ofSeconds(config.getTimeoutSeconds()))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Fetch repositories for a given user or organization
     */
    public List<Repository> getRepositories(String username, int page) throws GitHubConnectorException {
        String url = String.format("%s/users/%s/repos?page=%d&per_page=%d&sort=updated&direction=desc", 
                GitHubConfig.GITHUB_API_BASE_URL, username, page, config.getPageSize());
        
        logger.debug("Fetching repositories for user: {} (page: {})", username, page);
        
        String response = makeRequest(url);
        
        try {
            return objectMapper.readValue(response, new TypeReference<List<Repository>>() {});
        } catch (IOException e) {
            throw new GitHubConnectorException("Failed to parse repositories response", e);
        }
    }

    /**
     * Fetch commits for a specific repository
     */
    public List<Commit> getCommits(String fullRepoName, int page) throws GitHubConnectorException {
        String url = String.format("%s/repos/%s/commits?page=%d&per_page=%d", 
                GitHubConfig.GITHUB_API_BASE_URL, fullRepoName, page, config.getPageSize());
        
        logger.debug("Fetching commits for repository: {} (page: {})", fullRepoName, page);
        
        String response = makeRequest(url);
        
        try {
            return objectMapper.readValue(response, new TypeReference<List<Commit>>() {});
        } catch (IOException e) {
            throw new GitHubConnectorException("Failed to parse commits response", e);
        }
    }

    /**
     * Make HTTP request with retry logic and rate limiting
     */
    private String makeRequest(String url) throws GitHubConnectorException {
        for (int attempt = 0; attempt < config.getMaxRetries(); attempt++) {
            try {
                // Check rate limit before making request
                checkRateLimit();
                
                Request request = new Request.Builder()
                        .url(url)
                        .header("Authorization", "token " + config.getAccessToken())
                        .header("User-Agent", GitHubConfig.USER_AGENT)
                        .header("Accept", "application/vnd.github.v3+json")
                        .build();

                lastRequestTime = System.currentTimeMillis();
                requestCount.incrementAndGet();
                
                try (Response response = httpClient.newCall(request).execute()) {
                    // Update rate limit info from response headers
                    updateRateLimitInfo(response);
                    
                    if (response.isSuccessful()) {
                        ResponseBody body = response.body();
                        if (body != null) {
                            return body.string();
                        } else {
                            throw new GitHubConnectorException("Empty response body");
                        }
                    } else {
                        handleErrorResponse(response, attempt);
                    }
                }
                
            } catch (IOException e) {
                if (attempt == config.getMaxRetries() - 1) {
                    throw new GitHubConnectorException("Failed to make request after " + config.getMaxRetries() + " attempts", e);
                }
                logger.warn("Request failed (attempt {} of {}): {}", attempt + 1, config.getMaxRetries(), e.getMessage());
                
                try {
                    Thread.sleep(config.getRetryDelayMs() * (attempt + 1));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new GitHubConnectorException("Request interrupted", ie);
                }
            }
        }
        
        throw new GitHubConnectorException("Failed to make request after " + config.getMaxRetries() + " attempts");
    }

    /**
     * Handle error responses from GitHub API
     */
    private void handleErrorResponse(Response response, int attempt) throws GitHubConnectorException {
        int statusCode = response.code();
        String errorMessage = "HTTP " + statusCode;
        
        try {
            ResponseBody body = response.body();
            if (body != null) {
                String responseBody = body.string();
                errorMessage += ": " + responseBody;
            }
        } catch (IOException e) {
            logger.warn("Failed to read error response body", e);
        }
        
        switch (statusCode) {
            case 401:
                throw new GitHubAuthenticationException("Invalid or expired GitHub token: " + errorMessage);
            case 403:
                // Check if it's a rate limit error
                if (remainingRequests <= 0) {
                    throw new GitHubRateLimitException("Rate limit exceeded: " + errorMessage, remainingRequests, rateLimitResetTime);
                }
                throw new GitHubConnectorException("Forbidden: " + errorMessage);
            case 404:
                throw new GitHubConnectorException("Resource not found: " + errorMessage);
            case 422:
                throw new GitHubConnectorException("Validation failed: " + errorMessage);
            default:
                if (attempt == config.getMaxRetries() - 1) {
                    throw new GitHubConnectorException("Request failed: " + errorMessage);
                }
                logger.warn("Request failed with status {}, retrying... (attempt {} of {})", statusCode, attempt + 1, config.getMaxRetries());
        }
    }

    /**
     * Update rate limit information from response headers
     */
    private void updateRateLimitInfo(Response response) {
        try {
            String remainingHeader = response.header("X-RateLimit-Remaining");
            String resetHeader = response.header("X-RateLimit-Reset");
            
            if (remainingHeader != null) {
                remainingRequests = Integer.parseInt(remainingHeader);
            }
            
            if (resetHeader != null) {
                rateLimitResetTime = Long.parseLong(resetHeader) * 1000; // Convert to milliseconds
            }
            
            logger.debug("Rate limit info - Remaining: {}, Reset: {}", remainingRequests, rateLimitResetTime);
        } catch (NumberFormatException e) {
            logger.warn("Failed to parse rate limit headers", e);
        }
    }

    /**
     * Check if we're approaching rate limit and wait if necessary
     */
    private void checkRateLimit() throws GitHubRateLimitException {
        if (remainingRequests <= GitHubConfig.RATE_LIMIT_BUFFER_REQUESTS) {
            long currentTime = System.currentTimeMillis();
            
            if (currentTime < rateLimitResetTime) {
                long waitTime = rateLimitResetTime - currentTime;
                logger.warn("Approaching rate limit ({}), waiting {} ms until reset", remainingRequests, waitTime);
                
                try {
                    Thread.sleep(waitTime);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new GitHubRateLimitException("Rate limit wait interrupted", remainingRequests, rateLimitResetTime, e);
                }
            }
        }
    }

    /**
     * Get current request statistics
     */
    public int getRequestCount() {
        return requestCount.get();
    }

    public int getRemainingRequests() {
        return remainingRequests;
    }

    public long getRateLimitResetTime() {
        return rateLimitResetTime;
    }

    /**
     * Close the HTTP client
     */
    public void close() {
        httpClient.dispatcher().executorService().shutdown();
        httpClient.connectionPool().evictAll();
    }
} 