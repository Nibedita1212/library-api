package com.example.library.controller;

import com.example.library.dto.IssueRequest;
import com.example.library.dto.IssueResponse;
import com.example.library.service.IssueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @PostMapping
    public ResponseEntity<IssueResponse> issue(@Valid @RequestBody IssueRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(IssueResponse.from(issueService.issue(req)));
    }

    @GetMapping
    public List<IssueResponse> list() {
        return issueService.findAll().stream().map(IssueResponse::from).toList();
    }

    @PutMapping("/{id}/return")
    public IssueResponse returnBook(@PathVariable Long id) {
        return IssueResponse.from(issueService.returnBook(id));
    }
}
