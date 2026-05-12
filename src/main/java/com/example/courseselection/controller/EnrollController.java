package com.example.courseselection.controller;

import com.example.courseselection.dto.ImportRequest;
import com.example.courseselection.dto.ProcessResult;
import com.example.courseselection.dto.SearchRequest;
import com.example.courseselection.service.EnrollService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollController {
    private final EnrollService enrollService;

    public EnrollController(EnrollService enrollService) {
        this.enrollService = enrollService;
    }

    @GetMapping
    public ProcessResult list() {
        return enrollService.getAllRecords();
    }

    @PostMapping("/import")
    public ProcessResult importCsv(@RequestBody ImportRequest request) {
        return enrollService.importCsv(request == null ? "" : request.getCsvText());
    }

    @PostMapping("/search")
    public ProcessResult search(@RequestBody SearchRequest request) {
        return enrollService.search(request == null ? new SearchRequest() : request);
    }
}
