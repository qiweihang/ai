package com.school.api.course;

import com.school.api.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "course-service")
public interface CourseClient {

    @GetMapping("/course/{id}")
    Result<CourseDTO> getById(@PathVariable Long id);

    @GetMapping("/course/list")
    Result<List<CourseDTO>> list(@RequestParam(required = false) String name,
                                 @RequestParam(required = false) String teacher);

    @PostMapping("/course")
    Result<Boolean> save(@RequestBody CourseDTO dto);

    @PutMapping("/course")
    Result<Boolean> update(@RequestBody CourseDTO dto);

    @DeleteMapping("/course/{id}")
    Result<Boolean> delete(@PathVariable Long id);
}
