package com.fbook.admin_service.controller;

import com.fbook.admin_service.dto.req.MembershipRequest;
import com.fbook.admin_service.dto.res.MembershipResponse;
import com.fbook.admin_service.dto.res.UserMembershipResponse;
import com.fbook.admin_service.service.MembershipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/memberships")
@RequiredArgsConstructor
public class MembershipController {

    private final MembershipService membershipService;

    // GET: Lấy tất cả memberships
    @GetMapping
    public ResponseEntity<List<MembershipResponse>> getAllMemberships() {
        List<MembershipResponse> memberships = membershipService.getAllMemberships();
        return ResponseEntity.ok(memberships);
    }

    // GET: Lấy membership theo ID
    @GetMapping("/{id}")
    public ResponseEntity<MembershipResponse> getMembershipById(@PathVariable Long id) {
        MembershipResponse membership = membershipService.getMembershipById(id);
        return ResponseEntity.ok(membership);
    }

    // POST: Tạo mới membership
    @PostMapping
    public ResponseEntity<MembershipResponse> createMembership(@RequestBody MembershipRequest request) {
        MembershipResponse created = membershipService.createMembership(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT: Cập nhật membership
    @PutMapping("/{id}")
    public ResponseEntity<MembershipResponse> updateMembership(
            @PathVariable Long id,
            @RequestBody MembershipRequest request) {
        MembershipResponse updated = membershipService.updateMembership(id, request);
        return ResponseEntity.ok(updated);
    }

    // GET: Lấy tất cả users và membership của họ
    @GetMapping("/users")
    public ResponseEntity<List<UserMembershipResponse>> getAllUsersWithMembership() {
        List<UserMembershipResponse> users = membershipService.getAllUsersWithMembership();
        return ResponseEntity.ok(users);
    }
}
