package ru.konfigurator.pc.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import ru.konfigurator.pc.service.CartService;
import ru.konfigurator.pc.service.UserService;

@ControllerAdvice
public class GlobalModelAttributes {

    private final CartService cartService;
    private final UserService userService;
    private final MoneyFormatter moneyFormatter;

    public GlobalModelAttributes(CartService cartService,
                                 UserService userService,
                                 MoneyFormatter moneyFormatter) {
        this.cartService = cartService;
        this.userService = userService;
        this.moneyFormatter = moneyFormatter;
    }

    @ModelAttribute("money")
    public MoneyFormatter money() {
        return moneyFormatter;
    }

    @ModelAttribute("cartCount")
    public int cartCount(Authentication authentication) {
        if (isAnonymous(authentication)) {
            return 0;
        }
        return cartService.count(userService.require(authentication.getName()));
    }

    @ModelAttribute("currentUser")
    public String currentUser(Authentication authentication) {
        if (isAnonymous(authentication)) {
            return null;
        }
        return userService.require(authentication.getName()).getDisplayName();
    }

    private boolean isAnonymous(Authentication authentication) {
        return authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken;
    }
}
