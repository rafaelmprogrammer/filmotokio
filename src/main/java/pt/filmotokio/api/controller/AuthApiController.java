package pt.filmotokio.api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pt.filmotokio.api.security.JwtRequest;
import pt.filmotokio.api.security.JwtResponse;
import pt.filmotokio.api.security.JwtTokenUtil;
import pt.filmotokio.web.security.UserDetailsServiceImpl;

/**
 * Endpoint de autenticação da API REST.
 * Reutiliza o mesmo UserDetailsServiceImpl da aplicação web — não há
 * duplicação de lógica de validação de utilizadores entre web e API.
 */
@RestController
@RequestMapping("/api")
public class AuthApiController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody JwtRequest authenticationRequest) {

        // 1. Valida username/password contra a base de dados (BCrypt).
        //    Se falhar, o Spring Security lança BadCredentialsException.
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authenticationRequest.getUsername(),
                            authenticationRequest.getPassword()));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Utilizador ou password inválidos.");
        }

        // 2. Só depois de validado é que geramos o token JWT.
        UserDetails userDetails = userDetailsService.loadUserByUsername(authenticationRequest.getUsername());
        String token = jwtTokenUtil.generateToken(userDetails);

        return ResponseEntity.ok(new JwtResponse(token));
    }
}