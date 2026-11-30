package com.travelplanner.controller;

import com.travelplanner.model.TestEntity;
import com.travelplanner.repository.TestRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestDbController {

    private final TestRepository testRepository;

    public TestDbController(TestRepository testRepository) {
        this.testRepository = testRepository;
    }

    @PostMapping("/test-db")
    public TestEntity testDb(@RequestBody TestEntity testEntity) {
        return testRepository.save(testEntity);
    }
}
