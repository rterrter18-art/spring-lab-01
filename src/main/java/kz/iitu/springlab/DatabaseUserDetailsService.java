package kz.iitu.springlab;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final SecurityUserRepository securityUserRepository;

    public DatabaseUserDetailsService(
            SecurityUserRepository securityUserRepository) {

        this.securityUserRepository = securityUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        SecurityUser securityUser = securityUserRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found: " + username
                        )
                );

        return User.withUsername(securityUser.getUsername())
                .password(securityUser.getPassword())
                .roles(securityUser.getRole())
                .disabled(!securityUser.isEnabled())
                .build();
    }
}