
package com.chubb.claims.service;

import com.chubb.claims.dto.ApiDtos.AuthResponse;
import com.chubb.claims.dto.ApiDtos.LoginRequest;
import com.chubb.claims.dto.ApiDtos.RegisterRequest;
import com.chubb.claims.entity.AppUser;
import com.chubb.claims.entity.Role;
import com.chubb.claims.repository.UserRepository;
import com.chubb.claims.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

 private final UserRepository users;
 private final PasswordEncoder encoder;
 private final JwtService jwt;

 public AuthService(
         UserRepository users,
         PasswordEncoder encoder,
         JwtService jwt) {
  this.users = users;
  this.encoder = encoder;
  this.jwt = jwt;
 }

 @Transactional
 public AuthResponse register(RegisterRequest request) {

  if (users.findByEmail(request.email().toLowerCase()).isPresent()) {
   throw new IllegalArgumentException("Email is already registered");
  }

  // Public self-registration must never grant staff privileges.
  Role role = Role.CLAIMANT;

  AppUser user = users.save(
          new AppUser(
                  request.email().toLowerCase(),
                  encoder.encode(request.password()),
                  request.fullName(),
                  role
          )
  );

  return response(user);
 }

 public AuthResponse login(LoginRequest request) {

  AppUser user = users.findByEmail(
          request.email().toLowerCase()
  ).orElseThrow(
          () -> new IllegalArgumentException("Invalid email or password")
  );

  if (!encoder.matches(
          request.password(),
          user.getPasswordHash())) {
   throw new IllegalArgumentException("Invalid email or password");
  }

  return response(user);
 }

 private AuthResponse response(AppUser user) {

  return new AuthResponse(
          jwt.generate(user.getEmail(), user.getRole().name()),
          user.getId(),
          user.getFullName(),
          user.getEmail(),
          user.getRole()
  );
 }
}
