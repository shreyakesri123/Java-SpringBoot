package com.example.jwt.service;

import com.example.jwt.repository.UserRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

//@Service tells Spring Boot that this class is a Spring-managed bean.
//Spring will automatically create its object and make it available
//wherever dependency injection is required.
@Service
public class CustomUserDetailsService implements UserDetailsService {

 // UserRepository is used to communicate with the database.
 // It helps us find user details using the email address.
 //
 // final means this variable must be initialized only once,
 // generally through the constructor.
 private final UserRepository userRepository;

 // Constructor injection:
 // Spring automatically passes the UserRepository object
 // when it creates CustomUserDetailsService.
 //
 // Why constructor injection?
 // 1. Avoids creating repository objects manually.
 // 2. Makes dependency management easier.
 // 3. Ensures that the repository is available when needed.
 public CustomUserDetailsService(UserRepository userRepository) {

     // 'this.userRepository' refers to the class-level variable.
     // 'userRepository' refers to the constructor parameter.
     // We are assigning the injected repository object
     // to the class-level variable.
     this.userRepository = userRepository;
 }

 // @Override means we are implementing a method
 // already declared in the UserDetailsService interface.
 @Override
 public UserDetails loadUserByUsername(String email)
         throws UsernameNotFoundException {

     // This method is called by Spring Security during authentication.
     //
     // The email entered by the user during login is received here.
     //
     // findByEmail(email):
     // Searches the database for a user having this email.
     //
     // Optional:
     // The repository returns Optional because the user
     // may or may not exist in the database.
     return userRepository.findByEmail(email)

             // orElseThrow():
             // If the user exists, return the User object.
             // If the user does not exist, throw an exception.
             //
             // UsernameNotFoundException:
             // A Spring Security exception indicating that
             // the requested user could not be found.
             .orElseThrow(() ->

                     // Create and throw the exception
                     // if no matching email is found.
                     new UsernameNotFoundException("User not found"));
 }
}