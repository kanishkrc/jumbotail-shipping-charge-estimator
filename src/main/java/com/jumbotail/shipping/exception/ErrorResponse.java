package com.jumbotail.shipping.exception;

import lombok.*;
import java.time.LocalDateTime;

/**
 * Standard error response body for all API errors.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    private int status;
    private String error;
    private String message;
    private LocalDateTime timestamp;
}
