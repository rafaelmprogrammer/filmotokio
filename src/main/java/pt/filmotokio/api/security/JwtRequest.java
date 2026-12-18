package pt.filmotokio.api.security;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Corpo do pedido de login (POST /api/login): username + password.
 * @NoArgsConstructor é necessário para o Jackson conseguir criar o
 * objeto vazio e preenchê-lo a partir do JSON recebido.
 */
@Getter
@Setter
@NoArgsConstructor
public class JwtRequest {

    private String username;
    private String password;

    public JwtRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
}