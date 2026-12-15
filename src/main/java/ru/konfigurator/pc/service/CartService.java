package ru.konfigurator.pc.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.domain.CartItem;
import ru.konfigurator.pc.domain.Product;
import ru.konfigurator.pc.repository.CartItemRepository;
import ru.konfigurator.pc.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    public void add(AppUser user, Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Товар не найден"));

        if (product.getQuantity() <= 0) {
            throw new IllegalStateException("Товара нет в наличии");
        }

        int qty = Math.max(quantity, 1);
        CartItem item = cartItemRepository.findByUserAndProduct(user, product)
                .orElseGet(() -> {
                    CartItem created = new CartItem();
                    created.setUser(user);
                    created.setProduct(product);
                    created.setQuantity(0);
                    return created;
                });

        item.setQuantity(Math.min(item.getQuantity() + qty, product.getQuantity()));
        cartItemRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<CartItem> items(AppUser user) {
        return cartItemRepository.findByUserWithProduct(user);
    }

    @Transactional(readOnly = true)
    public BigDecimal total(AppUser user) {
        return items(user).stream()
                .map(item -> item.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public int count(AppUser user) {
        return items(user).stream().mapToInt(CartItem::getQuantity).sum();
    }

    public void update(AppUser user, Long itemId, int quantity) {
        CartItem item = ownedItem(user, itemId);
        int available = Math.max(item.getProduct().getQuantity(), 1);
        item.setQuantity(Math.min(Math.max(quantity, 1), available));
    }

    public void remove(AppUser user, Long itemId) {
        CartItem item = ownedItem(user, itemId);
        cartItemRepository.delete(item);
    }

    public void clear(AppUser user) {
        cartItemRepository.deleteByUser(user);
    }

    private CartItem ownedItem(AppUser user, Long itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Позиция корзины не найдена"));
        if (!item.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к этой позиции");
        }
        return item;
    }
}
