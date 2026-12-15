package ru.konfigurator.pc.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.service.OrderService;
import ru.konfigurator.pc.service.UserService;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public String orders(Authentication authentication, Model model) {
        AppUser user = userService.require(authentication.getName());
        model.addAttribute("orders", orderService.orders(user));
        return "orders";
    }
}
