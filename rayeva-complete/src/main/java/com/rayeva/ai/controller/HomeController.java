package com.rayeva.ai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    /** Serves the main UI via Thymeleaf */
    @GetMapping("/")
    public String home() {
        return "index";   // resolves to templates/index.html
    }
}
