package ru.konfigurator.pc.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.service.BuildService;
import ru.konfigurator.pc.service.UserService;

@Controller
@RequestMapping("/builds")
public class BuildController {

    private final BuildService buildService;
    private final UserService userService;

    public BuildController(BuildService buildService, UserService userService) {
        this.buildService = buildService;
        this.userService = userService;
    }

    @GetMapping
    public String builds(Authentication authentication, Model model) {
        AppUser user = userService.require(authentication.getName());
        model.addAttribute("builds", buildService.findByUser(user));
        return "builds";
    }
}
