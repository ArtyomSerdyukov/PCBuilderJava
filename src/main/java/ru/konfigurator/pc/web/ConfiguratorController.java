package ru.konfigurator.pc.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.domain.Build;
import ru.konfigurator.pc.service.BuildService;
import ru.konfigurator.pc.service.ConfiguratorService;
import ru.konfigurator.pc.service.UserService;
import ru.konfigurator.pc.web.dto.BuildRequest;
import ru.konfigurator.pc.web.dto.ConfiguratorView;

@Controller
@RequestMapping("/configurator")
public class ConfiguratorController {

    private final ConfiguratorService configuratorService;
    private final BuildService buildService;
    private final UserService userService;

    public ConfiguratorController(ConfiguratorService configuratorService,
                                  BuildService buildService,
                                  UserService userService) {
        this.configuratorService = configuratorService;
        this.buildService = buildService;
        this.userService = userService;
    }

    @GetMapping
    public String page(Model model) {
        model.addAttribute("view", configuratorService.render(new BuildRequest()));
        return "configurator";
    }

    @PostMapping("/render")
    public String render(@ModelAttribute BuildRequest request, Model model) {
        model.addAttribute("view", configuratorService.render(request));
        return "fragments/configurator :: configurator";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute BuildRequest request,
                       Authentication authentication,
                       RedirectAttributes redirectAttributes) {
        ConfiguratorView view = configuratorService.render(request);
        if (!view.complete()) {
            redirectAttributes.addFlashAttribute("error", "Сборка неполная: выберите все комплектующие");
            return "redirect:/configurator";
        }

        AppUser user = userService.require(authentication.getName());
        buildService.save(user, view);
        redirectAttributes.addFlashAttribute("message", "Сборка сохранена");
        return "redirect:/builds";
    }

    @PostMapping("/order")
    public String order(@ModelAttribute BuildRequest request,
                        Authentication authentication,
                        RedirectAttributes redirectAttributes) {
        ConfiguratorView view = configuratorService.render(request);
        if (!view.complete()) {
            redirectAttributes.addFlashAttribute("error", "Сборка неполная: выберите все комплектующие");
            return "redirect:/configurator";
        }

        AppUser user = userService.require(authentication.getName());
        Build build = buildService.save(user, view);
        return "redirect:/checkout?buildId=" + build.getId();
    }
}
