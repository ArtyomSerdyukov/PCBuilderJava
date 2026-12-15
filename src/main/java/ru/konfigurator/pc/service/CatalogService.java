package ru.konfigurator.pc.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.konfigurator.pc.domain.Brand;
import ru.konfigurator.pc.domain.Category;
import ru.konfigurator.pc.domain.Product;
import ru.konfigurator.pc.repository.BrandRepository;
import ru.konfigurator.pc.repository.CategoryRepository;
import ru.konfigurator.pc.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private static final BigDecimal BUDGET_LIMIT = new BigDecimal("30000");
    private static final BigDecimal MID_LIMIT = new BigDecimal("60000");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    public CatalogService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          BrandRepository brandRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
    }

    public List<Category> categories() {
        return categoryRepository.findAllByOrderByTitleAsc();
    }

    public List<Brand> brands() {
        return brandRepository.findAllByOrderByTitleAsc();
    }

    public Page<Product> findProducts(Long categoryId,
                                      Long brandId,
                                      String query,
                                      Integer priceSegment,
                                      int page,
                                      int size) {
        Specification<Product> spec = (root, q, cb) -> cb.conjunction();

        if (categoryId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        }
        if (brandId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("brand").get("id"), brandId));
        }
        if (query != null && !query.isBlank()) {
            String like = "%" + query.trim().toLowerCase() + "%";
            spec = spec.and((root, q, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), like),
                    cb.like(cb.lower(root.get("description")), like)
            ));
        }
        if (priceSegment != null) {
            switch (priceSegment) {
                case 1 -> spec = spec.and((root, q, cb) ->
                        cb.lessThanOrEqualTo(root.get("price"), BUDGET_LIMIT));
                case 2 -> spec = spec.and((root, q, cb) ->
                        cb.between(root.get("price"), BUDGET_LIMIT, MID_LIMIT));
                case 3 -> spec = spec.and((root, q, cb) ->
                        cb.greaterThanOrEqualTo(root.get("price"), MID_LIMIT));
                default -> {
                    // no filter
                }
            }
        }

        PageRequest pageRequest = PageRequest.of(
                Math.max(page, 0),
                Math.max(size, 1),
                Sort.by(Sort.Direction.ASC, "title")
        );
        return productRepository.findAll(spec, pageRequest);
    }

    public Product product(Long id) {
        return productRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Товар не найден"));
    }
}
