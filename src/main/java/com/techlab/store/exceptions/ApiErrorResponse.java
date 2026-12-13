// package com.tuapp.ecommerce.exception;
package com.techlab.store.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

/*@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
        boolean ok,
        ErrorBody error,
        Instant timestamp
) {
    public record ErrorBody(
            ErrorCode code,
            String message,
            Object details
    ) {}

    public static ApiErrorResponse of(ErrorCode code, String message, Object details) {
        return new ApiErrorResponse(false, new ErrorBody(code, message, details), Instant.now());
    }
}
*/

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
        boolean ok,
        ErrorCode code,
        String message,
        Object details,
        Instant timestamp
) {

    public static ApiErrorResponse of(ErrorCode code, String message, Object details) {
        return new ApiErrorResponse(false, code, message, details, Instant.now());
    }
}