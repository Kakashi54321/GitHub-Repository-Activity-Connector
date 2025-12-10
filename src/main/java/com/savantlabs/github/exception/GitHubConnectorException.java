package com.savantlabs.github.exception;

/**
 * Base exception class for GitHub connector operations
 */
public class GitHubConnectorException extends Exception {
    
    public GitHubConnectorException(String message) {
        super(message);
    }
    
    public GitHubConnectorException(String message, Throwable cause) {
        super(message, cause);
    }
} 