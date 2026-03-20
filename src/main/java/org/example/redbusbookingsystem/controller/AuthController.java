package org.example.redbusbookingsystem.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.redbusbookingsystem.dto.UserDTO;
import org.example.redbusbookingsystem.entities.User;
import org.example.redbusbookingsystem.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @GetMapping("/")
    public String home() {
        return "Home Sweet Home";
    }

    @PostMapping("/create")
    public String create(@RequestBody UserDTO userDTO) {
        if (userService.create(userDTO.getUsername(), userDTO.getPassword())) {
            return "User Created Successfully";
        }
        return "User did not created";
    }

    @GetMapping("/abc/admin/abc")
    public String helloTest(){
        return "Hello";
    }

    @PostMapping("/login")
    public String login(@RequestBody UserDTO userDTO, HttpServletRequest request) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(userDTO.getUsername(), userDTO.getPassword());
        Authentication authentication = authenticationManager.authenticate(authenticationToken); // catching AuthenticationException

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        request.getSession(true).setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        User user = (User) authentication.getPrincipal();
        Long userId = user.getId();

        HttpSession httpSession = request.getSession();
        httpSession.setAttribute("userId", userId);

        return "Login Success. Session Created and UserId saved";

    }

    @PostMapping("/signout")
    public ResponseEntity<String> logOut(HttpSession httpSession){
        httpSession.invalidate();
        SecurityContextHolder.clearContext();
        return new ResponseEntity<>("Logout Success", HttpStatus.OK);
    }


}