package com.apexclient.auth;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auth_profile")
public class AuthProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workspace_id", nullable = false)
    private Long workspaceId;

    @Column(nullable = false)
    private String name;

    @Column(name = "auth_type", length = 20)
    private String authType = "NONE";

    @Column(name = "basic_username")
    private String basicUsername;

    @Column(name = "basic_password")
    private String basicPassword;

    @Column(name = "bearer_token", columnDefinition = "TEXT")
    private String bearerToken;

    @Column(name = "api_key")
    private String apiKey;

    @Column(name = "api_key_header")
    private String apiKeyHeader = "X-API-Key";

    @Column(name = "api_key_location", length = 20)
    private String apiKeyLocation = "HEADER";

    @Column(name = "oauth2_grant_type", length = 30)
    private String oauth2GrantType;

    @Column(name = "oauth2_token_url")
    private String oauth2TokenUrl;

    @Column(name = "oauth2_authorization_url")
    private String oauth2AuthorizationUrl;

    @Column(name = "oauth2_client_id")
    private String oauth2ClientId;

    @Column(name = "oauth2_client_secret")
    private String oauth2ClientSecret;

    @Column(name = "oauth2_scope")
    private String oauth2Scope;

    @Column(name = "oauth2_access_token", columnDefinition = "TEXT")
    private String oauth2AccessToken;

    @Column(name = "oauth2_refresh_token", columnDefinition = "TEXT")
    private String oauth2RefreshToken;

    @Column(name = "oauth2_token_expires_at")
    private LocalDateTime oauth2TokenExpiresAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWorkspaceId() { return workspaceId; }
    public void setWorkspaceId(Long workspaceId) { this.workspaceId = workspaceId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAuthType() { return authType; }
    public void setAuthType(String authType) { this.authType = authType; }
    public String getBasicUsername() { return basicUsername; }
    public void setBasicUsername(String basicUsername) { this.basicUsername = basicUsername; }
    public String getBasicPassword() { return basicPassword; }
    public void setBasicPassword(String basicPassword) { this.basicPassword = basicPassword; }
    public String getBearerToken() { return bearerToken; }
    public void setBearerToken(String bearerToken) { this.bearerToken = bearerToken; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getApiKeyHeader() { return apiKeyHeader; }
    public void setApiKeyHeader(String apiKeyHeader) { this.apiKeyHeader = apiKeyHeader; }
    public String getApiKeyLocation() { return apiKeyLocation; }
    public void setApiKeyLocation(String apiKeyLocation) { this.apiKeyLocation = apiKeyLocation; }
    public String getOauth2GrantType() { return oauth2GrantType; }
    public void setOauth2GrantType(String oauth2GrantType) { this.oauth2GrantType = oauth2GrantType; }
    public String getOauth2TokenUrl() { return oauth2TokenUrl; }
    public void setOauth2TokenUrl(String oauth2TokenUrl) { this.oauth2TokenUrl = oauth2TokenUrl; }
    public String getOauth2AuthorizationUrl() { return oauth2AuthorizationUrl; }
    public void setOauth2AuthorizationUrl(String oauth2AuthorizationUrl) { this.oauth2AuthorizationUrl = oauth2AuthorizationUrl; }
    public String getOauth2ClientId() { return oauth2ClientId; }
    public void setOauth2ClientId(String oauth2ClientId) { this.oauth2ClientId = oauth2ClientId; }
    public String getOauth2ClientSecret() { return oauth2ClientSecret; }
    public void setOauth2ClientSecret(String oauth2ClientSecret) { this.oauth2ClientSecret = oauth2ClientSecret; }
    public String getOauth2Scope() { return oauth2Scope; }
    public void setOauth2Scope(String oauth2Scope) { this.oauth2Scope = oauth2Scope; }
    public String getOauth2AccessToken() { return oauth2AccessToken; }
    public void setOauth2AccessToken(String oauth2AccessToken) { this.oauth2AccessToken = oauth2AccessToken; }
    public String getOauth2RefreshToken() { return oauth2RefreshToken; }
    public void setOauth2RefreshToken(String oauth2RefreshToken) { this.oauth2RefreshToken = oauth2RefreshToken; }
    public LocalDateTime getOauth2TokenExpiresAt() { return oauth2TokenExpiresAt; }
    public void setOauth2TokenExpiresAt(LocalDateTime oauth2TokenExpiresAt) { this.oauth2TokenExpiresAt = oauth2TokenExpiresAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PreUpdate
    void onUpdate() { this.updatedAt = LocalDateTime.now(); }
}
