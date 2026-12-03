
package com.chubb.claims.controller;

import com.chubb.claims.dto.ApiDtos.DashboardResponse;
import com.chubb.claims.entity.Role;
import com.chubb.claims.repository.UserRepository;
import com.chubb.claims.service.ClaimService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final ClaimService service;
    private final UserRepository users;

    public DashboardController(
            ClaimService service,
            UserRepository users) {
        this.service = service;
        this.users = users;
    }

    @GetMapping
    public DashboardResponse dashboard(Authentication authentication) {

        Role role = users.findByEmail(authentication.getName())
                .orElseThrow()
                .getRole();

        if (role == Role.CLAIMANT) {
            throw new AccessDeniedException(
                    "Officer access required"
            );
        }

        return service.dashboard();
    }
}
