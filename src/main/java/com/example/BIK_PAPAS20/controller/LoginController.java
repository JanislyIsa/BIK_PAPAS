package com.example.BIK_PAPAS20.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/iniciarsesion")
    public String login() {
        return "iniciarsesion";
    }
}