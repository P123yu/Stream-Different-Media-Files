package com.stream.conventional_stream.service.impl;

import com.stream.conventional_stream.co.StudentCo;
import com.stream.conventional_stream.entity.Student;
import com.stream.conventional_stream.repository.StudentRepository;
import com.stream.conventional_stream.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    @Override
    public Student createStudent(StudentCo studentCo) throws IOException {
        MultipartFile file=studentCo.getFile();
        Student student=Student.builder().stuName(studentCo.getStuName())
                .fileName(file.getOriginalFilename())
                .fileData(file.getBytes())
                .fileType(file.getContentType())
                .build();
        return studentRepository.save(student);
    }

    @Override
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(()->new NoSuchElementException("no any student find for "+id));
    }





}
