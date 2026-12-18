package pt.filmotokio.web.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuração de segurança da aplicação web (autenticação por sessão).
 * Coexiste com ApiSecurityConfig (@Order(1), JWT, limitado a /api/**) —
 * esta configuração (@Order(2)) aplica-se a tudo o resto.
 */
@Configuration
@EnableWebSecurity
@Order(2)
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                // públicas: página inicial, login, registo (registo público de USER) e estáticos
                .antMatchers("/", "/login", "/registo", "/css/**", "/js/**", "/images/**", "/uploads/**").permitAll()
                // Melhoria pós-avaliação: edição e remoção de filmes e gestão de
                // pessoas só para administradores. Tem de vir antes de "/film/**",
                // porque o Spring Security usa a primeira regra que corresponder.
                .antMatchers("/film/*/edit", "/film/*/delete", "/persons", "/person/**").hasRole("ADMIN")
                // pesquisa e visualização de filmes: qualquer utilizador autenticado
                .antMatchers("/search-film", "/searched-film", "/film/**").authenticated()
                // Nota de conformidade: o "Definition of Done" da Fase 1 refere
                // "Gestão administrativa de filmes feita por Administradores",
                // mas a descrição detalhada de index.html diz que estas
                // funcionalidades são "mostradas aos utilizadores que tenham
                // efetuado login", sem restrição de papel. Optou-se por seguir
                // a descrição mais específica (ver documentação, Secção 6.10).
                .antMatchers("/new-film", "/new-person").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()
            .and()
            .formLogin()
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/", true)
                .permitAll()
            .and()
            .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .permitAll();
    }
}