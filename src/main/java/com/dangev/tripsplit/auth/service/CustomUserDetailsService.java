package com.dangev.tripsplit.auth.service;

import com.dangev.tripsplit.model.User;
import org.springframework.security.core.userdetails.UserDetails;

public interface CustomUserDetailsService {
    UserDetails loadUserByUsername(String email);
    User getCurrentUser();
}
