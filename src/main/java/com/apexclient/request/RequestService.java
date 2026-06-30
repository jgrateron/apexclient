package com.apexclient.request;

import com.apexclient.history.RequestHistory;
import com.apexclient.history.RequestHistoryRepository;
import com.apexclient.protocol.ProtocolHandler;
import com.apexclient.protocol.ProtocolRequest;
import com.apexclient.protocol.model.ProtocolResponse;
import com.apexclient.protocol.rest.RestProtocolHandler;
import com.apexclient.variable.VariableResolver;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class RequestService {

    private final RequestRepository requestRepository;
    private final RequestHistoryRepository historyRepository;
    private final RestProtocolHandler restProtocolHandler;
    private final VariableResolver variableResolver;
    private final ObjectMapper objectMapper;

    public RequestService(RequestRepository requestRepository,
                          RequestHistoryRepository historyRepository,
                          RestProtocolHandler restProtocolHandler,
                          VariableResolver variableResolver,
                          ObjectMapper objectMapper) {
        this.requestRepository = requestRepository;
        this.historyRepository = historyRepository;
        this.restProtocolHandler = restProtocolHandler;
        this.variableResolver = variableResolver;
        this.objectMapper = objectMapper;
    }

    public List<SavedRequest> findByCollectionId(Long collectionId) {
        return requestRepository.findByCollectionIdOrderBySortOrderAsc(collectionId);
    }

    public SavedRequest getById(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found: " + id));
    }

    public SavedRequest create(Long collectionId, SavedRequest request) {
        request.setCollectionId(collectionId);
        return requestRepository.save(request);
    }

    public SavedRequest update(Long id, SavedRequest updated) {
        return updatePartial(id, objectMapper.convertValue(updated, Map.class));
    }

    /**
     * Update only the fields that were actually provided.
     * Prevents default entity values from overwriting real data.
     */
    @SuppressWarnings("unchecked")
    public SavedRequest updatePartial(Long id, Map<String, Object> fields) {
        SavedRequest existing = getById(id);

        if (fields.containsKey("name")) existing.setName((String) fields.get("name"));
        if (fields.containsKey("description")) existing.setDescription((String) fields.get("description"));
        if (fields.containsKey("method")) existing.setMethod((String) fields.get("method"));
        if (fields.containsKey("url")) existing.setUrl((String) fields.get("url"));
        if (fields.containsKey("headersJson")) existing.setHeadersJson((String) fields.get("headersJson"));
        if (fields.containsKey("queryParamsJson")) existing.setQueryParamsJson((String) fields.get("queryParamsJson"));
        if (fields.containsKey("body")) existing.setBodyContent((String) fields.get("body"));
        if (fields.containsKey("bodyType")) existing.setBodyType((String) fields.get("bodyType"));
        if (fields.containsKey("testScript")) existing.setTestScript((String) fields.get("testScript"));

        return requestRepository.save(existing);
    }

    public void delete(Long id) {
        requestRepository.deleteById(id);
    }

    public SavedRequest duplicate(Long id) {
        SavedRequest original = getById(id);
        SavedRequest copy = new SavedRequest();
        copy.setCollectionId(original.getCollectionId());
        copy.setName(original.getName() + " (copy)");
        copy.setMethod(original.getMethod());
        copy.setUrl(original.getUrl());
        copy.setHeadersJson(original.getHeadersJson());
        copy.setBodyType(original.getBodyType());
        copy.setBodyContent(original.getBodyContent());
        copy.setSortOrder(original.getSortOrder() + 1);
        return requestRepository.save(copy);
    }

    /**
     * Send a saved request by ID. Resolves variables, executes via OkHttp,
     * records history, and returns the response.
     */
    public RequestSendResult send(Long requestId) {
        SavedRequest saved = getById(requestId);
        return executeRequest(saved);
    }

    /**
     * Send an ad-hoc request (not yet saved).
     */
    public RequestSendResult sendAdHoc(SavedRequest adHoc) {
        return executeRequest(adHoc);
    }

    private RequestSendResult executeRequest(SavedRequest request) {
        // Build protocol request
        ProtocolRequest protoReq = new ProtocolRequest();
        protoReq.setUrl(variableResolver.resolve(request.getUrl()));
        protoReq.setMethod(request.getMethod());
        protoReq.setHeadersJson(variableResolver.resolve(request.getHeadersJson()));
        protoReq.setBody(variableResolver.resolve(request.getBodyContent()));
        protoReq.setBodyType(request.getBodyType());
        protoReq.setTimeoutMs(request.getTimeoutMs());
        protoReq.setFollowRedirects(request.getFollowRedirects());

        // Execute
        ProtocolResponse response = restProtocolHandler.execute(protoReq);

        // Record history
        RequestHistory history = new RequestHistory();
        history.setSavedRequestId(request.getId());
        history.setMethod(request.getMethod());
        history.setUrl(request.getUrl());
        history.setRequestHeadersJson(request.getHeadersJson());
        history.setRequestBody(request.getBodyContent());
        history.setResponseStatus(response.getStatusCode());
        history.setResponseHeadersJson(response.getHeaders());
        history.setResponseBody(response.getBody());
        history.setResponseTimeMs(response.getResponseTimeMs());
        history.setResponseSizeBytes(response.getResponseSizeBytes());
        if (response.getTiming() != null) {
            history.setTimingDnsMs(response.getTiming().getDnsMs());
            history.setTimingTcpMs(response.getTiming().getTcpMs());
            history.setTimingTlsMs(response.getTiming().getTlsMs());
            history.setTimingTtfbMs(response.getTiming().getTtfbMs());
            history.setTimingContentMs(response.getTiming().getContentTransferMs());
        }
        history.setErrorMessage(response.getErrorMessage());
        history.setSentAt(LocalDateTime.now());
        history = historyRepository.save(history);

        return new RequestSendResult(history, response);
    }

    public static class RequestSendResult {
        private final RequestHistory history;
        private final ProtocolResponse response;

        public RequestSendResult(RequestHistory history, ProtocolResponse response) {
            this.history = history;
            this.response = response;
        }

        public RequestHistory getHistory() { return history; }
        public ProtocolResponse getResponse() { return response; }
    }
}
