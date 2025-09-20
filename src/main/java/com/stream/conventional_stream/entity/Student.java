package com.stream.conventional_stream.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="_student")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String stuName;
    private String fileName;
    private byte[] fileData;
    private String fileType;

}
