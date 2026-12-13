package com.juniverse.demo;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.retry.Retry;
import lombok.extern.slf4j.Slf4j;

/**
 * The Class SpringReactorDemoApplication.
 *
 * @author ajuarez
 */
@SpringBootApplication
@Slf4j
public class SpringReactorDemoApplication implements CommandLineRunner {
    
    /**
     * Starts the Spring Boot application.
     *
     * @param args the arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringReactorDemoApplication.class, args);
    }
    
    /**
     * Runs every Reactor operator demo in sequence once the application context is ready.
     *
     * @param args the args
     * @throws Exception the exception
     */
    @Override
    public void run(String... args) throws Exception {
        log.info("===Operadores===");
        List<String> list = createLanguages();
        just(list.get(0));
        fromIterable(list);
        doOnNext(list);
        map(list);
        flatMap(list.get(0));
        range();
        zipWith(list);
        merge(list);
        filter(list);
        takeLast(list);
        take(list);
        cleanData(list);
        defaultIfEmpty(list);
        list = createLanguages();
        onErrorReturn(list);        
        retry(list);
        runTransformationOperators(createLanguages());
        runCombiningOperators(createLanguages());
        runAggregationOperators(createLanguages());
        runErrorOperators();
        runAsyncOperators();
        delayElements();
    }
    
    /**
     * Clears the given list in place, leaving it empty.
     *
     * @param list the list
     */
    private void cleanData(List<String> list) {
    	list.clear();
    }
    
    /**
     * Creates a mutable list with the sample programming languages used by the demos.
     *
     * @return the list
     */
    private List<String> createLanguages() {
    	return new ArrayList<>(Arrays.asList("Java","Java Script","Java-React"));
    }
    
    /**
     * Creates a mutable list with the sample areas used as the second source in the combining operators.
     *
     * @return the list
     */
    private List<String> createList() {
        return new ArrayList<>(Arrays.asList("Backend", "Frontend", "Full Stack"));
    }

    /**
     * Demonstrates {@code Mono.just}: wraps a single value in a mono and logs it when subscribed.
     *
     * @param data the data
     */
    public void just(String data) {
        log.info("==Just==");
        // Mono.empty();
        Mono<String> mono = Mono.just(data); 
        mono.subscribe(value -> log.info(String.format("Valor Seleccionado: %s", value)));
    }

   
    /**
     * Demonstrates {@code Flux.fromIterable}: creates a flux from a collection and logs each element.
     *
     * @param data the data
     */
    public void fromIterable(List<String> data) {
        log.info("==fromIterable==");
        // Flux.just("Java", "C#", "Java Script");
        Flux<String> flux = Flux.fromIterable(data); 
        flux.subscribe(log::info);
    }
    
    /**
     * Demonstrates the {@code doOn*} side-effect hooks: logs each element and the complete and terminate signals.
     *
     * @param data the data
     */
    public void doOnNext(List<String> data) {
        log.info("==doOnNext==");
        Flux<String> flux = Flux.fromIterable(data);
        flux.doOnNext(log::info)
                .doOnComplete(() -> log.info("Completado"))
                .doOnTerminate(() -> log.info("Terminado"))
                .subscribe();
    }
    
    /**
     * Demonstrates {@code map}: synchronously transforms every element by prefixing it with a label.
     *
     * @param data the data
     */
    public void map(List<String> data) {
        log.info("==map==");
        Flux.fromIterable(data)
                .map(value -> "Valor: " + value)
                .subscribe(log::info);
    }
    
    /**
     * Demonstrates {@code flatMap}: transforms the value into another publisher and flattens the result.
     *
     * @param data the data
     */
    public void flatMap(String data) {
        log.info("==flatMap==");
        Mono.just(data)
                .flatMap(value -> Mono.just("Valor Seleccionado: " + value))
                .subscribe(log::info);
    }
    
    /**
     * Demonstrates {@code Flux.range}: emits a sequence of integers, shifted by one with {@code map}.
     */
    public void range() {
        log.info("==range==");
        Flux<Integer> fx1 = Flux.range(0, 10);
        fx1 = fx1.map(value -> value + 1); 
        fx1.subscribe(value -> log.info(String.format("Valor: %d", value)));
    }
    
    /**
     * Demonstrates {@code delayElements}: emits each element after a fixed delay and blocks the thread to let the asynchronous output finish.
     *
     * @throws InterruptedException the interrupted exception
     */
    public void delayElements() throws InterruptedException {
        log.info("==delay==");
        Flux.range(1, 10)
                .delayElements(Duration.ofSeconds(2))
                .doOnNext(value -> log.info(String.format("%d", value)))
                .subscribe();
        Thread.sleep(20000);
    }
    
    /**
     * Demonstrates {@code zipWith}: pairs the elements of two sources by position and combines each pair.
     *
     * @param data the data
     */
    public void zipWith(List<String> data) {
        log.info("==zipWith==");
        List<String> list = createList();
        Flux<String> fxData = Flux.fromIterable(data);
        Flux<String> fxList = Flux.fromIterable(list);
        fxData.zipWith(fxList, (value1, value2) -> String.format("Valor1: %s, Valor2: %s", value1, value2))
                .subscribe(log::info);
    }
    
    /**
     * Demonstrates {@code Flux.merge}: interleaves the elements of two sources as they are emitted.
     *
     * @param data the data
     */
    public void merge(List<String> data) {
        log.info("==merge==");
        List<String> list = createList();
        Flux<String> fxData = Flux.fromIterable(data);
        Flux<String> fxList = Flux.fromIterable(list);
        Flux.merge(fxData, fxList)
                .subscribe(log::info);
    }
    
    /**
     * Demonstrates {@code filter}: keeps only the elements that start with the letter J.
     *
     * @param data the data
     */
    public void filter(List<String> data) {
        log.info("==filter==");
        Flux<String> fxData = Flux.fromIterable(data);
        fxData.filter(value -> value.startsWith("J") ) 
              .subscribe(log::info);
    }
    
    /**
     * Demonstrates {@code takeLast}: emits only the last element of the source.
     *
     * @param data the data
     */
    public void takeLast(List<String> data) {
        log.info("==takeLast==");
        Flux<String> fxData = Flux.fromIterable(data);
        fxData.takeLast(1)
                .subscribe(log::info);
    }
    
    /**
     * Demonstrates {@code take}: emits only the first two elements of the source.
     *
     * @param data the data
     */
    public void take(List<String> data) {
        log.info("==take==");
        Flux<String> fxData = Flux.fromIterable(data);
        fxData.take(2)
                .subscribe(log::info);
    }
    
    /**
     * Demonstrates {@code defaultIfEmpty}: emits a fallback value when the source completes without elements.
     *
     * @param data the data
     */
    public void defaultIfEmpty(List<String> data) {
        log.info("==defaultIfEmpty==");
        Flux<String> fxData = Flux.fromIterable(data);
        fxData.defaultIfEmpty("La lista esta vacia")
                .subscribe(log::info);
        
    }
    
    /**
     * Demonstrates {@code onErrorReturn}: replaces an error signal with a fallback value.
     *
     * @param data the data
     */
    public void onErrorReturn(List<String> data) {
        log.info("==onErrorReturn==");
        Flux<String> fxData = Flux.fromIterable(data);
        fxData.doOnNext(p -> {
            throw new ArithmeticException("MAL CALCULO");
        })
                //.onErrorMap(ex -> new ArithmeticException("MAL CALCULO"))
                .onErrorReturn("Ocurrio un error")
				.doOnComplete(() -> log.info("Completado"))
                .subscribe(log::info);
    }
        
    /**
     * Demonstrates {@code retry}: re-subscribes up to three times after an error before falling back to a default value.
     *
     * @param data the data
     */
    public void retry(List<String> data) {
    	log.info("==retry==");
		Flux<String> fxData = Flux.fromIterable(data);
		fxData
		.doOnNext(p -> {
			log.info("Intentando....");
			throw new ArithmeticException("Ocurrio un error");
		})
		.retry(3)
		.onErrorReturn("Error!")
		.subscribe(log::info);
	}

    /**
     * Runs the demos of the operators that reshape or filter the elements of a sequence.
     *
     * @param data the sample data
     */
    private void runTransformationOperators(List<String> data) {
        skip(data);
        distinct();
        takeWhile();
        sort(data);
        startWith(data);
        concatMap(data);
        buffer();
        groupBy(data);
        switchIfEmpty(List.of());
        justOrEmpty();
    }

    /**
     * Runs the demos of the operators that combine several publishers.
     *
     * @param data the sample data
     */
    private void runCombiningOperators(List<String> data) {
        concat(data);
        zip();
        then();
        defer();
        cache();
    }

    /**
     * Runs the demos of the operators that reduce a sequence to a single value or collection.
     *
     * @param data the sample data
     */
    private void runAggregationOperators(List<String> data) {
        count(data);
        reduce();
        scan();
        collectList(data);
        collectMap(data);
        any(data);
        all(data);
    }

    /**
     * Runs the demos of the operators that handle errors.
     */
    private void runErrorOperators() {
        onErrorResume();
        onErrorMap();
        doOnError();
    }

    /**
     * Runs the demos of the operators that involve time or threads.
     */
    private void runAsyncOperators() {
        timeout();
        interval();
        subscribeOnPublishOn();
        retryWhen();
    }

    /**
     * Demonstrates {@code skip}: discards the first element and emits the rest.
     *
     * @param data the data
     */
    public void skip(List<String> data) {
        log.info("==skip==");
        Flux.fromIterable(data)
                .skip(1)
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code distinct}: drops the elements that were already emitted.
     */
    public void distinct() {
        log.info("==distinct==");
        Flux.just("Java", "Java", "Kotlin", "Java", "Kotlin")
                .distinct()
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code takeWhile}: emits elements until the condition stops being true.
     */
    public void takeWhile() {
        log.info("==takeWhile==");
        Flux.range(1, 10)
                .takeWhile(value -> value < 4)
                .subscribe(value -> log.info("Valor: {}", value));
    }

    /**
     * Demonstrates {@code sort}: emits the elements ordered with the given comparator.
     *
     * @param data the data
     */
    public void sort(List<String> data) {
        log.info("==sort==");
        Flux.fromIterable(data)
                .sort(Comparator.reverseOrder())
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code startWith}: prepends a value to the sequence.
     *
     * @param data the data
     */
    public void startWith(List<String> data) {
        log.info("==startWith==");
        Flux.fromIterable(data)
                .startWith("Inicio")
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code concatMap}: transforms each element into a publisher and keeps the original order.
     *
     * @param data the data
     */
    public void concatMap(List<String> data) {
        log.info("==concatMap==");
        Flux.fromIterable(data)
                .concatMap(value -> Mono.just(value.toUpperCase()))
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code buffer}: groups the elements in lists of a fixed size.
     */
    public void buffer() {
        log.info("==buffer==");
        Flux.range(1, 7)
                .buffer(3)
                .subscribe(batch -> log.info("Lote: {}", batch));
    }

    /**
     * Demonstrates {@code groupBy}: splits the sequence in groups that share the same key.
     *
     * @param data the data
     */
    public void groupBy(List<String> data) {
        log.info("==groupBy==");
        Flux.fromIterable(data)
                .groupBy(value -> value.contains("-"))
                .flatMap(group -> group.collectList().map(items -> "Grupo " + group.key() + ": " + items))
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code switchIfEmpty}: subscribes to an alternative publisher when the source is empty.
     *
     * @param data the data
     */
    public void switchIfEmpty(List<String> data) {
        log.info("==switchIfEmpty==");
        Flux.fromIterable(data)
                .switchIfEmpty(Flux.just("Fuente alternativa"))
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code Mono.justOrEmpty}: creates a mono from a value that may be null.
     */
    public void justOrEmpty() {
        log.info("==justOrEmpty==");
        Mono.justOrEmpty((String) null)
                .defaultIfEmpty("Sin valor")
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code Flux.concat}: subscribes to the sources one after another.
     *
     * @param data the data
     */
    public void concat(List<String> data) {
        log.info("==concat==");
        Flux.concat(Flux.fromIterable(data), Flux.just("Kotlin", "Scala"))
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code Mono.zip}: waits for every mono and combines their values in a tuple.
     */
    public void zip() {
        log.info("==zip==");
        Mono.zip(Mono.just("Java"), Mono.just(21))
                .map(tuple -> tuple.getT1() + " " + tuple.getT2())
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code then}: ignores the result of the first mono and continues with another one.
     */
    public void then() {
        log.info("==then==");
        Mono.just("Paso 1")
                .doOnNext(log::info)
                .then(Mono.just("Paso 2"))
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code Mono.defer}: builds the source lazily, once per subscriber.
     */
    public void defer() {
        log.info("==defer==");
        AtomicInteger counter = new AtomicInteger();
        Mono<Integer> eager = Mono.just(counter.incrementAndGet());
        Mono<Integer> lazy = Mono.defer(() -> Mono.just(counter.incrementAndGet()));
        eager.subscribe(value -> log.info("just: {}", value));
        eager.subscribe(value -> log.info("just: {}", value));
        lazy.subscribe(value -> log.info("defer: {}", value));
        lazy.subscribe(value -> log.info("defer: {}", value));
    }

    /**
     * Demonstrates {@code cache}: runs the source once and replays the result to every subscriber.
     */
    public void cache() {
        log.info("==cache==");
        AtomicInteger counter = new AtomicInteger();
        Mono<Integer> cached = Mono.fromSupplier(counter::incrementAndGet).cache();
        cached.subscribe(value -> log.info("cache: {}", value));
        cached.subscribe(value -> log.info("cache: {}", value));
    }

    /**
     * Demonstrates {@code count}: emits how many elements the sequence has.
     *
     * @param data the data
     */
    public void count(List<String> data) {
        log.info("==count==");
        Flux.fromIterable(data)
                .count()
                .subscribe(total -> log.info("Total: {}", total));
    }

    /**
     * Demonstrates {@code reduce}: folds the sequence into a single value.
     */
    public void reduce() {
        log.info("==reduce==");
        Flux.range(1, 5)
                .reduce(Integer::sum)
                .subscribe(total -> log.info("Suma: {}", total));
    }

    /**
     * Demonstrates {@code scan}: like {@code reduce} but emits every intermediate result.
     */
    public void scan() {
        log.info("==scan==");
        Flux.range(1, 5)
                .scan(Integer::sum)
                .subscribe(partial -> log.info("Acumulado: {}", partial));
    }

    /**
     * Demonstrates {@code collectList}: gathers all the elements in a single list.
     *
     * @param data the data
     */
    public void collectList(List<String> data) {
        log.info("==collectList==");
        Flux.fromIterable(data)
                .collectList()
                .subscribe(items -> log.info("Lista: {}", items));
    }

    /**
     * Demonstrates {@code collectMap}: gathers the elements in a map built from a key and a value function.
     *
     * @param data the data
     */
    public void collectMap(List<String> data) {
        log.info("==collectMap==");
        Flux.fromIterable(data)
                .collectMap(value -> value, String::length)
                .subscribe(map -> log.info("Mapa: {}", map));
    }

    /**
     * Demonstrates {@code any}: emits true when at least one element matches the predicate.
     *
     * @param data the data
     */
    public void any(List<String> data) {
        log.info("==any==");
        Flux.fromIterable(data)
                .any(value -> value.startsWith("Java-"))
                .subscribe(result -> log.info("Alguno coincide: {}", result));
    }

    /**
     * Demonstrates {@code all}: emits true when every element matches the predicate.
     *
     * @param data the data
     */
    public void all(List<String> data) {
        log.info("==all==");
        Flux.fromIterable(data)
                .all(value -> value.startsWith("Java-"))
                .subscribe(result -> log.info("Todos coinciden: {}", result));
    }

    /**
     * Demonstrates {@code onErrorResume}: switches to another publisher when the source fails.
     */
    public void onErrorResume() {
        log.info("==onErrorResume==");
        Flux.just("A", "B")
                .concatWith(Flux.error(new IllegalStateException("fallo")))
                .onErrorResume(ex -> Flux.just("Recuperado: " + ex.getMessage()))
                .subscribe(log::info);
    }

    /**
     * Demonstrates {@code onErrorMap}: translates an error into a different one.
     */
    public void onErrorMap() {
        log.info("==onErrorMap==");
        Mono.error(new IllegalArgumentException("original"))
                .onErrorMap(ex -> new IllegalStateException("traducido: " + ex.getMessage()))
                .subscribe(value -> { }, ex -> log.info("Error: {}", ex.getMessage()));
    }

    /**
     * Demonstrates {@code doOnError}, {@code doFinally} and {@code onErrorComplete}: observe the failure and the end
     * of the sequence, then swallow the error.
     */
    public void doOnError() {
        log.info("==doOnError==");
        Mono.error(new IllegalStateException("fallo"))
                .doOnError(ex -> log.info("Error capturado: {}", ex.getMessage()))
                .doFinally(signal -> log.info("Finalizado con: {}", signal))
                .onErrorComplete()
                .subscribe();
    }

    /**
     * Demonstrates {@code timeout}: replaces a slow source with a fallback value.
     */
    public void timeout() {
        log.info("==timeout==");
        Mono.delay(Duration.ofMillis(300))
                .timeout(Duration.ofMillis(50), Mono.just(-1L))
                .doOnNext(value -> log.info("Resultado: {}", value))
                .block();
    }

    /**
     * Demonstrates {@code Flux.interval}: emits a counter at a fixed rate (it runs on another thread).
     */
    public void interval() {
        log.info("==interval==");
        Flux.interval(Duration.ofMillis(10))
                .take(3)
                .doOnNext(tick -> log.info("Tick: {}", tick))
                .blockLast();
    }

    /**
     * Demonstrates {@code subscribeOn} and {@code publishOn}: choose the thread that produces and the one that
     * consumes the elements.
     */
    public void subscribeOnPublishOn() {
        log.info("==subscribeOn/publishOn==");
        Mono.fromCallable(() -> Thread.currentThread().getName())
                .subscribeOn(Schedulers.boundedElastic())
                .publishOn(Schedulers.parallel())
                .map(producer -> "Producido en " + producer + ", consumido en " + Thread.currentThread().getName())
                .doOnNext(log::info)
                .block();
    }

    /**
     * Demonstrates {@code retryWhen}: retries with a fixed delay until the source succeeds.
     */
    public void retryWhen() {
        log.info("==retryWhen==");
        AtomicInteger attempts = new AtomicInteger();
        Mono.defer(() -> {
            int attempt = attempts.incrementAndGet();
            return attempt < 3
                    ? Mono.<String>error(new IllegalStateException("intento " + attempt))
                    : Mono.just("Exito en el intento " + attempt);
        })
                .retryWhen(Retry.fixedDelay(3, Duration.ofMillis(10)))
                .doOnNext(log::info)
                .block();
    }
}
