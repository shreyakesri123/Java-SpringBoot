package com.example.jwt.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String role = "ROLE_USER";

    public User() {
    }

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    @Override
    public String getUsername() {
        return email;
    }
  /**
    * - GrantedAuthority = Spring Security permission interface.
     SimpleGrantedAuthority = Object representing a permission.
     List.of() = Creates a collection of permissions.
     getAuthorities() = Returns all permissions assigned to the logged-in user.
 */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }
   //Is the account still valid?
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
   //Is the account unlocked?
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
   //Is the password still valid?
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
  //Is the account enabled?
    @Override
    public boolean isEnabled() {
        return true;
    }
}
