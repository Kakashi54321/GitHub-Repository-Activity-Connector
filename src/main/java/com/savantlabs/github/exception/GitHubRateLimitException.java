package com.savantlabs.github.exception;

/**
 * Exception thrown when GitHub rate limit is exceeded
 */
public class GitHubRateLimitException extends GitHubConnectorException {
    
    private final int remainingRequests;
    private final long resetTime;
    
    public GitHubRateLimitException(String message, int remainingRequests, long resetTime) {
        super(message);
        this.remainingRequests = remainingRequests;
        this.resetTime = resetTime;
    }
    
    public GitHubRateLimitException(String message, int remainingRequests, long resetTime, Throwable cause) {
        super(message, cause);
        this.remainingRequests = remainingRequests;
        this.resetTime = resetTime;
    }
    
    public int getRemainingRequests() { return remainingRequests; }
    public long getResetTime() { return resetTime; }
} 