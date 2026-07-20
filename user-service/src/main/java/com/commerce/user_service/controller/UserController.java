package com.commerce.user_service.controller;

import com.commerce.user_service.dto.CommonResponse;
import com.commerce.user_service.utils.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("users")
public class UserController {

    @GetMapping("/me")
    public ResponseEntity<CommonResponse> getCurrentUser(){
        return ResponseUtil.success("berhasil");
    }
}
