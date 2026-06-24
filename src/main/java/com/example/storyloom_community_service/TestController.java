package com.example.storyloom_community_service;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/hello")
    public String test(@RequestHeader ( "X-Authenticated-User") String userName){
        return "hello"+userName;
    }
}
