package com.fbook.admin_service.service;

import com.fbook.admin_service.dto.req.MembershipRequest;
import com.fbook.admin_service.dto.res.MembershipResponse;
import com.fbook.admin_service.dto.res.UserMembershipResponse;

import java.util.List;

public interface MembershipService {
    List<MembershipResponse> getAllMemberships();
    MembershipResponse getMembershipById(Long id);
    MembershipResponse createMembership(MembershipRequest request);
    MembershipResponse updateMembership(Long id, MembershipRequest request);
    List<UserMembershipResponse> getAllUsersWithMembership();
}
