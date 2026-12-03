package com.chubb.claims.controller;
import com.chubb.claims.dto.ApiDtos.*;
import com.chubb.claims.dto.ApiDtos.AdditionalInfoRequest;
import com.chubb.claims.entity.Role;import com.chubb.claims.repository.UserRepository;import com.chubb.claims.service.ClaimService;import jakarta.validation.Valid;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/claims") public class ClaimController {
 private final ClaimService service;private final UserRepository users;
 public ClaimController(ClaimService service,UserRepository users){this.service=service;this.users=users;}
 private String email(Authentication a){return a.getName();}private boolean officer(Authentication a){return users.findByEmail(email(a)).map(u->u.getRole()!=Role.CLAIMANT).orElse(false);}
 @PostMapping public ClaimResponse create(@Valid @RequestBody CreateClaimRequest r,Authentication a){return service.create(r,email(a));}
 @GetMapping public List<ClaimResponse> list(Authentication a){return service.list(email(a),officer(a));}
 @GetMapping("/{ref}") public ClaimResponse get(@PathVariable String ref,Authentication a){return service.get(ref,email(a),officer(a));}
 @GetMapping("/{ref}/history") public List<HistoryResponse> history(@PathVariable String ref,Authentication a){return service.history(ref,email(a),officer(a));}
 @PutMapping("/{ref}/assign") public ClaimResponse assign(@PathVariable String ref,@Valid @RequestBody AssignRequest r,Authentication a){return service.assign(ref,r.officerId(),email(a));}
 @PatchMapping("/{ref}/status") public ClaimResponse status(@PathVariable String ref,@Valid @RequestBody StatusRequest r,Authentication a){return service.updateStatus(ref,r,email(a));}
 @PostMapping("/{ref}/decision") public ClaimResponse decide(@PathVariable String ref,@Valid @RequestBody DecisionRequest r,Authentication a){return service.decide(ref,r,email(a));}
 @PostMapping("/{ref}/additional-information")
 public ClaimResponse submitAdditionalInformation(
         @PathVariable String ref,
         @Valid @RequestBody AdditionalInfoRequest request,
         Authentication authentication) {

  return service.submitAdditionalInformation(
          ref,
          request,
          email(authentication)
  );
 }


 @GetMapping("/officers")
 public List<OfficerOption> officers(Authentication authentication) {
  if (!officer(authentication)) {
   throw new org.springframework.security.access.AccessDeniedException(
           "Only officers and administrators can view the officer list"
   );
  }

  return users.findAll().stream()
          .filter(u -> u.getRole() == Role.OFFICER)
          .map(u -> new OfficerOption(
                  u.getId(),
                  u.getFullName(),
                  u.getEmail()
          ))
          .toList();
 }

 @PostMapping("/{ref}/settle")
 public ClaimResponse settle(
         @PathVariable String ref,
         Authentication authentication) {

  return service.settle(ref, email(authentication));
 }

}
