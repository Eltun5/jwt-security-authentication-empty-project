package com.test.test.security.service;

import com.test.test.modul.User;
import com.test.test.security.modul.CustomUserDetails;
import com.test.test.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        return getCustomUserDetails(userService.getByUserName(userName));
    }

    public CustomUserDetails getCustomUserDetails(User user) {
        return new CustomUserDetails(user);
    }
}
