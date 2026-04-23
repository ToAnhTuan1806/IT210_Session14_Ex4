package com.example.ex4.controller;

import com.example.ex4.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CartController {

    @Autowired
    private CartService cartService;
    @GetMapping("/checkout")
    public String checkout() {
        cartService.checkout(1L, 1);
        return "result";
    }
}