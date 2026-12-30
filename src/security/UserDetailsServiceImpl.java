package com.example.ecommerce.security;

import com.example.ecommerce.model.AppUser;
import com.example.ecommerce.model.AppUserRole;
import com.example.ecommerce.repository.AppUserRepository;
import com.example.ecommerce.repository.AppUserRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);
    private final AppUserRepository userRepository;
    private final AppUserRoleRepository userRoleRepository;

    public UserDetailsServiceImpl(
            AppUserRepository userRepository,
            AppUserRoleRepository userRoleRepository) {

        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {

        AppUser account = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        // Correct accessor from the existing AppUser entity.
        if (!account.getIsActive()) {
            throw new UsernameNotFoundException("Account is inactive");
        }

        List<SimpleGrantedAuthority> authorities =
                userRoleRepository.findByUserUserId(account.getUserId())
                        .stream()
                        .map(AppUserRole::getRole)
                        .map(role -> new SimpleGrantedAuthority(
                                "ROLE_" + role.getRoleName()))
                        .toList();

        logger.info("Loaded account '{}' with authorities: {}", account.getUsername(), authorities);

        return User.withUsername(account.getUsername())
                .password(account.getPasswordHash())
                .authorities(authorities)
                .build();
    }
}