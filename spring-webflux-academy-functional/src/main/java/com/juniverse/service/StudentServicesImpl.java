package com.juniverse.service;

import com.juniverse.model.Student;
import com.juniverse.repository.GenericRepository;
import com.juniverse.repository.StudentRepository;
import org.springframework.stereotype.Service;
import lombok.AllArgsConstructor;

/**
 * The Class StudentServicesImpl.
 *
 * @author ajuarez
 */
@Service
@AllArgsConstructor
public class StudentServicesImpl extends ServiceReactiveImpl<Student, Integer> implements StudentServices {

    /** The repository. */
    private final StudentRepository repository;

    /**
     * Provides the repository that backs the generic operations of this service.
     *
     * @return the repository
     */
    @Override
    protected GenericRepository<Student, Integer> getRepository() {
        return repository;
    }

}
