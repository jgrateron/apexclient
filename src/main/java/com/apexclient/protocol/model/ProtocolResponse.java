package com.apexclient.protocol.model;

import java.util.Map;

public class ProtocolResponse {

    private int statusCode;
    private String statusText;
    private String headers;       // JSON string of response headers
    private String body;
    private long responseTimeMs;
    private long responseSizeBytes;
    private TimingBreakdown timing;
    private String protocol;      // "REST", "GRAPHQL", etc.
    private String errorMessage;
    private Map<String, Object> metadata;

    public ProtocolResponse() {}

    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }

    public String getStatusText() { return statusText; }
    public void setStatusText(String statusText) { this.statusText = statusText; }

    public String getHeaders() { return headers; }
    public void setHeaders(String headers) { this.headers = headers; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public long getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(long responseTimeMs) { this.responseTimeMs = responseTimeMs; }

    public long getResponseSizeBytes() { return responseSizeBytes; }
    public void setResponseSizeBytes(long responseSizeBytes) { this.responseSizeBytes = responseSizeBytes; }

    public TimingBreakdown getTiming() { return timing; }
    public void setTiming(TimingBreakdown timing) { this.timing = timing; }

    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
}
