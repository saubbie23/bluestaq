package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Envelope returned by every endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse {

    /** HTTP method and URI that was called. */
    private String endPoint;

    /** HTTP response code as a string (e.g. "200", "500"). */
    private String code;

    /** Result from the service layer, null on error. */
    private Object content;

    /** Error message(s) from the service layer, null on success. */
    private Object errorContent;
}
