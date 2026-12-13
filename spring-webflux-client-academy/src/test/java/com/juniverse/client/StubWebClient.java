package com.juniverse.client;

import java.util.concurrent.atomic.AtomicReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/** WebClient with a canned response that records the last request.
 * @author ajuarez
 * */
public final class StubWebClient {

    public final AtomicReference<ClientRequest> lastRequest = new AtomicReference<>();
    public final WebClient client;

    public StubWebClient(int status, String json) {
        this.client = WebClient.builder()
                .baseUrl("http://localhost")
                .exchangeFunction(req -> {
                    lastRequest.set(req);
                    var b = ClientResponse.create(HttpStatusCode.valueOf(status))
                            .header("Content-Type", MediaType.APPLICATION_JSON_VALUE);
                    return Mono.just(json == null ? b.build() : b.body(json).build());
                })
                .build();
    }
}
