package com.stream.conventional_stream.service;

import com.stream.conventional_stream.co.StudentCo;
import com.stream.conventional_stream.entity.Student;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public interface StudentService {

    // insert
    Student createStudent(StudentCo studentCo) throws IOException;

    // get By I'd
    Student getStudentById(Long id);

}
