package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrdersController {

    private final OrderService service;
    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final ApplianceService applianceService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("orders", service.getAll());
        return "order/orders";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("order", new Orders());
        model.addAttribute("clients", clientService.getAll());
        model.addAttribute("employees", employeeService.getAll());
        return "order/newOrder";
    }

    @PostMapping("/add-order")
    public String save(@Valid @ModelAttribute("order") Orders order,
                       BindingResult result,
                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("clients", clientService.getAll());
            model.addAttribute("employees", employeeService.getAll());
            return "order/newOrder";
        }
        service.save(order);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Orders order = service.getById(id);
        model.addAttribute("order", order);
        List<?> rows = order.getOrderRowSet() == null
                ? new ArrayList<>()
                : new ArrayList<>(order.getOrderRowSet());
        model.addAttribute("rows", rows);
        return "order/editOrder";
    }

    @GetMapping("/{id}/choice-appliance")
    public String choiceAppliance(@PathVariable Long id, Model model) {
        model.addAttribute("appliances", applianceService.getAll());
        model.addAttribute("ordersId", id);
        return "order/choiceAppliance";
    }

    @PostMapping("/{id}/add-into-order")
    public String addIntoOrder(@PathVariable Long id,
                               @RequestParam Long applianceId,
                               @RequestParam Long numbers,
                               @RequestParam BigDecimal price) {
        service.addRow(id, applianceId, numbers, price);
        return "redirect:/orders/" + id + "/edit";
    }

    @GetMapping("/{id}/approved")
    public String approve(@PathVariable Long id) {
        service.setApproved(id, true);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/unapproved")
    public String unapprove(@PathVariable Long id) {
        service.setApproved(id, false);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.deleteById(id);
        return "redirect:/orders";
    }
}
