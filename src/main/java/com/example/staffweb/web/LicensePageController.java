package com.example.staffweb.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/license")
public class LicensePageController {

    @GetMapping("/")
    public String page() {
        return "license";
    }
}