package com.juniverse.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.juniverse.model.Student;
import com.juniverse.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

/**
 * @author ajuarez
 */
@ExtendWith(MockitoExtension.class)
class StudentServicesImplTest {

    /** Mocked repository that replaces the database. */
    @Mock
    private StudentRepository repository;

    /** Service under test, with the repository mock injected. */
    @InjectMocks
    private StudentServicesImpl service;

    /**
     * Builds a sample instance or the object under test.
     */
    private Student build(Integer id) {
        Student s = new Student();
        s.setStudentId(id); s.setName("Ana"); s.setSurnames("Lopez"); s.setCurp("AAAA11122AAA"); s.setAge(20);
        return s;
    }

    /**
     * Verifies that find all returns all elements.
     */
    @Test
    void findAllReturnsAllElements() {
        when(repository.findAll()).thenReturn(Flux.just(build(1), build(2)));
        StepVerifier.create(service.findAll()).expectNextCount(2).verifyComplete();
    }

    /**
     * Verifies that find by id returns element.
     */
    @Test
    void findByIdReturnsElement() {
        when(repository.findById(1)).thenReturn(Mono.just(build(1)));
        StepVerifier.create(service.findById(1))
                .expectNextMatches(s -> s.getStudentId() == 1)
                .verifyComplete();
    }

    /**
     * Verifies that find by id returns empty when not found.
     */
    @Test
    void findByIdReturnsEmptyWhenNotFound() {
        when(repository.findById(99)).thenReturn(Mono.empty());
        StepVerifier.create(service.findById(99)).verifyComplete();
    }

    /**
     * Verifies that save and update delegate to repository.
     */
    @Test
    void saveAndUpdateDelegateToRepository() {
        Student s = build(1);
        when(repository.save(any(Student.class))).thenReturn(Mono.just(s));
        StepVerifier.create(service.save(s)).expectNext(s).verifyComplete();
        StepVerifier.create(service.update(s)).expectNext(s).verifyComplete();
    }

    /**
     * Verifies that delete delegates to repository.
     */
    @Test
    void deleteDelegatesToRepository() {
        when(repository.deleteById(1)).thenReturn(Mono.empty());
        StepVerifier.create(service.delete(1)).verifyComplete();
        verify(repository).deleteById(1);
    }

    /**
     * Verifies that repository error is propagated.
     */
    @Test
    void repositoryErrorIsPropagated() {
        when(repository.findAll()).thenReturn(Flux.error(new IllegalStateException("db down")));
        StepVerifier.create(service.findAll()).expectError(IllegalStateException.class).verify();
    }
}
