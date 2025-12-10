package com.savantlabs.github.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * POJO representing a GitHub repository owner (user or organization)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Owner {
    
    @JsonProperty("id")
    private Long id;
    
    @JsonProperty("login")
    private String login;
    
    @JsonProperty("avatar_url")
    private String avatarUrl;
    
    @JsonProperty("html_url")
    private String htmlUrl;
    
    @JsonProperty("type")
    private String type;
    
    @JsonProperty("site_admin")
    private Boolean siteAdmin;

    // Constructors
    public Owner() {}

    public Owner(Long id, String login, String avatarUrl, String htmlUrl, String type, Boolean siteAdmin) {
        this.id = id;
        this.login = login;
        this.avatarUrl = avatarUrl;
        this.htmlUrl = htmlUrl;
        this.type = type;
        this.siteAdmin = siteAdmin;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getHtmlUrl() { return htmlUrl; }
    public void setHtmlUrl(String htmlUrl) { this.htmlUrl = htmlUrl; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Boolean getSiteAdmin() { return siteAdmin; }
    public void setSiteAdmin(Boolean siteAdmin) { this.siteAdmin = siteAdmin; }

    @Override
    public String toString() {
        return "Owner{" +
                "id=" + id +
                ", login='" + login + '\'' +
                ", avatarUrl='" + avatarUrl + '\'' +
                ", htmlUrl='" + htmlUrl + '\'' +
                ", type='" + type + '\'' +
                ", siteAdmin=" + siteAdmin +
                '}';
    }
} 