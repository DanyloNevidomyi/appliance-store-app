package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.AddRowRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ClientResponseDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersResponseDTO;
import com.epam.rd.autocode.assessment.appliances.security.SecurityUtils;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrdersController {

    private static final String LIST_VIEW = "order/orders";
    private static final String NEW_VIEW = "order/newOrder";
    private static final String EDIT_VIEW = "order/editOrder";
    private static final String CHOICE_VIEW = "order/choiceAppliance";
    private static final String REDIRECT_LIST = "redirect:/orders";

    private final OrderService service;
    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final ApplianceService applianceService;

    @GetMapping
    public String list(Authentication authentication, Model model) {
        List<OrdersResponseDTO> orders = SecurityUtils.isStaff(authentication)
                ? service.getAll()
                : service.getByClientEmail(authentication.getName());
        model.addAttribute("orders", orders);
        return LIST_VIEW;
    }

    @GetMapping("/add")
    public String addForm(Authentication authentication, Model model) {
        OrdersRequestDTO order = new OrdersRequestDTO();
        populateNewOrderForm(authentication, order, model);
        model.addAttribute("order", order);
        return NEW_VIEW;
    }

    @PostMapping("/add-order")
    public String create(@Valid @ModelAttribute("order") OrdersRequestDTO dto, BindingResult result,
                         Authentication authentication, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            populateNewOrderForm(authentication, dto, model);
            return NEW_VIEW;
        }
        OrdersResponseDTO created = service.create(dto);
        redirect.addFlashAttribute("success", "message.order.created");
        return "redirect:/orders/" + created.getId() + "/edit";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        OrdersResponseDTO order = service.getById(id);
        model.addAttribute("order", order);
        model.addAttribute("rows", order.getRows());
        return EDIT_VIEW;
    }

    @GetMapping("/{id}/choice-appliance")
    public String choiceAppliance(@PathVariable Long id, Model model) {
        populateChoice(id, model);
        return CHOICE_VIEW;
    }

    @PostMapping("/{id}/add-into-order")
    public String addIntoOrder(@PathVariable Long id,
                               @Valid @ModelAttribute("row") AddRowRequestDTO row, BindingResult result,
                               Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            populateChoice(id, model);
            model.addAttribute("rowError", true);
            return CHOICE_VIEW;
        }
        service.addRow(id, row);
        redirect.addFlashAttribute("success", "message.order.rowAdded");
        return "redirect:/orders/" + id + "/edit";
    }

    @PostMapping("/{id}/rows/{rowId}/delete")
    public String removeRow(@PathVariable Long id, @PathVariable Long rowId, RedirectAttributes redirect) {
        service.removeRow(id, rowId);
        redirect.addFlashAttribute("success", "message.order.rowRemoved");
        return "redirect:/orders/" + id + "/edit";
    }

    @PostMapping("/{id}/approved")
    public String approve(@PathVariable Long id, RedirectAttributes redirect) {
        service.setApproved(id, true);
        redirect.addFlashAttribute("success", "message.order.approved");
        return REDIRECT_LIST;
    }

    @PostMapping("/{id}/unapproved")
    public String unapprove(@PathVariable Long id, RedirectAttributes redirect) {
        service.setApproved(id, false);
        redirect.addFlashAttribute("success", "message.order.unapproved");
        return REDIRECT_LIST;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        service.deleteById(id);
        redirect.addFlashAttribute("success", "message.deleted");
        return REDIRECT_LIST;
    }

    private void populateNewOrderForm(Authentication authentication, OrdersRequestDTO order, Model model) {
        if (SecurityUtils.isStaff(authentication)) {
            model.addAttribute("clients", clientService.getAll());
        } else {
            ClientResponseDTO me = clientService.findByEmail(authentication.getName())
                    .orElseThrow(() -> new AccessDeniedException("The current user is not a client"));
            order.setClientId(me.getId());
            model.addAttribute("clients", List.of(me));
        }
        model.addAttribute("employees", employeeService.getAll());
    }

    private void populateChoice(Long orderId, Model model) {
        OrdersResponseDTO order = service.getById(orderId);
        model.addAttribute("order", order);
        model.addAttribute("ordersId", orderId);
        model.addAttribute("appliances", applianceService.getAll());
    }
}
