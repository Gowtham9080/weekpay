package com.weekpay.retail.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Hidden
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() { return "redirect:/index.html"; }

    @GetMapping("/shop")
    public String shop() { return "forward:/customer.html"; }
}