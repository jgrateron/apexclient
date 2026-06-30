package com.apexclient.request;

import com.apexclient.request.RequestService.RequestSendResult;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/api/v1")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @GetMapping("/collections/{collectionId}/requests")
    @ResponseBody
    public List<SavedRequest> list(@PathVariable Long collectionId) {
        return requestService.findByCollectionId(collectionId);
    }

    @PostMapping("/collections/{collectionId}/requests")
    @ResponseBody
    public SavedRequest create(@PathVariable Long collectionId, @RequestBody SavedRequest request) {
        return requestService.create(collectionId, request);
    }

    @HxRequest
    @GetMapping("/requests/{id}")
    public String getHx(@PathVariable Long id, Model model) {
        SavedRequest req = requestService.getById(id);
        model.addAttribute("currentRequest", req);
        return "layout/fragments/request-builder :: request-builder";
    }

    @GetMapping("/requests/{id}/json")
    @ResponseBody
    public SavedRequest getJson(@PathVariable Long id) {
        return requestService.getById(id);
    }

    @PutMapping("/requests/{id}")
    @ResponseBody
    public SavedRequest update(@PathVariable Long id, @RequestBody Map<String, Object> fields) {
        return requestService.updatePartial(id, fields);
    }

    @DeleteMapping("/requests/{id}")
    @ResponseBody
    public void delete(@PathVariable Long id) {
        requestService.delete(id);
    }

    @PostMapping("/requests/{id}/duplicate")
    @ResponseBody
    public SavedRequest duplicate(@PathVariable Long id) {
        return requestService.duplicate(id);
    }

    /**
     * Send a saved request by ID. Returns the response-viewer fragment.
     */
    @HxRequest
    @PostMapping("/requests/{id}/send")
    public String send(@PathVariable Long id, Model model) {
        RequestSendResult result = requestService.send(id);
        model.addAttribute("lastResponse", result.getResponse());
        model.addAttribute("lastHistory", result.getHistory());
        return "layout/fragments/response-viewer :: response-viewer";
    }

    /**
     * Send an ad-hoc request. Returns full request + response data as JSON
     * so the frontend can render response viewer AND debug console traffic.
     */
    @PostMapping("/requests/send-adhoc")
    @ResponseBody
    public Map<String, Object> sendAdHoc(@RequestBody SavedRequest request) {
        RequestSendResult result = requestService.sendAdHoc(request);

        // Build the REQUEST info (what was actually sent after resolution)
        Map<String, Object> requestInfo = new LinkedHashMap<>();
        requestInfo.put("method", request.getMethod());
        requestInfo.put("url", request.getUrl());
        requestInfo.put("headers", parseJsonSafely(request.getHeadersJson()));
        requestInfo.put("body", request.getBodyContent());
        requestInfo.put("bodyType", request.getBodyType());

        // Build the RESPONSE info
        Map<String, Object> responseInfo = new LinkedHashMap<>();
        responseInfo.put("statusCode", result.getResponse().getStatusCode());
        responseInfo.put("statusText", result.getResponse().getStatusText());
        responseInfo.put("headers", parseJsonSafely(result.getResponse().getHeaders()));
        responseInfo.put("body", result.getResponse().getBody());
        responseInfo.put("responseTimeMs", result.getResponse().getResponseTimeMs());
        responseInfo.put("responseSizeBytes", result.getResponse().getResponseSizeBytes());
        responseInfo.put("errorMessage", result.getResponse().getErrorMessage());

        // Timing breakdown
        Map<String, Object> timing = new LinkedHashMap<>();
        if (result.getResponse().getTiming() != null) {
            var t = result.getResponse().getTiming();
            timing.put("dnsMs", t.getDnsMs());
            timing.put("tcpMs", t.getTcpMs());
            timing.put("tlsMs", t.getTlsMs());
            timing.put("ttfbMs", t.getTtfbMs());
            timing.put("contentTransferMs", t.getContentTransferMs());
            timing.put("totalMs", t.getTotalMs());
            timing.put("tlsVersion", t.getTlsVersion());
            timing.put("tlsCipher", t.getTlsCipher());
        }

        Map<String, Object> fullResponse = new LinkedHashMap<>();
        fullResponse.put("request", requestInfo);
        fullResponse.put("response", responseInfo);
        fullResponse.put("timing", timing);
        fullResponse.put("historyId", result.getHistory().getId());

        return fullResponse;
    }

    private Object parseJsonSafely(String json) {
        if (json == null || json.isEmpty()) return List.of();
        try {
            // Try to parse as JSON object or array
            if (json.trim().startsWith("{")) {
                return new com.fasterxml.jackson.databind.ObjectMapper().readValue(json, Map.class);
            }
            if (json.trim().startsWith("[")) {
                return new com.fasterxml.jackson.databind.ObjectMapper().readValue(json, List.class);
            }
        } catch (Exception ignored) {}
        return json; // Return raw string if not parseable
    }
}
