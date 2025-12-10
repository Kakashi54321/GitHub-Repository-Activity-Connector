package com.savantlabs.github.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GitHubConfig
 */
class GitHubConfigTest {

    @Test
    @DisplayName("Should create config with default values")
    void shouldCreateConfigWithDefaultValues() {
        String token = "test_token_123";
        GitHubConfig config = new GitHubConfig(token);
        
        assertEquals(token, config.getAccessToken());
        assertEquals(GitHubConfig.DEFAULT_PAGE_SIZE, config.getPageSize());
        assertEquals(GitHubConfig.MAX_COMMITS_PER_REPO, config.getMaxCommitsPerRepo());
        assertEquals(GitHubConfig.DEFAULT_TIMEOUT_SECONDS, config.getTimeoutSeconds());
        assertEquals(GitHubConfig.MAX_RETRIES, config.getMaxRetries());
        assertEquals(GitHubConfig.RETRY_DELAY_MS, config.getRetryDelayMs());
    }

    @Test
    @DisplayName("Should create config with custom values")
    void shouldCreateConfigWithCustomValues() {
        String token = "test_token_123";
        int pageSize = 50;
        int maxCommits = 10;
        int timeout = 60;
        int maxRetries = 5;
        int retryDelay = 2000;
        
        GitHubConfig config = new GitHubConfig(token, pageSize, maxCommits, timeout, maxRetries, retryDelay);
        
        assertEquals(token, config.getAccessToken());
        assertEquals(pageSize, config.getPageSize());
        assertEquals(maxCommits, config.getMaxCommitsPerRepo());
        assertEquals(timeout, config.getTimeoutSeconds());
        assertEquals(maxRetries, config.getMaxRetries());
        assertEquals(retryDelay, config.getRetryDelayMs());
    }

    @Test
    @DisplayName("Should handle null token")
    void shouldHandleNullToken() {
        GitHubConfig config = new GitHubConfig(null);
        
        assertNull(config.getAccessToken());
        assertEquals(GitHubConfig.DEFAULT_PAGE_SIZE, config.getPageSize());
    }

    @Test
    @DisplayName("Should have correct constants")
    void shouldHaveCorrectConstants() {
        assertEquals("https://api.github.com", GitHubConfig.GITHUB_API_BASE_URL);
        assertEquals("GitHubActivityConnector/1.0", GitHubConfig.USER_AGENT);
        assertEquals(30, GitHubConfig.DEFAULT_PAGE_SIZE);
        assertEquals(20, GitHubConfig.MAX_COMMITS_PER_REPO);
        assertEquals(30, GitHubConfig.DEFAULT_TIMEOUT_SECONDS);
        assertEquals(3, GitHubConfig.MAX_RETRIES);
        assertEquals(1000, GitHubConfig.RETRY_DELAY_MS);
        assertEquals(5000, GitHubConfig.RATE_LIMIT_REQUESTS_PER_HOUR);
        assertEquals(100, GitHubConfig.RATE_LIMIT_BUFFER_REQUESTS);
    }

    @Test
    @DisplayName("Should mask token in toString")
    void shouldMaskTokenInToString() {
        String token = "very_secret_token_123";
        GitHubConfig config = new GitHubConfig(token);
        
        String configString = config.toString();
        assertFalse(configString.contains(token));
        assertTrue(configString.contains("***"));
    }

    @Test
    @DisplayName("Should show null for null token in toString")
    void shouldShowNullForNullTokenInToString() {
        GitHubConfig config = new GitHubConfig(null);
        
        String configString = config.toString();
        assertTrue(configString.contains("null"));
    }
} 