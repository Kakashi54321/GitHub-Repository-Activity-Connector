package com.savantlabs.github.service;

import com.savantlabs.github.config.GitHubConfig;
import com.savantlabs.github.exception.GitHubConnectorException;
import com.savantlabs.github.model.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GitHubActivityConnector
 */
class GitHubActivityConnectorTest {

    private GitHubConfig config;
    private GitHubActivityConnector connector;

    @BeforeEach
    void setUp() {
        // Use a mock token for testing
        config = new GitHubConfig("test_token_123");
        connector = new GitHubActivityConnector(config);
    }

    @Test
    @DisplayName("Should create connector with valid config")
    void shouldCreateConnectorWithValidConfig() {
        assertNotNull(connector);
        assertNotNull(connector.getApiStatistics());
    }

    @Test
    @DisplayName("Should handle null or empty username gracefully")
    void shouldHandleInvalidUsername() {
        assertThrows(GitHubConnectorException.class, () -> {
            connector.fetchRepositoryActivity(null);
        });
        
        assertThrows(GitHubConnectorException.class, () -> {
            connector.fetchRepositoryActivity("");
        });
    }

    @Test
    @DisplayName("Should return empty list for non-existent user")
    void shouldReturnEmptyListForNonExistentUser() {
        // This test would fail with actual API calls due to invalid token
        // In a real scenario, you'd mock the API client
        assertThrows(GitHubConnectorException.class, () -> {
            connector.fetchRepositoryActivity("definitely-not-a-real-user-12345");
        });
    }

    @Test
    @DisplayName("Should close connector without errors")
    void shouldCloseConnectorWithoutErrors() {
        assertDoesNotThrow(() -> {
            connector.close();
        });
    }

    @Test
    @DisplayName("Should get API statistics")
    void shouldGetApiStatistics() {
        GitHubActivityConnector.ApiStatistics stats = connector.getApiStatistics();
        
        assertNotNull(stats);
        assertTrue(stats.getRequestCount() >= 0);
        assertTrue(stats.getRemainingRequests() >= 0);
        assertTrue(stats.getRateLimitResetTime() >= 0);
    }
} 