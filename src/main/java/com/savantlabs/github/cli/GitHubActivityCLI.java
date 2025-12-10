package com.savantlabs.github.cli;

import com.savantlabs.github.config.GitHubConfig;
import com.savantlabs.github.exception.GitHubConnectorException;
import com.savantlabs.github.model.Commit;
import com.savantlabs.github.model.Repository;
import com.savantlabs.github.service.GitHubActivityConnector;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Command Line Interface for GitHub Activity Connector
 */
@Command(
    name = "github-activity",
    description = "Fetch GitHub repository activity for a user or organization",
    version = "1.0.0",
    mixinStandardHelpOptions = true
)
public class GitHubActivityCLI implements Callable<Integer> {
    
    @Parameters(
        index = "0",
        description = "GitHub username or organization name"
    )
    private String username;
    
    @Option(
        names = {"-t", "--token"},
        description = "GitHub Personal Access Token (required)",
        required = true
    )
    private String token;
    
    @Option(
        names = {"-c", "--commits"},
        description = "Maximum number of commits to fetch per repository (default: ${DEFAULT-VALUE})",
        defaultValue = "20"
    )
    private int maxCommits;
    
    @Option(
        names = {"-v", "--verbose"},
        description = "Enable verbose output"
    )
    private boolean verbose;
    
    @Option(
        names = {"-s", "--summary"},
        description = "Show only summary information"
    )
    private boolean summaryOnly;
    
    @Option(
        names = {"-f", "--format"},
        description = "Output format: ${COMPLETION-CANDIDATES} (default: ${DEFAULT-VALUE})",
        defaultValue = "TABLE"
    )
    private OutputFormat format;
    
    private enum OutputFormat {
        TABLE, JSON, CSV
    }
    
    public static void main(String[] args) {
        int exitCode = new CommandLine(new GitHubActivityCLI()).execute(args);
        System.exit(exitCode);
    }
    
    @Override
    public Integer call() throws Exception {
        try {
            // Create configuration
            GitHubConfig config = new GitHubConfig(token, 30, maxCommits, 30, 3, 1000);
            
            if (verbose) {
                System.out.println("Configuration: " + config);
            }
            
            // Create connector
            GitHubActivityConnector connector = new GitHubActivityConnector(config);
            
            try {
                System.out.println("Fetching repository activity for user: " + username);
                System.out.println();
                
                // Fetch repositories and commits
                List<Repository> repositories = connector.fetchRepositoryActivity(username);
                
                // Display results
                displayResults(repositories, connector);
                
                return 0;
                
            } finally {
                connector.close();
            }
            
        } catch (GitHubConnectorException e) {
            System.err.println("Error: " + e.getMessage());
            if (verbose) {
                e.printStackTrace();
            }
            return 1;
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            if (verbose) {
                e.printStackTrace();
            }
            return 1;
        }
    }
    
    private void displayResults(List<Repository> repositories, GitHubActivityConnector connector) {
        switch (format) {
            case JSON:
                displayJsonResults(repositories);
                break;
            case CSV:
                displayCsvResults(repositories);
                break;
            case TABLE:
            default:
                displayTableResults(repositories);
                break;
        }
        
        // Always show statistics at the end
        if (verbose) {
            System.out.println();
            System.out.println("API Statistics:");
            GitHubActivityConnector.ApiStatistics stats = connector.getApiStatistics();
            System.out.println("  Requests made: " + stats.getRequestCount());
            System.out.println("  Remaining requests: " + stats.getRemainingRequests());
            System.out.println("  Rate limit reset: " + 
                (stats.getRateLimitResetTime() > 0 ? 
                    new java.util.Date(stats.getRateLimitResetTime()) : "N/A"));
        }
    }
    
    private void displayTableResults(List<Repository> repositories) {
        if (repositories.isEmpty()) {
            System.out.println("No repositories found for user: " + username);
            return;
        }
        
        System.out.println("Repository Activity Summary:");
        System.out.println("=" .repeat(80));
        
        for (Repository repo : repositories) {
            System.out.println();
            System.out.printf("Repository: %s%n", repo.getFullName());
            System.out.printf("  Description: %s%n", repo.getDescription() != null ? repo.getDescription() : "N/A");
            System.out.printf("  Language: %s%n", repo.getLanguage() != null ? repo.getLanguage() : "N/A");
            System.out.printf("  Stars: %d | Forks: %d%n", 
                repo.getStargazersCount() != null ? repo.getStargazersCount() : 0,
                repo.getForksCount() != null ? repo.getForksCount() : 0);
            System.out.printf("  Last Updated: %s%n", 
                repo.getUpdatedAt() != null ? repo.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "N/A");
            
            if (!summaryOnly) {
                List<Commit> commits = repo.getCommits();
                if (commits != null && !commits.isEmpty()) {
                    System.out.println("  Recent Commits:");
                    for (int i = 0; i < Math.min(commits.size(), maxCommits); i++) {
                        Commit commit = commits.get(i);
                        System.out.printf("    %d. %s%n", i + 1, commit.getSha().substring(0, 7));
                        System.out.printf("       Author: %s%n", commit.getCommitAuthorName());
                        System.out.printf("       Date: %s%n", 
                            commit.getCommitDate() != null ? 
                                commit.getCommitDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "N/A");
                        System.out.printf("       Message: %s%n", 
                            commit.getMessage() != null ? truncateMessage(commit.getMessage()) : "N/A");
                    }
                } else {
                    System.out.println("  No commits found or failed to fetch commits");
                }
            }
            
            System.out.println("-".repeat(80));
        }
        
        System.out.println();
        System.out.printf("Total repositories: %d%n", repositories.size());
        
        int totalCommits = repositories.stream()
            .mapToInt(repo -> repo.getCommits() != null ? repo.getCommits().size() : 0)
            .sum();
        System.out.printf("Total commits fetched: %d%n", totalCommits);
    }
    
    private void displayJsonResults(List<Repository> repositories) {
        System.out.println("JSON output not implemented yet - displaying table format:");
        displayTableResults(repositories);
    }
    
    private void displayCsvResults(List<Repository> repositories) {
        System.out.println("CSV output not implemented yet - displaying table format:");
        displayTableResults(repositories);
    }
    
    private String truncateMessage(String message) {
        if (message == null) {
            return "N/A";
        }
        
        // Replace newlines with spaces and truncate
        String cleaned = message.replaceAll("\\r?\\n", " ").trim();
        
        if (cleaned.length() > 100) {
            return cleaned.substring(0, 97) + "...";
        }
        
        return cleaned;
    }
} 