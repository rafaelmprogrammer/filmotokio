package pt.filmotokio.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pt.filmotokio.core.model.Person;
import pt.filmotokio.core.model.TypePersonEnum;
import pt.filmotokio.core.service.PersonService;

/**
 * Controlador das pessoas (atores, realizadores, guionistas, músicos e
 * fotógrafos): criação por qualquer utilizador autenticado; listagem,
 * edição e remoção reservadas a administradores (ver WebSecurityConfig).
 */
@Controller
public class PersonController {

    @Autowired
    private PersonService personService;

    // ===================== Criar pessoa =====================

    // GET: mostra o formulário vazio
    @GetMapping("/new-person")
    public String showForm(Model model) {
        prepareForm(model, new Person(), "/new-person", false);
        return "new-person";
    }

    // POST: processa o formulário e grava na BD.
    // Termina com um redirect (padrão Post/Redirect/Get), não devolvendo
    // o template diretamente — evita que um F5 depois de submeter
    // reenvie o POST e crie uma pessoa duplicada.
    @PostMapping("/new-person")
    public String processForm(@ModelAttribute("person") Person person,
                               RedirectAttributes redirectAttributes) {
        personService.save(person);
        redirectAttributes.addFlashAttribute("successMessage", "Pessoa criada com sucesso!");
        return "redirect:/new-person";
    }

    // ===================== Gestão de pessoas (ADMIN) =====================

    @GetMapping("/persons")
    public String list(Model model) {
        model.addAttribute("persons", personService.findAllSorted());
        return "persons";
    }

    @GetMapping("/person/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Person person = personService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pessoa não encontrada: " + id));
        prepareForm(model, person, "/person/" + id + "/edit", true);
        return "new-person";
    }

    @PostMapping("/person/{id}/edit")
    public String processEditForm(@PathVariable Long id,
                                   @ModelAttribute("person") Person data,
                                   RedirectAttributes redirectAttributes) {
        personService.update(id, data);
        redirectAttributes.addFlashAttribute("successMessage", "Pessoa atualizada com sucesso!");
        return "redirect:/persons";
    }

    @PostMapping("/person/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            personService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Pessoa apagada.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/persons";
    }

    // O mesmo template (new-person.html) serve para criar e para editar
    private void prepareForm(Model model, Person person, String formAction, boolean editing) {
        model.addAttribute("person", person);
        model.addAttribute("formAction", formAction);
        model.addAttribute("editing", editing);
        // Passamos os valores do enum para preencher o combo "Tipo" no HTML
        model.addAttribute("types", TypePersonEnum.values());
    }
}
