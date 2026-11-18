package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manufacturers")
public class ManufacturerController {

    private final ManufacturerService service;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("manufacturers", service.getAll());
        return "manufacture/manufacturers";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("manufacturer", new Manufacturer());
        return "manufacture/newManufacturer";
    }

    @PostMapping("/add-manufacturer")
    public String save(@Valid @ModelAttribute("manufacturer") Manufacturer manufacturer,
                       BindingResult result) {
        if (result.hasErrors()) {
            return "manufacture/newManufacturer";
        }
        service.save(manufacturer);
        return "redirect:/manufacturers";
    }
}
