package com.in28minutes.shinn;

import java.util.List;
import java.util.Arrays;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CourseController {

    @RequestMapping("/courses")
    public List<Course> RetrieveAllCourses() {
        return Arrays.asList(
                new Course(1, "Learn Spring Boot", "In28Minutes"),
                new Course(2, "Learn DevOps", "In28Minutes"),
                new Course(3, "Learn shit", "Amazon")
        );
    }
}
