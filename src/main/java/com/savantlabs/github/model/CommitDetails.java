package com.savantlabs.github.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * POJO representing the nested commit details from GitHub API
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommitDetails {
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("author")
    private GitUser author;
    
    @JsonProperty("committer")
    private GitUser committer;
    
    @JsonProperty("tree")
    private Tree tree;
    
    @JsonProperty("comment_count")
    private Integer commentCount;

    // Constructors
    public CommitDetails() {}

    public CommitDetails(String message, GitUser author, GitUser committer, Tree tree, Integer commentCount) {
        this.message = message;
        this.author = author;
        this.committer = committer;
        this.tree = tree;
        this.commentCount = commentCount;
    }

    // Getters and Setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public GitUser getAuthor() { return author; }
    public void setAuthor(GitUser author) { this.author = author; }

    public GitUser getCommitter() { return committer; }
    public void setCommitter(GitUser committer) { this.committer = committer; }

    public Tree getTree() { return tree; }
    public void setTree(Tree tree) { this.tree = tree; }

    public Integer getCommentCount() { return commentCount; }
    public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }

    @Override
    public String toString() {
        return "CommitDetails{" +
                "message='" + message + '\'' +
                ", author=" + author +
                ", committer=" + committer +
                ", commentCount=" + commentCount +
                '}';
    }
} 