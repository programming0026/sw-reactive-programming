package com.juniverse.client;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionTimeoutException;

/** Minimal HTTP server that answers a canned JSON body and records every request it receives.
 *
 * @author ajuarez
 * */
public final class StubServer implements AutoCloseable {

    /** A recorded request: method, path and body. */
    public record Call(String method, String path, String body) { }

    /** Underlying JDK HTTP server. */
    private final HttpServer server;
    /** Every request received, in arrival order. */
    public final List<Call> calls = new CopyOnWriteArrayList<>();
    /** HTTP status code returned to every request. */
    private volatile int status = 200;
    /** Canned JSON body returned to every request. */
    private volatile String response = "";

    public StubServer() {
        try {
            server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        server.createContext("/", ex -> {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            calls.add(new Call(ex.getRequestMethod(), ex.getRequestURI().getPath(), body));
            byte[] out = response.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(status, out.length == 0 ? -1 : out.length);
            if (out.length > 0) {
                ex.getResponseBody().write(out);
            }
            ex.close();
        });
        server.start();
    }

    /** Sets the next responses. */
    public void respond(int status, String json) {
        this.status = status;
        this.response = json;
    }

    /** Base URL of the server. */
    public String url() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    /**
     * Waits for a call with the given method and path. Other traffic (for example the demo that
     * runs at application start-up) is ignored.
     */
    public Call await(String method, String path) {
        return await(method, path, "");
    }

    /** Same as {@link #await(String, String)} but the body must also contain the given text. */
    public Call await(String method, String path, String bodyPart) {
        try {
            Awaitility.await()
                    .atMost(3, TimeUnit.SECONDS)
                    .pollInterval(25, TimeUnit.MILLISECONDS)
                    .until(() -> find(method, path, bodyPart) != null);
        } catch (ConditionTimeoutException e) {
            throw new AssertionError("No " + method + " " + path + " call. Received: " + calls, e);
        }
        return find(method, path, bodyPart);
    }

    /** Returns the first recorded call that matches, or {@code null} when there is none yet. */
    private Call find(String method, String path, String bodyPart) {
        for (Call c : calls) {
            if (c.method().equals(method) && c.path().equals(path) && c.body().contains(bodyPart)) {
                return c;
            }
        }
        return null;
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
