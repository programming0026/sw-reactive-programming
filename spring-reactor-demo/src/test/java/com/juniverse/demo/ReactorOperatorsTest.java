package com.juniverse.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

/** Captures the demo's log output to verify what each Reactor operator emits.
 *  @author ajuarez
 * */
class ReactorOperatorsTest {

    /** Demo application whose reactive operators are under test. */
    private final SpringReactorDemoApplication demo = new SpringReactorDemoApplication();
    /** Sample language names used as the source data of the streams. */
    private final List<String> langs = List.of("Java", "Java Script", "Java-React", "Python");
    /** In-memory log appender that captures the events emitted by the demo. */
    private ListAppender<ILoggingEvent> appender;
    /** Logger of the demo class to which the appender is attached. */
    private Logger logger;

    /**
     * Prepares the fixtures used by every test.
     */
    @BeforeEach
    void setUp() {
        logger = (Logger) LoggerFactory.getLogger(SpringReactorDemoApplication.class);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    /**
     * Releases the resources registered during setup.
     */
    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
    }

    /**
     * Returns the formatted log messages captured so far.
     */
    private List<String> messages() {
        return appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
    }

    /**
     * Verifies that just emits value.
     */
    @Test
    void justEmitsValue() {
        demo.just("Java");
        assertEquals(List.of("==Just==", "Valor Seleccionado: Java"), messages());
    }

    /**
     * Verifies that map prefixes each element.
     */
    @Test
    void mapPrefixesEachElement() {
        demo.map(List.of("A", "B"));
        assertEquals(List.of("==map==", "Valor: A", "Valor: B"), messages());
    }

    /**
     * Verifies that range emits one to ten.
     */
    @Test
    void rangeEmitsOneToTen() {
        demo.range();
        List<String> m = messages();
        assertEquals(11, m.size());
        assertEquals("Valor: 1", m.get(1));
        assertEquals("Valor: 10", m.get(10));
    }

    /**
     * Verifies that filter keeps only j.
     */
    @Test
    void filterKeepsOnlyJ() {
        demo.filter(langs);
        assertEquals(List.of("==filter==", "Java", "Java Script", "Java-React"), messages());
    }

    /**
     * Verifies that take and take last.
     */
    @Test
    void takeAndTakeLast() {
        demo.take(langs);
        demo.takeLast(langs);
        assertEquals(List.of("==take==", "Java", "Java Script", "==takeLast==", "Python"), messages());
    }

    /**
     * Verifies that zip with combines both lists.
     */
    @Test
    void zipWithCombinesBothLists() {
        demo.zipWith(List.of("Java", "Kotlin"));
        assertEquals("Valor1: Java, Valor2: Backend", messages().get(1));
        assertEquals("Valor1: Kotlin, Valor2: Frontend", messages().get(2));
    }

    /**
     * Verifies that merge emits all elements.
     */
    @Test
    void mergeEmitsAllElements() {
        demo.merge(List.of("Java"));
        assertEquals(4, messages().size() - 1);
    }

    /**
     * Verifies that default if empty uses default.
     */
    @Test
    void defaultIfEmptyUsesDefault() {
        demo.defaultIfEmpty(List.of());
        assertEquals("La lista esta vacia", messages().get(1));
    }

    /**
     * Verifies that on error return falls back.
     */
    @Test
    void onErrorReturnFallsBack() {
        demo.onErrorReturn(List.of("Java"));
        assertTrue(messages().contains("Ocurrio un error"));
    }

    /**
     * Verifies that retry retries three times then falls back.
     */
    @Test
    void retryRetriesThreeTimesThenFallsBack() {
        demo.retry(List.of("Java"));
        long attempts = messages().stream().filter("Intentando...."::equals).count();
        assertEquals(4, attempts);
        assertTrue(messages().contains("Error!"));
    }

    /**
     * Verifies that skip discards first element.
     */
    @Test
    void skipDiscardsFirstElement() {
        demo.skip(langs);
        assertEquals(List.of("==skip==", "Java Script", "Java-React", "Python"), messages());
    }

    /**
     * Verifies that distinct removes repeated elements.
     */
    @Test
    void distinctRemovesRepeatedElements() {
        demo.distinct();
        assertEquals(List.of("==distinct==", "Java", "Kotlin"), messages());
    }

    /**
     * Verifies that take while stops when condition fails.
     */
    @Test
    void takeWhileStopsWhenConditionFails() {
        demo.takeWhile();
        assertEquals(List.of("==takeWhile==", "Valor: 1", "Valor: 2", "Valor: 3"), messages());
    }

    /**
     * Verifies that sort orders in reverse.
     */
    @Test
    void sortOrdersInReverse() {
        demo.sort(langs);
        assertEquals(List.of("==sort==", "Python", "Java-React", "Java Script", "Java"), messages());
    }

    /**
     * Verifies that start with prepends value.
     */
    @Test
    void startWithPrependsValue() {
        demo.startWith(List.of("Java"));
        assertEquals(List.of("==startWith==", "Inicio", "Java"), messages());
    }

    /**
     * Verifies that concat map keeps order.
     */
    @Test
    void concatMapKeepsOrder() {
        demo.concatMap(List.of("a", "b"));
        assertEquals(List.of("==concatMap==", "A", "B"), messages());
    }

    /**
     * Verifies that buffer groups in batches.
     */
    @Test
    void bufferGroupsInBatches() {
        demo.buffer();
        assertEquals(List.of("==buffer==", "Lote: [1, 2, 3]", "Lote: [4, 5, 6]", "Lote: [7]"), messages());
    }

    /**
     * Verifies that group by creates one group per key.
     */
    @Test
    void groupByCreatesOneGroupPerKey() {
        demo.groupBy(langs);
        assertTrue(messages().contains("Grupo false: [Java, Java Script, Python]"));
        assertTrue(messages().contains("Grupo true: [Java-React]"));
    }

    /**
     * Verifies that switch if empty uses alternative source.
     */
    @Test
    void switchIfEmptyUsesAlternativeSource() {
        demo.switchIfEmpty(List.of());
        assertEquals(List.of("==switchIfEmpty==", "Fuente alternativa"), messages());
    }

    /**
     * Verifies that just or empty handles null.
     */
    @Test
    void justOrEmptyHandlesNull() {
        demo.justOrEmpty();
        assertEquals(List.of("==justOrEmpty==", "Sin valor"), messages());
    }

    /**
     * Verifies that concat appends second source.
     */
    @Test
    void concatAppendsSecondSource() {
        demo.concat(List.of("Java"));
        assertEquals(List.of("==concat==", "Java", "Kotlin", "Scala"), messages());
    }

    /**
     * Verifies that zip combines values.
     */
    @Test
    void zipCombinesValues() {
        demo.zip();
        assertEquals(List.of("==zip==", "Java 21"), messages());
    }

    /**
     * Verifies that then continues with second mono.
     */
    @Test
    void thenContinuesWithSecondMono() {
        demo.then();
        assertEquals(List.of("==then==", "Paso 1", "Paso 2"), messages());
    }

    /**
     * Verifies that defer evaluates per subscriber.
     */
    @Test
    void deferEvaluatesPerSubscriber() {
        demo.defer();
        assertEquals(List.of("==defer==", "just: 1", "just: 1", "defer: 2", "defer: 3"), messages());
    }

    /**
     * Verifies that cache replays same value.
     */
    @Test
    void cacheReplaysSameValue() {
        demo.cache();
        assertEquals(List.of("==cache==", "cache: 1", "cache: 1"), messages());
    }

    /**
     * Verifies that count emits total.
     */
    @Test
    void countEmitsTotal() {
        demo.count(langs);
        assertEquals(List.of("==count==", "Total: 4"), messages());
    }

    /**
     * Verifies that reduce sums all values.
     */
    @Test
    void reduceSumsAllValues() {
        demo.reduce();
        assertEquals(List.of("==reduce==", "Suma: 15"), messages());
    }

    /**
     * Verifies that scan emits partial results.
     */
    @Test
    void scanEmitsPartialResults() {
        demo.scan();
        assertEquals(List.of("==scan==", "Acumulado: 1", "Acumulado: 3", "Acumulado: 6", "Acumulado: 10", "Acumulado: 15"), messages());
    }

    /**
     * Verifies that collect list gathers elements.
     */
    @Test
    void collectListGathersElements() {
        demo.collectList(langs);
        assertEquals("Lista: [Java, Java Script, Java-React, Python]", messages().get(1));
    }

    /**
     * Verifies that collect map uses value length.
     */
    @Test
    void collectMapUsesValueLength() {
        demo.collectMap(langs);
        assertTrue(messages().get(1).contains("Java=4"));
        assertTrue(messages().get(1).contains("Python=6"));
    }

    /**
     * Verifies that any and all evaluate the predicate.
     */
    @Test
    void anyAndAllEvaluateThePredicate() {
        demo.any(langs);
        demo.all(langs);
        assertTrue(messages().contains("Alguno coincide: true"));
        assertTrue(messages().contains("Todos coinciden: false"));
    }

    /**
     * Verifies that on error resume switches to fallback.
     */
    @Test
    void onErrorResumeSwitchesToFallback() {
        demo.onErrorResume();
        assertEquals(List.of("==onErrorResume==", "A", "B", "Recuperado: fallo"), messages());
    }

    /**
     * Verifies that on error map translates the error.
     */
    @Test
    void onErrorMapTranslatesTheError() {
        demo.onErrorMap();
        assertEquals(List.of("==onErrorMap==", "Error: traducido: original"), messages());
    }

    /**
     * Verifies that do on error observes failure and end.
     */
    @Test
    void doOnErrorObservesFailureAndEnd() {
        demo.doOnError();
        assertEquals(List.of("==doOnError==", "Error capturado: fallo", "Finalizado con: onError"), messages());
    }

    /**
     * Verifies that timeout falls back when too slow.
     */
    @Test
    void timeoutFallsBackWhenTooSlow() {
        demo.timeout();
        assertTrue(messages().contains("Resultado: -1"));
    }

    /**
     * Verifies that interval emits three ticks.
     */
    @Test
    void intervalEmitsThreeTicks() {
        demo.interval();
        assertEquals(List.of("==interval==", "Tick: 0", "Tick: 1", "Tick: 2"), messages());
    }

    /**
     * Verifies that subscribe on and publish on use different schedulers.
     */
    @Test
    void subscribeOnAndPublishOnUseDifferentSchedulers() {
        demo.subscribeOnPublishOn();
        String result = messages().get(1);
        assertTrue(result.contains("Producido en boundedElastic"));
        assertTrue(result.contains("consumido en parallel"));
    }

    /**
     * Verifies that retry when succeeds on third attempt.
     */
    @Test
    void retryWhenSucceedsOnThirdAttempt() {
        demo.retryWhen();
        assertTrue(messages().contains("Exito en el intento 3"));
    }
}
