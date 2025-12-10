package com.savantlabs.github.service;

import com.savantlabs.github.client.GitHubApiClient;
import com.savantlabs.github.config.GitHubConfig;
import com.savantlabs.github.exception.GitHubConnectorException;
import com.savantlabs.github.model.Commit;
import com.savantlabs.github.model.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Main connector service for fetching GitHub repository activity
 */
public class GitHubActivityConnector {
    
    private static final Logger logger = LoggerFactory.getLogger(GitHubActivityConnector.class);
    
    private final GitHubApiClient apiClient;
    private final GitHubConfig config;

    public GitHubActivityConnector(GitHubConfig config) {
        this.config = config;
        this.apiClient = new GitHubApiClient(config);
    }

    /**
     * Fetch all repositories for a user/organization and their recent commits
     * 
     * @param username GitHub username or organization name
     * @return List of repositories with their recent commits
     * @throws GitHubConnectorException if any error occurs during fetching
     */
    public List<Repository> fetchRepositoryActivity(String username) throws GitHubConnectorException {
        logger.info("Starting to fetch repository activity for user: {}", username);
        
        try {
            // Fetch all repositories
            List<Repository> allRepositories = fetchAllRepositories(username);
            logger.info("Found {} repositories for user: {}", allRepositories.size(), username);
            
            // Fetch commits for each repository
            for (Repository repo : allRepositories) {
                try {
                    List<Commit> commits = fetchRepositoryCommits(repo.getFullName(), config.getMaxCommitsPerRepo());
                    repo.setCommits(commits);
                    logger.debug("Fetched {} commits for repository: {}", commits.size(), repo.getFullName());
                } catch (GitHubConnectorException e) {
                    logger.warn("Failed to fetch commits for repository: {} - {}", repo.getFullName(), e.getMessage());
                    // Continue with other repositories even if one fails
                    repo.setCommits(Collections.emptyList());
                }
            }
            
            logger.info("Successfully fetched activity for {} repositories", allRepositories.size());
            return allRepositories;
            
        } catch (GitHubConnectorException e) {
            logger.error("Failed to fetch repository activity for user: {}", username, e);
            throw e;
        }
    }

    /**
     * Fetch all repositories for a user with pagination
     * 
     * @param username GitHub username or organization name
     * @return List of all repositories
     * @throws GitHubConnectorException if any error occurs during fetching
     */
    public List<Repository> fetchAllRepositories(String username) throws GitHubConnectorException {
        List<Repository> allRepositories = new ArrayList<>();
        int currentPage = 1;
        boolean hasMorePages = true;
        
        while (hasMorePages) {
            logger.debug("Fetching repositories page {} for user: {}", currentPage, username);
            
            List<Repository> pageRepositories = apiClient.getRepositories(username, currentPage);
            
            if (pageRepositories.isEmpty()) {
                hasMorePages = false;
            } else {
                allRepositories.addAll(pageRepositories);
                currentPage++;
                
                // GitHub API returns fewer results than requested when we reach the end
                if (pageRepositories.size() < config.getPageSize()) {
                    hasMorePages = false;
                }
            }
        }
        
        return allRepositories;
    }

    /**
     * Fetch recent commits for a specific repository
     * 
     * @param fullRepoName Full repository name (owner/repo)
     * @param maxCommits Maximum number of commits to fetch
     * @return List of recent commits (up to maxCommits)
     * @throws GitHubConnectorException if any error occurs during fetching
     */
    public List<Commit> fetchRepositoryCommits(String fullRepoName, int maxCommits) throws GitHubConnectorException {
        List<Commit> allCommits = new ArrayList<>();
        int currentPage = 1;
        boolean hasMorePages = true;
        
        while (hasMorePages && allCommits.size() < maxCommits) {
            logger.debug("Fetching commits page {} for repository: {}", currentPage, fullRepoName);
            
            List<Commit> pageCommits = apiClient.getCommits(fullRepoName, currentPage);
            
            if (pageCommits.isEmpty()) {
                hasMorePages = false;
            } else {
                // Add commits until we reach the maximum
                int remainingSlots = maxCommits - allCommits.size();
                int commitsToAdd = Math.min(pageCommits.size(), remainingSlots);
                
                allCommits.addAll(pageCommits.subList(0, commitsToAdd));
                currentPage++;
                
                // If we got fewer commits than requested, we've reached the end
                if (pageCommits.size() < config.getPageSize()) {
                    hasMorePages = false;
                }
            }
        }
        
        return allCommits;
    }

    /**
     * Get current API client statistics
     * 
     * @return Statistics about API usage
     */
    public ApiStatistics getApiStatistics() {
        return new ApiStatistics(
            apiClient.getRequestCount(),
            apiClient.getRemainingRequests(),
            apiClient.getRateLimitResetTime()
        );
    }

    /**
     * Close the connector and clean up resources
     */
    public void close() {
        logger.info("Closing GitHub Activity Connector");
        apiClient.close();
    }

    /**
     * Inner class for API statistics
     */
    public static class ApiStatistics {
        private final int requestCount;
        private final int remainingRequests;
        private final long rateLimitResetTime;

        public ApiStatistics(int requestCount, int remainingRequests, long rateLimitResetTime) {
            this.requestCount = requestCount;
            this.remainingRequests = remainingRequests;
            this.rateLimitResetTime = rateLimitResetTime;
        }

        public int getRequestCount() { return requestCount; }
        public int getRemainingRequests() { return remainingRequests; }
        public long getRateLimitResetTime() { return rateLimitResetTime; }

        @Override
        public String toString() {
            return "ApiStatistics{" +
                    "requestCount=" + requestCount +
                    ", remainingRequests=" + remainingRequests +
                    ", rateLimitResetTime=" + rateLimitResetTime +
                    '}';
        }
    }
} 