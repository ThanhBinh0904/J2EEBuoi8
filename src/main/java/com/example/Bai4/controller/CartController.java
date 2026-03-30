package com.example.Bai4.controller;

import com.example.Bai4.model.CartItem;
import com.example.Bai4.model.Order;
import com.example.Bai4.model.Product;
import com.example.Bai4.service.OrderService;
import com.example.Bai4.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class CartController {

    private final ProductService productService;
    private final OrderService orderService;

    public CartController(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    @GetMapping("/cart")
    public String showCart(Model model, HttpSession session) {
        List<CartItem> cart = getCart(session);
        long total = cart.stream().mapToLong(CartItem::getTotalPrice).sum();
        model.addAttribute("cartItems", cart);
        model.addAttribute("cartTotal", total);
        return "cart/list";
    }

    @GetMapping("/cart/add/{id}")
    public String addToCart(@PathVariable Integer id,
                            @RequestParam(defaultValue = "1") Integer quantity,
                            HttpSession session) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return "redirect:/products";
        }
        List<CartItem> cart = getCart(session);
        CartItem existing = cart.stream()
                .filter(item -> item.getProductId().equals(id))
                .findFirst()
                .orElse(null);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
        } else {
            CartItem cartItem = new CartItem(id, product.getName(), product.getImage(), product.getPrice(), quantity);
            cart.add(cartItem);
        }
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Map<String, String> params, HttpSession session) {
        List<CartItem> cart = getCart(session);
        cart.forEach(item -> {
            String key = "quantity_" + item.getProductId();
            if (params.containsKey(key)) {
                try {
                    int quantity = Integer.parseInt(params.get(key));
                    item.setQuantity(Math.max(quantity, 1));
                } catch (NumberFormatException ignored) {
                }
            }
        });
        cart.removeIf(item -> item.getQuantity() <= 0);
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    @GetMapping("/cart/remove/{id}")
    public String removeFromCart(@PathVariable Integer id, HttpSession session) {
        List<CartItem> cart = getCart(session);
        cart.removeIf(item -> item.getProductId().equals(id));
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    @PostMapping("/cart/checkout")
    public String checkout(HttpSession session, Model model) {
        List<CartItem> cart = getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }
        Order order = orderService.createOrder(cart);
        session.removeAttribute("cart");
        model.addAttribute("order", order);
        return "cart/checkout-success";
    }

    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        Object cart = session.getAttribute("cart");
        if (cart instanceof List) {
            return (List<CartItem>) cart;
        }
        List<CartItem> newCart = new ArrayList<>();
        session.setAttribute("cart", newCart);
        return newCart;
    }
}
