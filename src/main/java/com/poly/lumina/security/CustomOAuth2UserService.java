package com.poly.lumina.security;

import com.poly.lumina.entity.Role;
import com.poly.lumina.entity.User;
import com.poly.lumina.entity.UserRole;
import com.poly.lumina.entity.UserRoleId;
import com.poly.lumina.repository.RoleRepository;
import com.poly.lumina.repository.UserRepository;
import com.poly.lumina.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);

        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        
        // Google might return sub as id
        String username = "google_" + oauth2User.getAttribute("sub");

        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();
        } else {
            // Auto register new user
            user = new User();
            user.setEmail(email);
            user.setFullname(name);
            user.setUsername(username);
            user.setPassword(""); // Empty password for OAuth2 users
            user.setIsActive(true);
            user.setCreatedAt(Instant.now());
            user = userRepository.save(user);

            // Assign default role USER
            Optional<Role> roleOpt = roleRepository.findById("USER");
            if (roleOpt.isPresent()) {
                Role role = roleOpt.get();
                UserRole userRole = new UserRole();
                UserRoleId userRoleId = new UserRoleId();
                userRoleId.setUserId(user.getId());
                userRoleId.setRoleId(role.getId());
                userRole.setId(userRoleId);
                userRole.setUser(user);
                userRole.setRole(role);
                userRoleRepository.save(userRole);
            }
        }

        List<UserRole> roles = userRoleRepository.findByUser(user);

        return new CustomUserDetails(user, roles, oauth2User.getAttributes());
    }
}
