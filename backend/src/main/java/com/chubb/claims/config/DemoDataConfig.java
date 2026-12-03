package com.chubb.claims.config;
import com.chubb.claims.entity.*;import com.chubb.claims.repository.UserRepository;import org.springframework.boot.CommandLineRunner;import org.springframework.context.annotation.Bean;import org.springframework.context.annotation.Configuration;import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration public class DemoDataConfig {
 @Bean CommandLineRunner seedUsers(UserRepository users,PasswordEncoder encoder){return args->{if(users.findByEmail("officer@chubb.demo").isEmpty())users.save(new AppUser("officer@chubb.demo",encoder.encode("Officer@123"),"Demo Claims Officer",Role.OFFICER));if(users.findByEmail("customer@chubb.demo").isEmpty())users.save(new AppUser("customer@chubb.demo",encoder.encode("Customer@123"),"Demo Claimant",Role.CLAIMANT));};}
}
