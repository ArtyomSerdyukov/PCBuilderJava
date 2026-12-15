package ru.konfigurator.pc.web;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.domain.Build;
import ru.konfigurator.pc.domain.Order;
import ru.konfigurator.pc.service.BuildService;
import ru.konfigurator.pc.service.CartService;
import ru.konfigurator.pc.service.OrderService;
import ru.konfigurator.pc.service.UserService;
import ru.konfigurator.pc.web.dto.CheckoutForm;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CartService cartService;
    private final BuildService buildService;
    private final OrderService orderService;
    private final UserService userService;

    public CheckoutController(CartService cartService,
                              BuildService buildService,
                              OrderService orderService,
                              UserService userService) {
        this.cartService = cartService;
        this.buildService = buildService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public String checkout(@RequestParam(required = false) Long buildId,
                           Authentication authentication,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        AppUser user = userService.require(authentication.getName());

        if (buildId == null && cartService.items(user).isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Корзина пуста: добавьте товар или выберите сборку");
            return "redirect:/cart";
        }

        populateSummary(user, buildId, model);

        if (!model.containsAttribute("form")) {
            CheckoutForm form = new CheckoutForm();
            form.setBuildId(buildId);
            model.addAttribute("form", form);
        }
        return "checkout";
    }

    @PostMapping
    public String submit(@ModelAttribute("form") @Valid CheckoutForm form,
                         BindingResult bindingResult,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        AppUser user = userService.require(authentication.getName());

        if (bindingResult.hasErrors()) {
            populateSummary(user, form.getBuildId(), model);
            return "checkout";
        }

        try {
            Order order = orderService.checkout(user, form);
            redirectAttributes.addFlashAttribute("message", "Заказ №" + order.getId() + " оформлен");
            return "redirect:/orders";
        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            return "redirect:/cart";
        }
    }

    private void populateSummary(AppUser user, Long buildId, Model model) {
        if (buildId != null) {
            Build build = buildService.get(user, buildId);
            model.addAttribute("build", build);
            model.addAttribute("total", build.getTotal());
        } else {
            model.addAttribute("items", cartService.items(user));
            model.addAttribute("total", cartService.total(user));
        }
    }
}
