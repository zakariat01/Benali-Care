package com.benali.clinic.controller.web;

import com.benali.clinic.dto.SecretaryForm;
import com.benali.clinic.model.Role;
import com.benali.clinic.model.User;
import com.benali.clinic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class SecretaryWebController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/secretaries")
    public String list(Model model) {
        model.addAttribute("secretaries", userRepository.findByRole(Role.SECRETAIRE));
        return "secretaries/list";
    }

    @GetMapping({"/secretary", "/secretaires"})
    public String aliases() {
        return "redirect:/secretaries";
    }

    @GetMapping("/secretaries/add")
    public String addForm(Model model) {
        model.addAttribute("form", new SecretaryForm());
        return "secretaries/add";
    }

    @PostMapping("/secretaries/add")
    public String addSubmit(@ModelAttribute("form") SecretaryForm form,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        String username = normalize(form.getUsername());
        form.setUsername(username);

        if (username.isBlank()) {
            model.addAttribute("error", "Le nom d'utilisateur est obligatoire.");
            return "secretaries/add";
        }
        if (isBlank(form.getPassword())) {
            model.addAttribute("error", "Le mot de passe est obligatoire.");
            return "secretaries/add";
        }
        if (userRepository.existsByUsername(username)) {
            model.addAttribute("error", "Ce nom d'utilisateur existe deja.");
            return "secretaries/add";
        }

        userRepository.save(User.builder()
                .username(username)
                .password(passwordEncoder.encode(form.getPassword()))
                .role(Role.SECRETAIRE)
                .build());

        redirectAttributes.addFlashAttribute("success", "Compte secretaire cree.");
        return "redirect:/secretaries";
    }

    @GetMapping("/secretaries/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        User secretary = findSecretary(id);
        SecretaryForm form = new SecretaryForm();
        form.setUsername(secretary.getUsername());

        model.addAttribute("secretary", secretary);
        model.addAttribute("form", form);
        return "secretaries/edit";
    }

    @PostMapping("/secretaries/edit/{id}")
    public String editSubmit(@PathVariable Long id,
                             @ModelAttribute("form") SecretaryForm form,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User secretary = findSecretary(id);
        String username = normalize(form.getUsername());
        form.setUsername(username);

        if (username.isBlank()) {
            model.addAttribute("secretary", secretary);
            model.addAttribute("error", "Le nom d'utilisateur est obligatoire.");
            return "secretaries/edit";
        }

        Optional<User> existingUser = userRepository.findByUsername(username);
        if (existingUser.isPresent() && !existingUser.get().getId().equals(secretary.getId())) {
            model.addAttribute("secretary", secretary);
            model.addAttribute("error", "Ce nom d'utilisateur existe deja.");
            return "secretaries/edit";
        }

        secretary.setUsername(username);
        if (!isBlank(form.getPassword())) {
            secretary.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        userRepository.save(secretary);

        redirectAttributes.addFlashAttribute("success", "Compte secretaire modifie.");
        return "redirect:/secretaries";
    }

    @GetMapping("/secretaries/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User secretary = findSecretary(id);
        userRepository.delete(secretary);
        redirectAttributes.addFlashAttribute("success", "Compte secretaire supprime.");
        return "redirect:/secretaries";
    }

    private User findSecretary(Long id) {
        return userRepository.findById(id)
                .filter(user -> user.getRole() == Role.SECRETAIRE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
