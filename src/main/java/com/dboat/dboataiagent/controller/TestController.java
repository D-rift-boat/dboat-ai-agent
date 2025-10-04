package com.dboat.dboataiagent.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
@Tag(name = "测试接口")
public class TestController {

	@PostMapping("/hi")
	@Operation(summary = "say hi")
	public String test() {
		return "hello world";
	}
}
