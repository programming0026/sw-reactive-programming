package com.juniverse.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * The Interface ServiceReactive.
 *
 * @author ajuarez
 * @param <T> the generic type
 * @param <ID> the generic type
 */
public interface ServiceReactive<T, ID> {

    /**
     * Save.
     *
     * @param t the t
     * @return a {@code Mono} that emits the result
     */
    Mono<T> save(T t);

    /**
     * Update.
     *
     * @param t the t
     * @return a {@code Mono} that emits the result
     */
    Mono<T> update(T t);

    /**
     * Find all.
     *
     * @return a {@code Flux} that emits the results
     */
    Flux<T> findAll();

    /**
     * Find by id.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    Mono<T> findById(ID id);

    /**
     * Delete.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    Mono<Void> delete(ID id);
}
