package com.juniverse.client.api;


import com.juniverse.client.dto.StudentDTO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * The Interface FeignStudentClient.
 *
 * @author A. Juarez
 */
@ReactiveFeignClient(value = "student-service", url = "${academy.service.url.v2}")
public interface FeignStudentClient {
    
    /**
     * Calls the remote service to retrieve all the students.
     *
     * @return the all students
     */
    @GetMapping("/students")
    Flux<StudentDTO> getAllStudents();

    /**
     * Calls the remote service to retrieve the student with the given id.
     *
     * @param studentId the student id
     * @return the student
     */
    @GetMapping("/students/{id}")
    Mono<StudentDTO> getStudent(@PathVariable("id") Integer studentId);

    /**
     * Calls the remote service to create a new student.
     *
     * @param studentDto the student dto
     * @return the mono
     */
    @PostMapping("/students/save")
    Mono<StudentDTO> saveStudent(StudentDTO studentDto);

    /**
     * Calls the remote service to update an existing student.
     *
     * @param studentDto the student dto
     * @return the mono
     */
    @PutMapping("/students/update")
    Mono<StudentDTO> updateStudent(StudentDTO studentDto);

    /**
     * Calls the remote service to delete the student with the given id.
     *
     * @param studentId the student id
     * @return the mono
     */
    @DeleteMapping("/students/delete/{id}")
    Mono<Void> deleteStudent(@PathVariable("id") Integer studentId);
}
