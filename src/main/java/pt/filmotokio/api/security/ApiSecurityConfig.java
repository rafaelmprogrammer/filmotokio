package pt.filmotokio.api.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import pt.filmotokio.web.security.UserDetailsServiceImpl;

/**
 * Configuração de segurança da API REST (autenticação por JWT, sem sessão).
 *
 * Coexiste com WebSecurityConfig (segurança por sessão/formulário, para a
 * aplicação web) na mesma aplicação Spring Boot. @Order(1) garante que esta
 * configuração é avaliada primeiro; antMatcher("/api/**") limita-a apenas
 * a esse conjunto de URLs — tudo o resto cai na configuração da web
 * (@Order(2), sem restrição de URL).
 */
@Configuration
@Order(1)
public class ApiSecurityConfig extends WebSecurityConfigurerAdapter {

    // Reutiliza o mesmo UserDetailsServiceImpl e PasswordEncoder da aplicação
    // web — evita duplicar a lógica de validação de utilizadores.
    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private JwtRequestFilter jwtRequestFilter;

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
    }

    // Expõe o AuthenticationManager como bean, para poder ser injetado
    // no AuthApiController (usado no endpoint /api/login).
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .antMatcher("/api/**")
            // CSRF protege formulários com sessão/cookies; não faz sentido
            // numa API stateless com JWT — o próprio token já garante isso.
            .csrf().disable()
            .authorizeRequests()
                .antMatchers("/api/login",
                             "/api/swagger-ui/**", "/api/swagger-ui.html", "/api/v3/api-docs/**")
                .permitAll()
                .anyRequest().authenticated()
            .and()
            .exceptionHandling().authenticationEntryPoint(jwtAuthenticationEntryPoint)
            .and()
            // STATELESS: nunca criar/usar sessões para pedidos à API.
            // Cada pedido tem de trazer o seu próprio token JWT.
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);

        // Regista o filtro JWT antes do filtro padrão de autenticação do
        // Spring, para o token ser lido e validado logo no início do pedido.
        http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
    }
}