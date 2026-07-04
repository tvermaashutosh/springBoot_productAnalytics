package com.example.productAnalytics.controller;

import com.example.productAnalytics.service.HeartbeatService;
import com.example.productAnalytics.util.ApiResponseBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/private")
@RequiredArgsConstructor
public class HeartbeatController {
    private final HeartbeatService heartbeatService;

    @GetMapping("/heartbeat")
    public ResponseEntity<Map<String, Object>> heartbeat() {
        return ApiResponseBuilder.makeResponse(HttpStatus.OK, "Heartbeat acknowledged", heartbeatService.ping());
    }
}
