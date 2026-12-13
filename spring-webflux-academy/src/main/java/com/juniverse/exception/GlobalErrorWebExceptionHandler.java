package com.juniverse.exception;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webflux.autoconfigure.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webflux.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

/**
 * The Class GlobalErrorWebExceptionHandler.
 *
 * @author ajuarez
 */
@Component
@Order(-1)
public class GlobalErrorWebExceptionHandler extends AbstractErrorWebExceptionHandler {

    /** Key of the HTTP status in the error attributes and in the response body. */
    private static final String STATUS = "status";

    /** Key of the error message in the response body. */
    private static final String EXCEPTION = "exception";

    /** Key of the moment of the failure in the response body. */
    private static final String TIMESTAMP = "timestamp";

    /**
     * Creates the handler and configures it with the server message writers.
     *
     * @param errorAttributes the error attributes
     * @param webProperties the web properties, source of the static resources settings
     * @param applicationContext the application context
     * @param configurer the configurer
     */
    public GlobalErrorWebExceptionHandler(ErrorAttributes errorAttributes,
            WebProperties webProperties,
            ApplicationContext applicationContext,
            ServerCodecConfigurer configurer) {
        super(errorAttributes, webProperties.getResources(), applicationContext);
        setMessageWriters(configurer.getWriters());
    }

    /**
     * Routes every request that reaches the error handler to {@link #renderErrorResponse(ServerRequest)}.
     *
     * @param errorAttributes the error attributes
     * @return the routing function
     */
    @Override
    protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {
        return RouterFunctions.route(RequestPredicates.all(), this::renderErrorResponse);
    }

    /**
     * Builds the JSON error body (status, message and timestamp) and maps the failure to an HTTP status.
     *
     * @param request the request
     * @return a {@code Mono} that emits the result
     */
    private Mono<ServerResponse> renderErrorResponse(ServerRequest request) {

        Map<String, Object> errorPropertiesMap = getErrorAttributes(request, ErrorAttributeOptions.
                of(ErrorAttributeOptions.Include.STATUS, ErrorAttributeOptions.Include.EXCEPTION));

        final Map<String, Object> mapException = new HashMap<>();

        HttpStatus httpStatus;
        var statusCode = String.valueOf(errorPropertiesMap.get(STATUS));
        Throwable error = getError(request);
        switch (statusCode) {
            case "500" -> {
                httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
                mapException.put(STATUS, httpStatus.value());
                mapException.put(EXCEPTION, error.getMessage());
            }
            case "400" -> {
                httpStatus = HttpStatus.BAD_REQUEST;
                mapException.put(STATUS, httpStatus.value());
                mapException.put(EXCEPTION, badRequestDetail(error));
            }
            default -> {
                httpStatus = HttpStatus.CONFLICT;
                mapException.put(STATUS, statusCode);
                mapException.put(EXCEPTION, unexpectedDetail(error));
            }
        }
        mapException.put(TIMESTAMP, Timestamp.from(Instant.now()).toString());

        return ServerResponse.status(httpStatus)
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(mapException));

    }

    /**
     * Gets the message to report for a 400 Bad Request: the constraint messages when a request
     * parameter is invalid, the message of any other status exception, or a generic text for any
     * other failure.
     *
     * @param error the error
     * @return the detail message
     */
    private static String badRequestDetail(Throwable error) {
        return switch (error) {
            case HandlerMethodValidationException ex -> ex.getAllErrors().stream()
                    .map(MessageSourceResolvable::getDefaultMessage)
                    .collect(Collectors.joining("; "));
            case ResponseStatusException ex -> ex.getReason() != null ? ex.getReason() : ex.getMessage();
            default -> "Incorrect request";
        };
    }

    /**
     * Gets the message to report for any other status: the exception message, or a generic
     * text when the failure is not an {@link Exception}.
     *
     * @param error the error
     * @return the detail message
     */
    private static String unexpectedDetail(Throwable error) {
        return switch (error) {
            case Exception ex -> ex.getMessage();
            default -> "Unknown error ";
        };
    }
}
