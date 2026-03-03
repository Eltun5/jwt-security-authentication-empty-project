package com.test.test.security.oauth;

import com.test.test.modul.User;
import com.test.test.modul.enums.Role;
import com.test.test.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends OidcUserService {
    private final UserRepository userRepository;

    @Override
    @Transactional
    public OidcUser loadUser(OidcUserRequest userRequest) {
        OidcUser oidcUser = super.loadUser(userRequest);

        String userName = oidcUser.getAttribute("name");
        String googleId = oidcUser.getAttribute("sub");
        String email = oidcUser.getEmail();

        Optional<User> byUsername = userRepository.findByUsername(userName);
        Optional<User> byEmail = userRepository.findByEmail(email);

        User user;

        if (byUsername.isPresent()) {
            user = byUsername.get();
            user.setGoogleId(googleId);
            userRepository.save(user);
        } else if (byEmail.isPresent()) {
            user = byEmail.get();
            user.setGoogleId(googleId);
            userRepository.save(user);
        } else {
            user = User.builder()
                    .username(userName)
                    .googleId(googleId)
                    .email(email)
                    .role(Role.USER)
                    .build();
            userRepository.save(user);
        }

        return new CustomOidcUser(
                oidcUser,
                user.getId(),
                userName,
                user.getRole().name());
    }
}