package com.apexclient.history;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "request_history")
public class RequestHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "saved_request_id")
    private Long savedRequestId;

    @Column(nullable = false, length = 20)
    private String method;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(length = 20)
    private String protocol = "REST";

    @Column(name = "request_headers_json", columnDefinition = "TEXT")
    private String requestHeadersJson;

    @Column(name = "request_body", columnDefinition = "TEXT")
    private String requestBody;

    @Column(name = "response_status")
    private Integer responseStatus;

    @Column(name = "response_headers_json", columnDefinition = "TEXT")
    private String responseHeadersJson;

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "response_time_ms")
    private Long responseTimeMs;

    @Column(name = "response_size_bytes")
    private Long responseSizeBytes;

    @Column(name = "timing_dns_ms")
    private Long timingDnsMs;

    @Column(name = "timing_tcp_ms")
    private Long timingTcpMs;

    @Column(name = "timing_tls_ms")
    private Long timingTlsMs;

    @Column(name = "timing_ttfb_ms")
    private Long timingTtfbMs;

    @Column(name = "timing_content_ms")
    private Long timingContentMs;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSavedRequestId() { return savedRequestId; }
    public void setSavedRequestId(Long savedRequestId) { this.savedRequestId = savedRequestId; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }
    public String getRequestHeadersJson() { return requestHeadersJson; }
    public void setRequestHeadersJson(String requestHeadersJson) { this.requestHeadersJson = requestHeadersJson; }
    public String getRequestBody() { return requestBody; }
    public void setRequestBody(String requestBody) { this.requestBody = requestBody; }
    public Integer getResponseStatus() { return responseStatus; }
    public void setResponseStatus(Integer responseStatus) { this.responseStatus = responseStatus; }
    public String getResponseHeadersJson() { return responseHeadersJson; }
    public void setResponseHeadersJson(String responseHeadersJson) { this.responseHeadersJson = responseHeadersJson; }
    public String getResponseBody() { return responseBody; }
    public void setResponseBody(String responseBody) { this.responseBody = responseBody; }
    public Long getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(Long responseTimeMs) { this.responseTimeMs = responseTimeMs; }
    public Long getResponseSizeBytes() { return responseSizeBytes; }
    public void setResponseSizeBytes(Long responseSizeBytes) { this.responseSizeBytes = responseSizeBytes; }
    public Long getTimingDnsMs() { return timingDnsMs; }
    public void setTimingDnsMs(Long timingDnsMs) { this.timingDnsMs = timingDnsMs; }
    public Long getTimingTcpMs() { return timingTcpMs; }
    public void setTimingTcpMs(Long timingTcpMs) { this.timingTcpMs = timingTcpMs; }
    public Long getTimingTlsMs() { return timingTlsMs; }
    public void setTimingTlsMs(Long timingTlsMs) { this.timingTlsMs = timingTlsMs; }
    public Long getTimingTtfbMs() { return timingTtfbMs; }
    public void setTimingTtfbMs(Long timingTtfbMs) { this.timingTtfbMs = timingTtfbMs; }
    public Long getTimingContentMs() { return timingContentMs; }
    public void setTimingContentMs(Long timingContentMs) { this.timingContentMs = timingContentMs; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
}
