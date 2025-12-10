package com.savantlabs.github.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

/**
 * POJO representing a GitHub commit
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Commit {
    
    @JsonProperty("sha")
    private String sha;
    
    @JsonProperty("html_url")
    private String htmlUrl;
    
    @JsonProperty("commit")
    private CommitDetails commitDetails;
    
    @JsonProperty("author")
    private CommitAuthor author;
    
    @JsonProperty("committer")
    private CommitAuthor committer;

    // Constructors
    public Commit() {}

    public Commit(String sha, String htmlUrl, CommitDetails commitDetails, CommitAuthor author, CommitAuthor committer) {
        this.sha = sha;
        this.htmlUrl = htmlUrl;
        this.commitDetails = commitDetails;
        this.author = author;
        this.committer = committer;
    }

    // Getters and Setters
    public String getSha() { return sha; }
    public void setSha(String sha) { this.sha = sha; }

    public String getHtmlUrl() { return htmlUrl; }
    public void setHtmlUrl(String htmlUrl) { this.htmlUrl = htmlUrl; }

    public CommitDetails getCommitDetails() { return commitDetails; }
    public void setCommitDetails(CommitDetails commitDetails) { this.commitDetails = commitDetails; }

    public CommitAuthor getAuthor() { return author; }
    public void setAuthor(CommitAuthor author) { this.author = author; }

    public CommitAuthor getCommitter() { return committer; }
    public void setCommitter(CommitAuthor committer) { this.committer = committer; }

    // Helper methods to get commit info from nested object
    public String getMessage() {
        return commitDetails != null ? commitDetails.getMessage() : null;
    }

    public LocalDateTime getCommitDate() {
        return commitDetails != null && commitDetails.getCommitter() != null 
            ? commitDetails.getCommitter().getDate() : null;
    }

    public String getCommitAuthorName() {
        return commitDetails != null && commitDetails.getAuthor() != null 
            ? commitDetails.getAuthor().getName() : null;
    }

    public String getCommitAuthorEmail() {
        return commitDetails != null && commitDetails.getAuthor() != null 
            ? commitDetails.getAuthor().getEmail() : null;
    }

    @Override
    public String toString() {
        return "Commit{" +
                "sha='" + sha + '\'' +
                ", htmlUrl='" + htmlUrl + '\'' +
                ", message='" + getMessage() + '\'' +
                ", author='" + getCommitAuthorName() + '\'' +
                ", date=" + getCommitDate() +
                '}';
    }
} 