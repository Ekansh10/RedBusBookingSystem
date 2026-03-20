package org.example.redbusbookingsystem.services;

import org.example.redbusbookingsystem.entities.User;
import org.example.redbusbookingsystem.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDetails user = userRepository.findByUsername(username);

        if (user == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        return user;
    }

    public boolean create(String username, String password) {
        User user = new User(username, passwordEncoder.encode(password), "user");
        userRepository.save(user);
        return true;
    }

    public boolean createAdmin() {
        User user = new User("admin", passwordEncoder.encode("admin"), "admin");
        userRepository.save(user);
        return true;
    }

    public boolean isAdminPresent() {
        return userRepository.findByRole("admin") != null;
    }
}