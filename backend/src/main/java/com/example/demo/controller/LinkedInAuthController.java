package com.example.demo.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.Map;

@Controller
@RequestMapping("/auth/linkedin")
public class LinkedInAuthController {

    @Value("${linkedin.client.id}")
    private String clientId;

    @Value("${linkedin.client.secret}")
    private String clientSecret;

    @Value("${linkedin.redirect.uri}")
    private String redirectUri;

    private final WebClient webClient = WebClient.create();

    @GetMapping("/login")
    public void redirectToLinkedIn(HttpServletResponse response) throws IOException {

       String url = "https://www.linkedin.com/oauth/v2/authorization" +
        "?response_type=code" +
        "&client_id=" + clientId +
        "&redirect_uri=" + redirectUri +
        "&scope=openid%20profile%20email";

        response.sendRedirect(url);
    }

    @GetMapping("/callback")
    public void handleCallback(@RequestParam String code, HttpServletResponse response) throws IOException {

        Map tokenResponse = webClient.post()
                .uri("https://www.linkedin.com/oauth/v2/accessToken")
                .bodyValue(Map.of(
                        "grant_type", "authorization_code",
                        "code", code,
                        "client_id", clientId,
                        "client_secret", clientSecret,
                        "redirect_uri", redirectUri
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        String accessToken = (String) tokenResponse.get("access_token");

        Map userInfo = webClient.get()
                .uri("https://api.linkedin.com/v2/userinfo")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        String name = userInfo.get("name").toString();
        String email = userInfo.get("email").toString();

        String jwt = "jwt-token-for-" + email;

        response.sendRedirect("http://localhost:5173/home?token=" + jwt);
    }
}