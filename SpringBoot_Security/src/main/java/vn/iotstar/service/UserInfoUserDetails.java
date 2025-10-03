package vn.iotstar.service;

import vn.iotstar.entity.UserInfo;
import java.util.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class UserInfoUserDetails implements UserDetails {
    private final UserInfo ui;

    public UserInfoUserDetails(UserInfo ui) {
        this.ui = ui;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (ui.getRoles() == null || ui.getRoles().isBlank()) return List.of();
        String[] parts = ui.getRoles().split(",");
        List<GrantedAuthority> list = new ArrayList<>();
        for (String r : parts) list.add(new SimpleGrantedAuthority(r.trim()));
        return list;
    }

    @Override public String getPassword() { return ui.getPassword(); }
    @Override public String getUsername() { return ui.getUsername(); }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return ui.isEnabled(); }

    // Expose user id to construct redirect URL like /customers/{id}
    public Long getId() { return ui.getId(); }
}
