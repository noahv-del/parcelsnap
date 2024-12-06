package be.kdg.integration3.security;

import be.kdg.integration3.domain.AppUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class CustomUserDetails implements UserDetails {
    private String profileImagePath;
    private final AppUser appUser;

    public CustomUserDetails(AppUser appUser) {
        this.appUser = appUser;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null; // You can map roles to authorities here if needed
    }

    @Override
    public String getPassword() {
        return appUser.getPassword();
    }

    @Override
    public String getUsername() {
        return appUser.getUsername();
    }


    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Set to false if credentials expiration handling is needed
    }

    @Override
    public boolean isEnabled() {
        return true; // Set to false if account activation/deactivation is needed
    }

    // Add custom method to retrieve the id
    public Long getId() {
        return appUser.getId();
    }
    public String getProfileImagePath() {
        return (profileImagePath != null) ? profileImagePath : "/images/user/user_default.png";
    }

}

