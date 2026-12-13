package com.juniverse.service;

import com.juniverse.model.Courses;
import com.juniverse.repository.CoursesRepository;
import com.juniverse.repository.GenericRepository;
import org.springframework.stereotype.Service;
import lombok.AllArgsConstructor;

/**
 * The Class CoursesServicesImpl.
 *
 * @author ajuarez
 */
@Service
@AllArgsConstructor
public class CoursesServicesImpl extends ServiceReactiveImpl<Courses, Integer> implements CoursesServices {

    /** The repository. */
    private final CoursesRepository repository;

    /**
     * Provides the repository that backs the generic operations of this service.
     *
     * @return the repository
     */
    @Override
    protected GenericRepository<Courses, Integer> getRepository() {
        return repository;
    }

}
