package com.juniverse.demo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import reactor.test.publisher.PublisherProbe;
import reactor.test.publisher.TestPublisher;

/**
 * Examples of how to test reactive code with {@code reactor-test}. They do not exercise the demo application: each
 * test builds a small {@code Mono} or {@code Flux} and shows one technique.
 * @author ajuarez
 */
class StepVerifierExamplesTest {

    /**
     * The basic shape of every test: create, expect, verify.
     */
    @Test
    void sequenceOfValues() {
        Flux<String> languages = Flux.just("Java", "Kotlin", "Scala");

        StepVerifier.create(languages)
                .expectNext("Java")
                .expectNext("Kotlin", "Scala")
                .verifyComplete();
    }

    /**
     * Checks how many elements arrive when the values themselves do not matter.
     */
    @Test
    void countOfElements() {
        StepVerifier.create(Flux.range(1, 100))
                .expectNextCount(100)
                .verifyComplete();
    }

    /**
     * Checks one element with a predicate instead of an exact value.
     */
    @Test
    void elementMatchesAPredicate() {
        StepVerifier.create(Mono.just("reactor"))
                .expectNextMatches(word -> word.startsWith("re") && word.length() == 7)
                .verifyComplete();
    }

    /**
     * Runs ordinary JUnit assertions on an element. Useful for objects with many fields.
     */
    @Test
    void assertionsOnAnElement() {
        StepVerifier.create(Mono.just(List.of(1, 2, 3)))
                .assertNext(list -> {
                    assertEquals(3, list.size());
                    assertTrue(list.contains(2));
                })
                .verifyComplete();
    }

    /**
     * A sequence that ends with an error, checked with a condition on the exception.
     */
    @Test
    void sequenceThatFails() {
        Flux<Integer> failing = Flux.just(1, 2).concatWith(Flux.error(new IllegalStateException("boom")));

        StepVerifier.create(failing)
                .expectNext(1, 2)
                .expectErrorMatches(e -> e instanceof IllegalStateException && "boom".equals(e.getMessage()))
                .verify();
    }

    /**
     * An empty {@code Mono} completes without emitting anything.
     */
    @Test
    void emptyMono() {
        StepVerifier.create(Mono.empty())
                .verifyComplete();
    }

    /**
     * An infinite or very long flow is stopped by the test itself with {@code thenCancel}.
     */
    @Test
    void cancelALongFlow() {
        StepVerifier.create(Flux.range(1, Integer.MAX_VALUE))
                .expectNext(1, 2, 3)
                .thenCancel()
                .verify();
    }

    /**
     * Controls the demand: the subscriber asks for two elements and later for three more.
     */
    @Test
    void backpressureIsUnderTheTestControl() {
        StepVerifier.create(Flux.range(1, 5), 2)
                .expectNext(1, 2)
                .expectNoEvent(Duration.ofMillis(50))
                .thenRequest(3)
                .expectNext(3, 4, 5)
                .verifyComplete();
    }

    /**
     * Virtual time: one hour between elements, and the test takes milliseconds.
     */
    @Test
    void virtualTimeSkipsTheWaiting() {
        StepVerifier.withVirtualTime(() -> Flux.interval(Duration.ofHours(1)).take(3))
                .thenAwait(Duration.ofHours(3))
                .expectNext(0L, 1L, 2L)
                .verifyComplete();
    }

    /**
     * Virtual time also proves that nothing is emitted before the delay has passed.
     */
    @Test
    void nothingArrivesBeforeTheDelay() {
        StepVerifier.withVirtualTime(() -> Mono.delay(Duration.ofSeconds(5)).thenReturn("ready"))
                .expectSubscription()
                .expectNoEvent(Duration.ofSeconds(4))
                .thenAwait(Duration.ofSeconds(1))
                .expectNext("ready")
                .verifyComplete();
    }

    /**
     * A source that fails twice and then works, to test {@code retry} without waiting.
     */
    @Test
    void retryUntilItWorks() {
        AtomicInteger attempts = new AtomicInteger();
        Mono<String> flaky = Mono.fromCallable(() -> {
                    if (attempts.incrementAndGet() < 3) {
                        throw new IllegalStateException("temporary failure");
                    }
                    return "ok";
                })
                .retry(2);

        StepVerifier.create(flaky).expectNext("ok").verifyComplete();
        assertEquals(3, attempts.get());
    }

    /**
     * {@code TestPublisher} lets the test decide when and what the source emits.
     */
    @Test
    void testPublisherEmitsOnDemand() {
        TestPublisher<String> source = TestPublisher.create();

        StepVerifier.create(source.flux().map(String::toUpperCase))
                .then(() -> source.emit("a", "b"))
                .expectNext("A", "B")
                .verifyComplete();
    }

    /**
     * {@code PublisherProbe} proves which branch of {@code switchIfEmpty} was subscribed.
     */
    @Test
    void probeTellsWhichBranchRan() {
        PublisherProbe<String> fallback = PublisherProbe.of(Mono.just("default"));

        StepVerifier.create(Mono.<String>empty().switchIfEmpty(fallback.mono()))
                .expectNext("default")
                .verifyComplete();

        fallback.assertWasSubscribed();
        fallback.assertWasRequested();
    }

    /**
     * Without {@code verify()} the {@code StepVerifier} never subscribes, so the test checks nothing.
     */
    @Test
    void withoutVerifyNothingIsSubscribed() {
        AtomicBoolean subscribed = new AtomicBoolean();
        Mono<String> source = Mono.fromSupplier(() -> {
            subscribed.set(true);
            return "value";
        });

        StepVerifier.create(source).expectNext("a different value");   // verify() is missing

        assertFalse(subscribed.get());
    }

    /**
     * An assertion that fails inside {@code subscribe} does not fail the test: the error stays inside the flow.
     */
    @Test
    void assertionInsideSubscribeDoesNotFailTheTest() {
        assertDoesNotThrow(() -> Mono.just(1).subscribe(value -> assertEquals(2, value)));
    }
}
