package com.unrealpizza.migrainetrackerv3.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MigraineAmountController {

    @GetMapping("hello")
    public String getHello(@RequestParam(value = "myName", defaultValue = "World") String name) {

        return String.format("Hello %s!", name);
    }
}
