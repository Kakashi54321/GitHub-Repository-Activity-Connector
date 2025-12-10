package com.savantlabs.github.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * POJO representing a Git tree object
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Tree {
    
    @JsonProperty("sha")
    private String sha;
    
    @JsonProperty("url")
    private String url;

    // Constructors
    public Tree() {}

    public Tree(String sha, String url) {
        this.sha = sha;
        this.url = url;
    }

    // Getters and Setters
    public String getSha() { return sha; }
    public void setSha(String sha) { this.sha = sha; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    @Override
    public String toString() {
        return "Tree{" +
                "sha='" + sha + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
} 