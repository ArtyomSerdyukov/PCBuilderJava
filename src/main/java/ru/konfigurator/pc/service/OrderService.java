package ru.konfigurator.pc.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.domain.Build;
import ru.konfigurator.pc.domain.CartItem;
import ru.konfigurator.pc.domain.Order;
import ru.konfigurator.pc.domain.OrderItem;
import ru.konfigurator.pc.domain.OrderStatus;
import ru.konfigurator.pc.repository.BuildRepository;
import ru.konfigurator.pc.repository.OrderRepository;
import ru.konfigurator.pc.web.dto.CheckoutForm;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final BuildRepository buildRepository;
    private final CartService cartService;

    public OrderService(OrderRepository orderRepository,
                        BuildRepository buildRepository,
                        CartService cartService) {
        this.orderRepository = orderRepository;
        this.buildRepository = buildRepository;
        this.cartService = cartService;
    }

    public Order checkout(AppUser user, CheckoutForm form) {
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.NEW);
        order.setFullName(form.getFullName());
        order.setPhone(form.getPhone());
        order.setAddress(form.getAddress());
        order.setComment(form.getComment());

        if (form.getBuildId() != null) {
            Build build = buildRepository.findByIdWithItems(form.getBuildId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Сборка не найдена"));
            if (!build.getUser().getId().equals(user.getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к этой сборке");
            }

            OrderItem item = new OrderItem();
            item.setBuild(build);
            item.setTitle(build.getTitle());
            item.setUnitPrice(build.getTotal());
            item.setQuantity(1);
            order.addItem(item);
            order.setTotal(build.getTotal());
        } else {
            List<CartItem> items = cartService.items(user);
            if (items.isEmpty()) {
                throw new IllegalStateException("Корзина пуста");
            }

            BigDecimal total = BigDecimal.ZERO;
            for (CartItem cartItem : items) {
                OrderItem item = new OrderItem();
                item.setProduct(cartItem.getProduct());
                item.setTitle(cartItem.getProduct().getTitle());
                item.setUnitPrice(cartItem.getProduct().getPrice());
                item.setQuantity(cartItem.getQuantity());
                order.addItem(item);

                total = total.add(cartItem.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            }
            order.setTotal(total);
        }

        Order saved = orderRepository.save(order);
        if (form.getBuildId() == null) {
            cartService.clear(user);
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Order> orders(AppUser user) {
        return orderRepository.findByUserWithItems(user);
    }
}
