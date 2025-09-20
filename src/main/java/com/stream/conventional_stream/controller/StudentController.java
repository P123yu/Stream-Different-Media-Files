package com.stream.conventional_stream.controller;

import com.stream.conventional_stream.co.StudentCo;
import com.stream.conventional_stream.entity.Student;
import com.stream.conventional_stream.repository.StudentRepository;
import com.stream.conventional_stream.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/stu")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;


    @PostMapping("/create")
    public ResponseEntity<Student> student(@ModelAttribute StudentCo studentCo) throws IOException {
        Student studentObj=studentService.createStudent(studentCo);
        if(studentObj !=null){
            return ResponseEntity.ok(studentObj);
        }
        else{
            return ResponseEntity.badRequest().build();
        }
    }

// Good for >=4g (slow or fast)

//
//    @GetMapping("/files/{id}")
//    public ResponseEntity<StreamingResponseBody> downloadFile(@PathVariable Long id) {
//        Student student=studentService.getStudentById(id);
//        StreamingResponseBody stream = outputStream -> {
//            try (InputStream inputStream = new ByteArrayInputStream(student.getFileData())) {
//                inputStream.transferTo(outputStream);
//            }
//        };
//
//        return ResponseEntity.ok()
//                .contentType(MediaType.parseMediaType(student.getFileType()))
//                .header(HttpHeaders.CONTENT_DISPOSITION,
//                        ContentDisposition.inline()
//                                .filename(student.getFileName())
//                                .build()
//                                .toString())
//                .body(stream);
//    }
//



    // for slow 3g  // or worst network or any


//    @GetMapping("/files/{id}")
//    public ResponseEntity<StreamingResponseBody> downloadFile(
//            @PathVariable Long id,
//            @RequestHeader(value = "Range", required = false) String rangeHeader) {
//
//        Student student = studentService.getStudentById(id); // full entity
//        byte[] data = student.getFileData();
//        long fileSize = data.length;
//
//        long start = 0;
//        long end = fileSize - 1;
//
//        // If Range header is present, parse it
//        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
//            String[] ranges = rangeHeader.substring(6).split("-");
//            start = Long.parseLong(ranges[0]);
//            if (ranges.length > 1 && !ranges[1].isEmpty()) {
//                end = Long.parseLong(ranges[1]);
//            }
//        }
//
//        long contentLength = end - start + 1;
//        long finalStart = start;
//        long finalEnd = end;
//
//        StreamingResponseBody stream = outputStream -> {
//            outputStream.write(data, (int) finalStart, (int) contentLength);
//        };
//
//        return ResponseEntity.status(rangeHeader == null ? 200 : 206) // 206 if partial
//                .contentType(MediaType.parseMediaType(student.getFileType()))
//                .header(HttpHeaders.CONTENT_DISPOSITION,
//                        ContentDisposition.inline()
//                                .filename(student.getFileName())
//                                .build().toString())
//                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
//                .header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileSize)
//                .contentLength(contentLength)
//                .body(stream);
//    }


    // or



//    @GetMapping("/files/{id}")
//    public ResponseEntity<StreamingResponseBody> downloadFile(
//            @PathVariable Long id,
//            @RequestHeader(value = "Range", required = false) String range) {
//
//        Student s = studentService.getStudentById(id);
//        byte[] data = s.getFileData();
//        long size = data.length;
//
//        long start, end = size - 1;
//        if (range != null && range.startsWith("bytes=")) {
//            String[] parts = range.substring(6).split("-");
//            start = Long.parseLong(parts[0]);
//            if (parts.length > 1 && !parts[1].isEmpty()) end = Long.parseLong(parts[1]);
//            if (end >= size) end = size - 1;
//        } else {
//            start = 0;
//        }
//
//        long len = end - start + 1;
//        StreamingResponseBody body = os -> os.write(data, (int) start, (int) len);
//
//        return ResponseEntity.status(range == null ? 200 : 206)
//                .contentType(MediaType.parseMediaType(s.getFileType()))
//                .header(HttpHeaders.CONTENT_DISPOSITION,
//                        ContentDisposition.inline().filename(s.getFileName()).build().toString())
//                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
//                .header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + size)
//                .contentLength(len)
//                .body(body);
//    }
//
//
//
//
//
//


    //  best for all network

    // for image , pdf ========================================


//    // for view use .inline() ================================

    @GetMapping("/view/{id}")
    public ResponseEntity<Resource> viewFile(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);

        Resource resource = new ByteArrayResource(student.getFileData());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(student.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(student.getFileName())
                                .build()
                                .toString())
                .body(resource);
    }





    // for downloading use .attachment()
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);

        Resource resource = new ByteArrayResource(student.getFileData());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(student.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(student.getFileName())
                                .build()
                                .toString())
                .body(resource);
    }



   // for video and audio

    @GetMapping("/file/{id}")
    public ResponseEntity<ResourceRegion> getStudentFile(
            @PathVariable Long id,
            @RequestHeader(value = "Range", required = false) String rangeHeader) throws IOException {

        Student student = studentService.getStudentById(id);
        byte[] fileData = student.getFileData();

        Resource resource = new ByteArrayResource(fileData);
        long contentLength = resource.contentLength();

        ResourceRegion region;
        if (rangeHeader != null) {
            HttpRange httpRange = HttpRange.parseRanges(rangeHeader).get(0);
            region = httpRange.toResourceRegion(resource);
        } else {
            region = new ResourceRegion(resource, 0, Math.min(100 * 100, contentLength));
        }

        HttpHeaders headers = new HttpHeaders(); // <-- THIS MUST BE MODIFIABLE
        headers.setContentType(MediaType.parseMediaType(student.getFileType()));
        headers.setContentLength(region.getCount());
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.inline().filename(student.getFileName()).build().toString());

        return ResponseEntity.status(rangeHeader != null ? 206 : 200)
                .headers(headers)
                .body(region);
    }








    @GetMapping("/v/{id}")
    public ResponseEntity<ByteArrayResource> streamVideo(
            @PathVariable Long id,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {

        Student student = studentService.getStudentById(id);
        byte[] data = student.getFileData();
        long fileSize = data.length;

        long start = 0;
        long end = fileSize - 1;

        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            String[] ranges = rangeHeader.substring("bytes=".length()).split("-");
            start = Long.parseLong(ranges[0]);
            end = (ranges.length > 1) ? Long.parseLong(ranges[1]) : fileSize - 1;
        }

        long contentLength = end - start + 1;
        ByteArrayResource resource = new ByteArrayResource(Arrays.copyOfRange(data, (int) start, (int) end + 1));

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Range", "bytes " + start + "-" + end + "/" + fileSize);
        headers.add("Accept-Ranges", "bytes");

        MediaType mediaType = MediaTypeFactory.getMediaType(student.getFileName())
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .headers(headers)
                .contentLength(contentLength)
                .contentType(mediaType)
                .body(resource);
    }



    @Autowired
    private StudentRepository studentRepository;


    @PostMapping("/hi")
            Student s() throws IOException {
        Path path = Paths.get("C:/Users/piyush_kumar/Downloads/A.mp4");
        System.out.println(path.getRoot());
        System.out.println(path.getFileSystem().getFileStores());
        System.out.println(path.getFileName());
        System.out.println(String.valueOf(path));

        byte[] data = Files.readAllBytes(path);


        // file data => binary 101011  => bytes => byte []

        Student student = Student.builder()
                .stuName("Piyush")
                .fileName("A.mp4")
                .fileType("video/mp4")
                .fileData(data)
                .build();

        return studentRepository.save(student);
    }







}
































//
//@GetMapping("/v/{id}")
//public ResponseEntity<Resource> streamVideo(
//        @PathVariable Long id,
//        @RequestHeader HttpHeaders headers) throws IOException {
//
//    Student student = studentService.getStudentById(id);
//    byte[] videoBytes = student.getFileData(); // store video in DB
//    long contentLength = videoBytes.length;
//    String fileName = student.getFileName();
//
//    // Check if Range header is present
//    List<HttpRange> ranges = headers.getRange();
//    HttpHeaders responseHeaders = new HttpHeaders();
//    responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION,
//            ContentDisposition.inline().filename(fileName).build().toString());
//    responseHeaders.set(HttpHeaders.ACCEPT_RANGES, "bytes");
//
//    InputStreamResource inputStreamResource;
//    HttpStatus status;
//
//    if (ranges.isEmpty()) {
//        // No Range header: send full file
//        inputStreamResource = new InputStreamResource(new ByteArrayInputStream(videoBytes));
//        responseHeaders.setContentLength(contentLength);
//        status = HttpStatus.OK;
//    } else {
//        // Range header present: send partial content
//        HttpRange range = ranges.get(0);
//        long start = range.getRangeStart(contentLength);
//        long end = range.getRangeEnd(contentLength);
//
//        long rangeLength = end - start + 1;
//        byte[] partialBytes = new byte[(int) rangeLength];
//        System.arraycopy(videoBytes, (int) start, partialBytes, 0, (int) rangeLength);
//
//        inputStreamResource = new InputStreamResource(new ByteArrayInputStream(partialBytes));
//        responseHeaders.setContentLength(rangeLength);
//        responseHeaders.set(HttpHeaders.CONTENT_RANGE,
//                "bytes " + start + "-" + end + "/" + contentLength);
//        status = HttpStatus.PARTIAL_CONTENT;
//    }
//
//    // Set Content-Type based on file extension
//    MediaType mediaType = MediaTypeFactory.getMediaType(fileName)
//            .orElse(MediaType.APPLICATION_OCTET_STREAM);
//    responseHeaders.setContentType(mediaType);
//
//    return new ResponseEntity<>(inputStreamResource, responseHeaders, status);
//}