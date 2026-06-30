package com.apexclient.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "saved_request")
public class SavedRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "collection_id", nullable = false)
    private Long collectionId;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 20)
    private String method = "GET";

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(length = 20)
    private String protocol = "REST";

    @Column(name = "headers_json", columnDefinition = "TEXT DEFAULT '[]'")
    private String headersJson = "[]";

    @Column(name = "query_params_json", columnDefinition = "TEXT DEFAULT '[]'")
    private String queryParamsJson = "[]";

    @Column(name = "path_vars_json", columnDefinition = "TEXT DEFAULT '[]'")
    private String pathVarsJson = "[]";

    @Column(name = "body_type", length = 30)
    private String bodyType = "NONE";

    @JsonProperty("body")
    @Column(name = "body_content", columnDefinition = "TEXT")
    private String bodyContent;

    @Column(name = "form_data_json", columnDefinition = "TEXT")
    private String formDataJson;

    @Column(name = "binary_file_path")
    private String binaryFilePath;

    @Column(name = "auth_profile_id")
    private Long authProfileId;

    @Column(name = "auth_type_override", length = 30)
    private String authTypeOverride;

    @Column(name = "pre_request_script", columnDefinition = "TEXT")
    private String preRequestScript;

    @Column(name = "test_script", columnDefinition = "TEXT")
    private String testScript;

    @Column(name = "follow_redirects", nullable = false)
    private Boolean followRedirects = true;

    @Column(name = "timeout_ms", nullable = false)
    private Integer timeoutMs = 30000;

    @Column(name = "verify_ssl", nullable = false)
    private Boolean verifySsl = true;

    @Column(name = "encode_url", nullable = false)
    private Boolean encodeUrl = true;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Getters/Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCollectionId() { return collectionId; }
    public void setCollectionId(Long collectionId) { this.collectionId = collectionId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }
    public String getHeadersJson() { return headersJson; }
    public void setHeadersJson(String headersJson) { this.headersJson = headersJson; }
    public String getQueryParamsJson() { return queryParamsJson; }
    public void setQueryParamsJson(String queryParamsJson) { this.queryParamsJson = queryParamsJson; }
    public String getPathVarsJson() { return pathVarsJson; }
    public void setPathVarsJson(String pathVarsJson) { this.pathVarsJson = pathVarsJson; }
    public String getBodyType() { return bodyType; }
    public void setBodyType(String bodyType) { this.bodyType = bodyType; }
    public String getBodyContent() { return bodyContent; }
    public void setBodyContent(String bodyContent) { this.bodyContent = bodyContent; }
    public String getFormDataJson() { return formDataJson; }
    public void setFormDataJson(String formDataJson) { this.formDataJson = formDataJson; }
    public String getBinaryFilePath() { return binaryFilePath; }
    public void setBinaryFilePath(String binaryFilePath) { this.binaryFilePath = binaryFilePath; }
    public Long getAuthProfileId() { return authProfileId; }
    public void setAuthProfileId(Long authProfileId) { this.authProfileId = authProfileId; }
    public String getAuthTypeOverride() { return authTypeOverride; }
    public void setAuthTypeOverride(String authTypeOverride) { this.authTypeOverride = authTypeOverride; }
    public String getPreRequestScript() { return preRequestScript; }
    public void setPreRequestScript(String preRequestScript) { this.preRequestScript = preRequestScript; }
    public String getTestScript() { return testScript; }
    public void setTestScript(String testScript) { this.testScript = testScript; }
    public Boolean getFollowRedirects() { return followRedirects; }
    public void setFollowRedirects(Boolean followRedirects) { this.followRedirects = followRedirects; }
    public Integer getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(Integer timeoutMs) { this.timeoutMs = timeoutMs; }
    public Boolean getVerifySsl() { return verifySsl; }
    public void setVerifySsl(Boolean verifySsl) { this.verifySsl = verifySsl; }
    public Boolean getEncodeUrl() { return encodeUrl; }
    public void setEncodeUrl(Boolean encodeUrl) { this.encodeUrl = encodeUrl; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PreUpdate
    void onUpdate() { this.updatedAt = LocalDateTime.now(); }
}
