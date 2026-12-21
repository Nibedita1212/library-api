package com.example.library.controller;

import com.example.library.dto.MemberRequest;
import com.example.library.model.Member;
import com.example.library.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<Member> create(@Valid @RequestBody MemberRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.create(req));
    }

    @GetMapping
    public List<Member> list() {
        return memberService.findAll();
    }

    @GetMapping("/{id}")
    public Member get(@PathVariable Long id) {
        return memberService.findById(id);
    }
}
