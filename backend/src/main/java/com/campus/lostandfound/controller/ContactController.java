package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.ContactRequestDto;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public Result<Map<String, Object>> createContact(@Valid @RequestBody ContactRequestDto request) {
        Map<String, Object> result = contactService.createContact(request);
        return Result.success(result);
    }

    @GetMapping("/my-contacts")
    public Result<Map<String, Object>> getMySentContacts() {
        Map<String, Object> result = contactService.getMySentContacts();
        return Result.success(result);
    }

    @GetMapping("/received")
    public Result<Map<String, Object>> getMyReceivedContacts() {
        Map<String, Object> result = contactService.getMyReceivedContacts();
        return Result.success(result);
    }

    @PutMapping("/{id}/review")
    public Result<Void> reviewContact(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String status = body.get("status");
        String rejectReason = body.get("rejectReason");
        contactService.reviewContact(id, status, rejectReason);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteContact(@PathVariable Long id) {
        contactService.deleteContact(id);
        return Result.success(null);
    }
}