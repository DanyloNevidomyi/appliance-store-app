package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerRequestDTO;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manufacturers")
public class ManufacturerController {

    private static final String LIST_VIEW = "manufacture/manufacturers";
    private static final String FORM_VIEW = "manufacture/newManufacturer";
    private static final String REDIRECT_LIST = "redirect:/manufacturers";

    private final ManufacturerService service;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("manufacturers", service.getAll());
        return LIST_VIEW;
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("manufacturer", new ManufacturerRequestDTO());
        return FORM_VIEW;
    }

    @PostMapping("/add-manufacturer")
    public String create(@Valid @ModelAttribute("manufacturer") ManufacturerRequestDTO dto,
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
        model.addAttribute("manufacturer", service.getForEdit(id));
        return FORM_VIEW;
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("manufacturer") ManufacturerRequestDTO dto,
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
