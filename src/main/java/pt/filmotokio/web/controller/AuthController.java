package pt.filmotokio.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pt.filmotokio.core.model.User;
import pt.filmotokio.core.service.UserService;

/**
 * Controlador de autenticação: página inicial, login, e registo
 * (usado tanto por visitantes como por ADMIN a criar outros utilizadores).
 */
@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    // GET: mostra o formulário de login. O POST é tratado automaticamente
    // pelo Spring Security (loginProcessingUrl no WebSecurityConfig).
    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("loginError", "Utilizador ou password inválidos.");
        }
        return "login";
    }

    @GetMapping("/registo")
    public String showRegisterForm(Model model, Authentication authentication) {
        model.addAttribute("user", new User());
        model.addAttribute("isAdmin", isCurrentUserAdmin(authentication));
        return "registo";
    }

    @PostMapping("/registo")
    public String processRegister(@ModelAttribute("user") User user,
                                   @RequestParam(value = "role", required = false) String role,
                                   Authentication authentication,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {

        boolean isAdmin = isCurrentUserAdmin(authentication);

        // Erros de validação: voltamos a mostrar o formulário diretamente
        // (sem redirect) para o utilizador poder corrigir. Não há risco
        // de reenvio duplicado problemático aqui, porque um F5 repetiria
        // a mesma validação e mostraria o mesmo erro.
        if (userService.existsByUsername(user.getUsername())) {
            model.addAttribute("registerError", "Já existe um utilizador com esse username.");
            model.addAttribute("isAdmin", isAdmin);
            return "registo";
        }
        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("registerError", "Já existe um utilizador com esse email.");
            model.addAttribute("isAdmin", isAdmin);
            return "registo";
        }

        if (isAdmin && role != null && !role.isBlank()) {
            userService.registerWithRole(user, role);
        } else {
            userService.registerAsUser(user);
        }

        // Sucesso: redireciona (Post/Redirect/Get), para um F5 a seguir
        // não reenviar o POST e tentar criar o mesmo utilizador outra vez.
        redirectAttributes.addFlashAttribute("registerSuccess", true);
        return "redirect:/registo";
    }

    private boolean isCurrentUserAdmin(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (authority.getAuthority().equals("ROLE_ADMIN")) {
                return true;
            }
        }
        return false;
    }
}