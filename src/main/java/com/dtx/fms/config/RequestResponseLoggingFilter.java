package com.dtx.fms.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.UUID;

@Slf4j
public class RequestResponseLoggingFilter extends OncePerRequestFilter {
    private static final int MAX_PAYLOAD_LENGTH = 10000;

    private final ObjectMapper objectMapper;

    public RequestResponseLoggingFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        ContentCachingRequestWrapper cachedRequest =
                request instanceof ContentCachingRequestWrapper ?
                        (ContentCachingRequestWrapper) request :
                        new ContentCachingRequestWrapper(request);

        ContentCachingResponseWrapper cachedResponse =
                response instanceof ContentCachingResponseWrapper ?
                        (ContentCachingResponseWrapper) response :
                        new ContentCachingResponseWrapper(response);

        String correlationId = generateCorrelationId();

        try {
            filterChain.doFilter(cachedRequest, cachedResponse);
            logRequest(cachedRequest, correlationId);
            logResponse(cachedResponse, correlationId);
            cachedResponse.copyBodyToResponse();
        } catch (Exception e) {
            log.error("Error in filter chain", e);
            throw e;
        }
    }

    private String generateCorrelationId() {
        return "REQ-" + System.currentTimeMillis() + "-" + Math.abs(UUID.randomUUID().getLeastSignificantBits() % 10000);
    }

    private void logRequest(ContentCachingRequestWrapper request, String correlationId) {
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("--->request [").append(correlationId).append("] ")
                .append(request.getMethod()).append(" ")
                .append(getFullRequestUrl(request)).append("\n");

        String payload = getRequestPayload(request);
        if (!payload.isEmpty()) {
            logBuilder.append("payload ").append(payload);
        }

        log.info(logBuilder.toString());
    }

    private void logResponse(ContentCachingResponseWrapper response, String correlationId) {
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("<---response [").append(correlationId).append("] ")
                .append("Status: ").append(response.getStatus()).append("\n");

        String payload = getResponsePayload(response);
        if (!payload.isEmpty()) {
            logBuilder.append("payload: ").append(payload);
        } else {
            logBuilder.append("payload: [empty or not cached]");
        }

        log.info(logBuilder.toString());
    }

    private String getFullRequestUrl(HttpServletRequest request) {
        StringBuilder url = new StringBuilder(request.getRequestURL());
        String queryString = request.getQueryString();
        if (queryString != null) {
            url.append("?").append(queryString);
        }
        return url.toString();
    }

    private String getRequestPayload(ContentCachingRequestWrapper request) {
        byte[] content = request.getContentAsByteArray();
        if (content.length == 0) {
            return "";
        }

        if (request.getContentType() != null && request.getContentType().contains("multipart")) {
            return "[multipart content]";
        }

        return extractContent(content, request.getCharacterEncoding(), true);
    }

    private String getResponsePayload(ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        if (content.length == 0) {
            // Try to get content type and status for debugging
            String contentType = response.getContentType();
            int status = response.getStatus();
            return String.format("[empty content - status: %d, content-type: %s]", status, contentType);
        }

        return extractContent(content, response.getCharacterEncoding(), true);
    }

    private String extractContent(byte[] content, String encoding, boolean prettyPrint) {
        if (encoding == null) {
            encoding = "UTF-8";
        }

        try {
            int length = Math.min(content.length, MAX_PAYLOAD_LENGTH);
            String contentString = new String(content, 0, length, encoding);

            // Format JSON if applicable
            if (prettyPrint && contentString.trim().startsWith("{")) {
                try {
                    Object json = objectMapper.readValue(contentString, Object.class);
                    return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
                } catch (Exception e) {
                    return contentString;
                }
            }

            return contentString;
        } catch (UnsupportedEncodingException e) {
            log.warn("Unsupported encoding: {}", encoding);
            return "[Content with unsupported encoding]";
        }
    }
}
