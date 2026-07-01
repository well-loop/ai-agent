package com.zsj.zsjaiagent.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("health")
public class Hello {
    @GetMapping
    public String demo(){
        return "ok";
    }
}
