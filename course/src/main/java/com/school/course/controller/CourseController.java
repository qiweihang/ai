package com.school.course.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.school.course.common.result.Result;
import com.school.course.entity.Course;
import com.school.course.service.CourseService;
import com.school.course.util.OssUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final OssUtil ossUtil;

    @PostMapping
    public boolean save(@RequestBody Course course) {
        return courseService.save(course);
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return courseService.removeById(id);
    }

    @PutMapping
    public boolean update(@RequestBody Course course) {
        return courseService.updateById(course);
    }

    @GetMapping("/{id}")
    public Course getById(@PathVariable Long id) {
        return courseService.getById(id);
    }

    @GetMapping("/list")
    public List<Course> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String teacher) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), Course::getName, name)
               .like(StringUtils.hasText(teacher), Course::getTeacher, teacher)
               .orderByDesc(Course::getCreateTime);
        return courseService.list(wrapper);
    }

    @PostMapping("/upload-image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("文件不能为空");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.fail("仅支持上传图片文件");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.fail("图片大小不能超过5MB");
        }
        try {
            String imageUrl = ossUtil.upload(file.getInputStream(), file.getOriginalFilename());
            return Result.ok(imageUrl);
        } catch (Exception e) {
            return Result.fail("图片上传失败: " + e.getMessage());
        }
    }
}
