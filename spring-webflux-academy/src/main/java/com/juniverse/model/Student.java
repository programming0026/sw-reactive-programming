package com.juniverse.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * The Class Student.
 *
 * @author ajuarez
 */
@Table
@Data
@Schema(name = "Students")
public class Student {

    /** The student id. */
    @Id
    @Column("student_id")
    @Schema(description = "studentId")
    private Integer studentId;

    /** The name. */
    @Column("names")
    @Schema(description = "name - The length must be between 3 and 20 characters")
    @Size(min = 3, max = 20)
    @NotEmpty(message = "The name field cannot be empty")
    private String name;

    /** The surnames. */
    @Column("surnames")
    @Schema(description = "surnames - The length must be between 3 and 50 characters")
    @Size(min = 3, max = 50)
    @NotEmpty(message = "The surnames field cannot be empty")
    private String surnames;

    /** The curp. */
    @Column("curp")
    @Schema(description = "curp")
    @NotEmpty(message = "The curp field cannot be empty")
    private String curp;

    /** The age. */
    @Column("age")
    @Schema(description = "age")
    @NotNull(message = "The age field cannot be empty")
    private Integer age;

    /** The creation datetime. */
    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    @Column("creation_datetime")
    @CreatedDate
    @JsonIgnore
    private LocalDateTime creationDatetime;

    /** The modification datetime. */
    @DateTimeFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    @Column("modification_datetime")
    @LastModifiedDate
    @JsonIgnore
    private LocalDateTime modificationDatetime;

}
