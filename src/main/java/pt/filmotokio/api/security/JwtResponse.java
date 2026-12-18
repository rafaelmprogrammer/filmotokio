package pt.filmotokio.api.security;

import lombok.Getter;

import java.io.Serializable;

/**
 * Resposta devolvida pelo endpoint de login (POST /api/login) quando
 * as credenciais são válidas: só o token, nada mais.
 */
@Getter
public class JwtResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String token;

    public JwtResponse(String token) {
        this.token = token;
    }
}