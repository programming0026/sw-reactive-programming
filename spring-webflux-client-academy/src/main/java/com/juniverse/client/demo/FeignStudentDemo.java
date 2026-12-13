package com.juniverse.client.demo;

import com.juniverse.client.dto.StudentDTO;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import com.juniverse.client.api.FeignStudentClient;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * The Class FeignStudentDemo.
 *
 * @author ajuarez
 */
@Slf4j
@Component
@AllArgsConstructor
public class FeignStudentDemo {

    /** The student client. */
    private final FeignStudentClient studentClient;

    /**
     * Retrieves and logs all the students.
     *
     * @return the all
     */
    public Mono<Void> getAll() {
        return studentClient.getAllStudents()
                .doOnNext(item -> log.info("{}", item))
                .doFinally(s -> log.info("------------- GET All completed ------------------"))
                .then();
    }

    /**
     * Creates a sample student through the remote service without blocking.
     *
     * @return a {@code Mono} that emits the generated id, or 0 when none is returned
     */
    public Mono<Integer> post() {
        StudentDTO studentDto = StudentDTO.builder()
                .age(11)
                .name("Atomic")
                .curp("AAAA11122AAA")
                .surnames("Labs")
                .build();
        return studentClient.saveStudent(studentDto)
                .doFinally(s -> log.info("------------- POST Student completed ------------------"))
                .mapNotNull(StudentDTO::getStudentId)
                .defaultIfEmpty(0);
    }

    /**
     * Retrieves and logs the student with the given id.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    public Mono<Void> get(Integer id) {
        return studentClient.getStudent(id)
                .doOnNext(item -> log.info("{}", item))
                .doFinally(s -> log.info("------------- GET Student completed ------------------"))
                .then();
    }

    /**
     * Updates the sample student through the remote service and logs the result.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    public Mono<Void> put(Integer id) {
        StudentDTO studentDto = StudentDTO.builder()
                .age(20)
                .name("Atomic")
                .curp("AAAA11122AAA")
                .surnames("Labs")
                .studentId(id)
                .build();
        return studentClient.updateStudent(studentDto)
                .doOnNext(item -> log.info("{}", item))
                .doFinally(s -> log.info("------------- Student updated ------------------"))
                .then();
    }

    /**
     * Deletes the student created by the demo and logs the result.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    public Mono<Void> delete(Integer id) {
        return studentClient.deleteStudent(id)
                .doOnNext(item -> log.info("{}", item))
                .doFinally(s -> log.info("------------- Student deleted ------------------"))
                .then();
    }
}
