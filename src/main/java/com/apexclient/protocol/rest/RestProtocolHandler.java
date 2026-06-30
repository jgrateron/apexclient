package com.apexclient.protocol.rest;

import com.apexclient.protocol.ProtocolException;
import com.apexclient.protocol.ProtocolHandler;
import com.apexclient.protocol.ProtocolRequest;
import com.apexclient.protocol.model.ProtocolResponse;
import com.apexclient.protocol.model.TimingBreakdown;
import com.apexclient.variable.VariableResolver;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

@Component
public class RestProtocolHandler implements ProtocolHandler {

    private static final Logger log = LoggerFactory.getLogger(RestProtocolHandler.class);
    private static final int MAX_BODY_LOG_CHARS = 2000;

    private final OkHttpClient httpClient;
    private final RestTimingEventListener timingEventListener;
    private final VariableResolver variableResolver;
    private final ObjectMapper objectMapper;

    public RestProtocolHandler(OkHttpClient httpClient,
                                RestTimingEventListener timingEventListener,
                                VariableResolver variableResolver,
                                ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.timingEventListener = timingEventListener;
        this.variableResolver = variableResolver;
        this.objectMapper = objectMapper;
    }

    @Override
    public ProtocolResponse execute(ProtocolRequest request) throws ProtocolException {
        // Resolve variables in URL
        String url = variableResolver.resolve(request.getUrl());

        // Parse headers from JSON
        List<KeyValue> headers = parseKeyValues(request.getHeadersJson());
        for (KeyValue kv : headers) {
            kv.value = variableResolver.resolve(kv.value);
        }

        // Parse query params from JSON
        List<KeyValue> queryParams = parseKeyValues(request.getQueryParamsJson());

        // Build URL with query params
        HttpUrl.Builder urlBuilder = Objects.requireNonNull(HttpUrl.parse(url)).newBuilder();
        if (queryParams != null) {
            for (KeyValue qp : queryParams) {
                if (qp.enabled) {
                    urlBuilder.addQueryParameter(qp.key, variableResolver.resolve(qp.value));
                }
            }
        }

        // Build request body
        RequestBody body = null;
        String bodyType = request.getBodyType() != null ? request.getBodyType().toUpperCase() : "NONE";
        String bodyContent = request.getBody();

        if (!"NONE".equals(bodyType) && bodyContent != null && !bodyContent.isEmpty()) {
            String resolved = variableResolver.resolve(bodyContent);
            switch (bodyType) {
                case "JSON":
                    body = RequestBody.create(resolved, MediaType.parse("application/json"));
                    break;
                case "RAW":
                    body = RequestBody.create(resolved, MediaType.parse("text/plain"));
                    break;
                case "GRAPHQL_QUERY":
                    body = RequestBody.create(resolved, MediaType.parse("application/json"));
                    break;
                default:
                    body = RequestBody.create(resolved, MediaType.parse("application/octet-stream"));
            }
        }

        // Build OkHttp request
        String method = request.getMethod() != null ? request.getMethod().toUpperCase() : "GET";
        Request.Builder reqBuilder = new Request.Builder().url(urlBuilder.build());

        // Set method and body
        if (List.of("POST", "PUT", "PATCH").contains(method) && body != null) {
            reqBuilder.method(method, body);
        } else if (List.of("POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS").contains(method)) {
            reqBuilder.method(method, body != null ? body :
                    RequestBody.create("", MediaType.parse("text/plain")));
        } else {
            reqBuilder.get();
        }

        // Add headers
        for (KeyValue kv : headers) {
            if (kv.enabled) {
                reqBuilder.addHeader(kv.key, kv.value);
            }
        }

        // Auto-set Content-Type based on body type if not already present
        boolean hasContentType = headers.stream()
                .anyMatch(kv -> kv.enabled && "content-type".equalsIgnoreCase(kv.key));
        if (!hasContentType && body != null) {
            var mediaType = body.contentType();
            if (mediaType != null) {
                reqBuilder.addHeader("Content-Type", mediaType.toString());
                log.debug("Auto-added Content-Type: {}", mediaType);
            }
        }

        // ═══════════════════════════════════════════════════════════
        // LOG: Outgoing Request
        // ═══════════════════════════════════════════════════════════
        log.info("");
        log.info("╔══════════════════════════════════════════════════════════════╗");
        log.info("║  ➤ OUTGOING REQUEST                                         ║");
        log.info("╠══════════════════════════════════════════════════════════════╣");
        log.info("║  Method:  {}", padRight(method, 52) + "║");
        log.info("║  URL:     {}", padRight(urlBuilder.build().toString(), 52) + "║");
        log.info("╠══════════════════════════════════════════════════════════════╣");
        log.info("║  REQUEST HEADERS                                            ║");
        for (KeyValue kv : headers) {
            if (kv.enabled) {
                String headerLine = kv.key + ": " + maskSensitive(kv.key, kv.value);
                log.info("║    {}", padRight(headerLine, 56) + "║");
            }
        }
        log.info("╠══════════════════════════════════════════════════════════════╣");
        log.info("║  REQUEST BODY (type: {})                              ║", padRight(bodyType, 43));
        if (bodyContent != null && !bodyContent.isEmpty()) {
            String[] bodyLines = bodyContent.split("\n");
            for (int i = 0; i < Math.min(bodyLines.length, 30); i++) {
                log.info("║    {}", padRight(bodyLines[i], 56) + "║");
            }
            if (bodyLines.length > 30) {
                log.info("║    ... ({} more lines)                                   ║", bodyLines.length - 30);
            }
        } else {
            log.info("║    (empty)                                                  ║");
        }
        log.info("╚══════════════════════════════════════════════════════════════╝");

        // Execute
        long startNanos = System.nanoTime();
        try (Response response = httpClient.newCall(reqBuilder.build()).execute()) {
            long totalMs = (System.nanoTime() - startNanos) / 1_000_000;

            // Read response
            String responseBody = response.body() != null ? response.body().string() : "";

            // Serialize response headers
            Map<String, String> respHeadersMap = new LinkedHashMap<>();
            response.headers().forEach(pair -> respHeadersMap.put(pair.getFirst(), pair.getSecond()));

            // Get timing from event listener
            TimingBreakdown timing = timingEventListener.getLastTiming();
            if (timing == null) {
                timing = new TimingBreakdown();
                timing.setTotalMs(totalMs);
            }

            // ═══════════════════════════════════════════════════════════
            // LOG: Incoming Response
            // ═══════════════════════════════════════════════════════════
            String statusLine = response.code() + " " + response.message();
            log.info("");
            log.info("╔══════════════════════════════════════════════════════════════╗");
            log.info("║  ➤ INCOMING RESPONSE                                        ║");
            log.info("╠══════════════════════════════════════════════════════════════╣");
            log.info("║  Status:  {}", padRight(statusLine, 52) + "║");
            log.info("║  Time:    {}", padRight(totalMs + " ms", 52) + "║");
            log.info("║  Size:    {}", padRight(formatBytes(responseBody.length()), 52) + "║");
            log.info("╠══════════════════════════════════════════════════════════════╣");
            log.info("║  TIMING BREAKDOWN                                           ║");
            log.info("║    DNS Lookup:      {} ms", padRight(String.valueOf(timing.getDnsMs()), 38) + "║");
            log.info("║    TCP Connect:     {} ms", padRight(String.valueOf(timing.getTcpMs()), 38) + "║");
            if (timing.getTlsMs() > 0) {
                log.info("║    TLS Handshake:   {} ms", padRight(String.valueOf(timing.getTlsMs()), 38) + "║");
                log.info("║    TLS Version:     {}", padRight(timing.getTlsVersion(), 38) + "║");
                log.info("║    TLS Cipher:      {}", padRight(timing.getTlsCipher(), 38) + "║");
            }
            log.info("║    TTFB (wait):     {} ms", padRight(String.valueOf(timing.getTtfbMs()), 38) + "║");
            log.info("║    Content Trasfer: {} ms", padRight(String.valueOf(timing.getContentTransferMs()), 38) + "║");
            log.info("║    ──────────────────────────────────────                    ║");
            log.info("║    TOTAL:           {} ms", padRight(String.valueOf(timing.getTotalMs() != 0 ? timing.getTotalMs() : totalMs), 38) + "║");
            log.info("╠══════════════════════════════════════════════════════════════╣");
            log.info("║  RESPONSE HEADERS                                           ║");
            respHeadersMap.forEach((k, v) -> {
                String hLine = k + ": " + maskSensitive(k, v);
                if (hLine.length() > 56) hLine = hLine.substring(0, 53) + "...";
                log.info("║    {}", padRight(hLine, 56) + "║");
            });
            log.info("╠══════════════════════════════════════════════════════════════╣");
            log.info("║  RESPONSE BODY ({} chars)                             ║", padRight(String.valueOf(responseBody.length()), 42));
            if (!responseBody.isEmpty()) {
                String bodyPreview = responseBody.length() > MAX_BODY_LOG_CHARS
                        ? responseBody.substring(0, MAX_BODY_LOG_CHARS) + "\n... [TRUNCATED]"
                        : responseBody;
                String[] bodyLines = bodyPreview.split("\n");
                for (int i = 0; i < Math.min(bodyLines.length, 30); i++) {
                    log.info("║    {}", padRight(bodyLines[i], 56) + "║");
                }
            } else {
                log.info("║    (empty body)                                             ║");
            }
            log.info("╚══════════════════════════════════════════════════════════════╝");
            log.info("");

            ProtocolResponse protoResp = new ProtocolResponse();
            protoResp.setStatusCode(response.code());
            protoResp.setStatusText(response.message());
            protoResp.setHeaders(toJson(respHeadersMap));
            protoResp.setBody(responseBody);
            protoResp.setResponseTimeMs(totalMs);
            protoResp.setResponseSizeBytes(responseBody.length());
            protoResp.setTiming(timing);
            protoResp.setProtocol("REST");
            return protoResp;
        } catch (IOException e) {
            log.error("");
            log.error("╔══════════════════════════════════════════════════════════════╗");
            log.error("║  ➤ REQUEST FAILED                                           ║");
            log.error("╠══════════════════════════════════════════════════════════════╣");
            log.error("║  Error: {}", padRight(e.getMessage(), 52) + "║");
            log.error("╚══════════════════════════════════════════════════════════════╝");
            log.error("");

            ProtocolResponse errorResp = new ProtocolResponse();
            errorResp.setStatusCode(0);
            errorResp.setStatusText("Error");
            errorResp.setErrorMessage(e.getMessage());
            errorResp.setProtocol("REST");
            return errorResp;
        }
    }

    private List<KeyValue> parseKeyValues(String json) {
        if (json == null || json.isEmpty() || "[]".equals(json)) return new ArrayList<>();
        try {
            return objectMapper.readValue(json, new TypeReference<List<KeyValue>>() {});
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }

    private String padRight(String s, int n) {
        if (s == null) s = "null";
        if (s.length() >= n) return s.substring(0, n);
        return s + " ".repeat(n - s.length());
    }

    private String formatBytes(long bytes) {
        if (bytes <= 0) return "0 B";
        String[] units = {"B", "KB", "MB", "GB"};
        int i = (int) (Math.log(bytes) / Math.log(1024));
        if (i >= units.length) i = units.length - 1;
        return String.format("%.1f %s", bytes / Math.pow(1024, i), units[i]);
    }

    // ─────────────────────────────────────────────
    // Sensitive header masking
    // ─────────────────────────────────────────────

    private static final Set<String> SENSITIVE_HEADERS = Set.of(
        "authorization", "proxy-authorization",
        "cookie", "set-cookie",
        "x-api-key", "api-key", "apikey",
        "x-auth-token", "x-access-token",
        "x-csrf-token", "csrf-token",
        "x-amz-security-token"
    );

    static boolean isSensitiveHeader(String headerName) {
        if (headerName == null) return false;
        String lower = headerName.toLowerCase().trim();
        // Match exact names or patterns
        return SENSITIVE_HEADERS.contains(lower)
            || lower.endsWith("-token")
            || lower.endsWith("-key")
            || lower.endsWith("-secret")
            || lower.startsWith("x-auth-");
    }

    static String maskSensitive(String headerName, String value) {
        if (value == null || value.isEmpty()) return "";
        if (!isSensitiveHeader(headerName)) return value;
        if (value.length() <= 8) return "********";
        // Show first 3 and last 3 chars, mask middle
        return value.substring(0, 3) + "***" + value.substring(value.length() - 3);
    }

    public static class KeyValue {
        public String key;
        public String value;
        public boolean enabled = true;

        public KeyValue() {}
        public KeyValue(String key, String value, boolean enabled) {
            this.key = key;
            this.value = value;
            this.enabled = enabled;
        }
    }
}
