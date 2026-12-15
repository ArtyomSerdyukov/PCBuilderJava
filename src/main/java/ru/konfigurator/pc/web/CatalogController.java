package ru.konfigurator.pc.web;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import ru.konfigurator.pc.domain.Product;
import ru.konfigurator.pc.service.CatalogService;

@Controller
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) Long categoryId,
                        @RequestParam(required = false) Long brandId,
                        @RequestParam(required = false) String q,
                        @RequestParam(required = false) Integer price,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        Page<Product> products = catalogService.findProducts(categoryId, brandId, q, price, page, 12);

        model.addAttribute("products", products);
        model.addAttribute("categories", catalogService.categories());
        model.addAttribute("brands", catalogService.brands());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("brandId", brandId);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("price", price);
        return "index";
    }

    @GetMapping("/products/{id}")
    public String product(@PathVariable Long id, Model model) {
        model.addAttribute("product", catalogService.product(id));
        return "product";
    }
}
