package com.poly.lumina.security;

import com.poly.lumina.entity.User;
import com.poly.lumina.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserService userService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User googleUser = super.loadUser(userRequest);

        User user = userService.findOrCreateGoogleUser(
                googleUser.getAttribute("email"),
                googleUser.getAttribute("name"),
                googleUser.getAttribute("sub"));

        return new CustomUserDetails(user, userService.getRoles(user), googleUser.getAttributes());
    }
}
