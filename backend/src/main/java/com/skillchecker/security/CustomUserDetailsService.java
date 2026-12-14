package com.skillchecker.security;

import com.skillchecker.entity.Recruiter;
import com.skillchecker.repository.RecruiterRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final RecruiterRepository recruiterRepository;

    public CustomUserDetailsService(RecruiterRepository recruiterRepository) {
        this.recruiterRepository = recruiterRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Recruiter recruiter = recruiterRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Recruiter not found: " + email));

        return new User(
                recruiter.getEmail(),
                recruiter.getPasswordHash(),
                List.of(new SimpleGrantedAuthority("ROLE_RECRUITER"))
        );
    }
}
