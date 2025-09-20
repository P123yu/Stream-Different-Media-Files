package com.stream.conventional_stream.co;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class StudentCo {
    private Long id;
    private String stuName;
    private MultipartFile file;
}
