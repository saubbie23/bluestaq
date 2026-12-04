package com.example.demo.dto;

import lombok.Builder;

/**
 * Envelope returned by every endpoint.
 *
 * @param endPoint     HTTP method and URI that was called
 * @param code         HTTP response code as a string (e.g. "200", "500")
 * @param content      result from the service layer, null on error
 * @param errorContent error message(s) from the service layer, null on success
 */
@Builder
public record ApiResponse(
        String endPoint,
        String code,
        Object content,
        Object errorContent) {
}
