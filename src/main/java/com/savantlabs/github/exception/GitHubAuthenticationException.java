package com.savantlabs.github.exception;

/**
 * Exception thrown when GitHub authentication fails
 */
public class GitHubAuthenticationException extends GitHubConnectorException {
    
    public GitHubAuthenticationException(String message) {
        super(message);
    }
    
    public GitHubAuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
} 