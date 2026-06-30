package com.apexclient.protocol;

import com.apexclient.protocol.model.ProtocolResponse;

public class ProtocolRequest {

    private String url;
    private String method;
    private String body;
    private String bodyType;
    private String headersJson;    // JSON array of {key, value, enabled}
    private String queryParamsJson; // JSON array of {key, value, enabled}
    private long timeoutMs = 30000;
    private boolean followRedirects = true;
    private boolean verifySsl = true;
    private Long authProfileId;
    private Long proxyConfigId;

    // Protocol-specific fields
    private String graphqlQuery;
    private String graphqlVariables;
    private String grpcServiceName;
    private String grpcMethodName;
    private String wsMessage;
    private String soapAction;

    public ProtocolRequest() {}

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getBodyType() { return bodyType; }
    public void setBodyType(String bodyType) { this.bodyType = bodyType; }

    public String getHeadersJson() { return headersJson; }
    public void setHeadersJson(String headersJson) { this.headersJson = headersJson; }

    public String getQueryParamsJson() { return queryParamsJson; }
    public void setQueryParamsJson(String queryParamsJson) { this.queryParamsJson = queryParamsJson; }

    public long getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(long timeoutMs) { this.timeoutMs = timeoutMs; }

    public boolean isFollowRedirects() { return followRedirects; }
    public void setFollowRedirects(boolean followRedirects) { this.followRedirects = followRedirects; }

    public boolean isVerifySsl() { return verifySsl; }
    public void setVerifySsl(boolean verifySsl) { this.verifySsl = verifySsl; }

    public Long getAuthProfileId() { return authProfileId; }
    public void setAuthProfileId(Long authProfileId) { this.authProfileId = authProfileId; }

    public Long getProxyConfigId() { return proxyConfigId; }
    public void setProxyConfigId(Long proxyConfigId) { this.proxyConfigId = proxyConfigId; }

    public String getGraphqlQuery() { return graphqlQuery; }
    public void setGraphqlQuery(String graphqlQuery) { this.graphqlQuery = graphqlQuery; }

    public String getGraphqlVariables() { return graphqlVariables; }
    public void setGraphqlVariables(String graphqlVariables) { this.graphqlVariables = graphqlVariables; }

    public String getGrpcServiceName() { return grpcServiceName; }
    public void setGrpcServiceName(String grpcServiceName) { this.grpcServiceName = grpcServiceName; }

    public String getGrpcMethodName() { return grpcMethodName; }
    public void setGrpcMethodName(String grpcMethodName) { this.grpcMethodName = grpcMethodName; }

    public String getWsMessage() { return wsMessage; }
    public void setWsMessage(String wsMessage) { this.wsMessage = wsMessage; }

    public String getSoapAction() { return soapAction; }
    public void setSoapAction(String soapAction) { this.soapAction = soapAction; }
}
