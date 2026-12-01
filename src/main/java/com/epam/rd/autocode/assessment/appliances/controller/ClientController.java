package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientRequestDTO;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.validation.OnCreate;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/clients")
public class ClientController {

    private static final String LIST_VIEW = "client/clients";
    private static final String FORM_VIEW = "client/newClient";
    private static final String REDIRECT_LIST = "redirect:/clients";

    private final ClientService service;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("clients", service.getAll());
        return LIST_VIEW;
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("client", new ClientRequestDTO());
        return FORM_VIEW;
    }

    // Default must be listed too, otherwise ONLY OnCreate rules are checked
    @PostMapping("/add-client")
    public String create(@Validated({Default.class, OnCreate.class}) @ModelAttribute("client") ClientRequestDTO dto,
                         BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        service.create(dto);
        redirect.addFlashAttribute("success", "message.saved");
        return REDIRECT_LIST;
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("client", service.getForEdit(id));
        return FORM_VIEW;
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Validated(Default.class) @ModelAttribute("client") ClientRequestDTO dto,
                         BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        service.update(id, dto);
        redirect.addFlashAttribute("success", "message.saved");
        return REDIRECT_LIST;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        service.deleteById(id);
        redirect.addFlashAttribute("success", "message.deleted");
        return REDIRECT_LIST;
    }
}
