package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceResponseDTO;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

@Controller
@RequiredArgsConstructor
@RequestMapping("/appliances")
public class ApplianceController {

    private static final String LIST_VIEW = "appliance/appliances";
    private static final String FORM_VIEW = "appliance/newAppliance";
    private static final String REDIRECT_LIST = "redirect:/appliances";

    // only real columns, any other ?sort= value -> exception
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "name", "category", "model", "manufacturer.name", "powerType", "power", "price");
    private static final int MAX_PAGE_SIZE = 50;

    private final ApplianceService service;
    private final ManufacturerService manufacturerService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "5") int size,
                       @RequestParam(defaultValue = "name") String sort,
                       @RequestParam(defaultValue = "asc") String dir,
                       Model model) {
        String sortField = SORTABLE_FIELDS.contains(sort) ? sort : "name";
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        int pageSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(Math.max(page, 0), pageSize, Sort.by(direction, sortField));

        Page<ApplianceResponseDTO> result = service.search(keyword, pageable);

        model.addAttribute("appliances", result.getContent());
        model.addAttribute("page", result);
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", pageSize);
        model.addAttribute("sort", sortField);
        model.addAttribute("dir", direction == Sort.Direction.ASC ? "asc" : "desc");
        model.addAttribute("reverseDir", direction == Sort.Direction.ASC ? "desc" : "asc");
        return LIST_VIEW;
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("appliance", new ApplianceRequestDTO());
        populateDropdowns(model);
        return FORM_VIEW;
    }

    @PostMapping("/add-appliance")
    public String create(@Valid @ModelAttribute("appliance") ApplianceRequestDTO dto,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            populateDropdowns(model);
            return FORM_VIEW;
        }
        service.create(dto);
        redirect.addFlashAttribute("success", "message.saved");
        return REDIRECT_LIST;
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("appliance", service.getForEdit(id));
        populateDropdowns(model);
        return FORM_VIEW;
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("appliance") ApplianceRequestDTO dto,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            populateDropdowns(model);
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

    private void populateDropdowns(Model model) {
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("manufacturers", manufacturerService.getAll());
    }
}
