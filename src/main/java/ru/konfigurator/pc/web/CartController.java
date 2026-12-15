package ru.konfigurator.pc.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.service.CartService;
import ru.konfigurator.pc.service.UserService;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    @GetMapping
    public String cart(Authentication authentication, Model model) {
        AppUser user = userService.require(authentication.getName());
        model.addAttribute("items", cartService.items(user));
        model.addAttribute("total", cartService.total(user));
        return "cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam Long productId,
                      @RequestParam(defaultValue = "1") int quantity,
                      Authentication authentication,
                      RedirectAttributes redirectAttributes) {
        AppUser user = userService.require(authentication.getName());
        try {
            cartService.add(user, productId, quantity);
            redirectAttributes.addFlashAttribute("message", "Товар добавлен в корзину");
        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/items/{id}/quantity")
    public String updateQuantity(@PathVariable Long id,
                                 @RequestParam int quantity,
                                 Authentication authentication) {
        AppUser user = userService.require(authentication.getName());
        cartService.update(user, id, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/items/{id}/delete")
    public String delete(@PathVariable Long id, Authentication authentication) {
        AppUser user = userService.require(authentication.getName());
        cartService.remove(user, id);
        return "redirect:/cart";
    }
}
