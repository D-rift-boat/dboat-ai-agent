package com.dboat.dboataiagentmcpserver.tool;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ImageLocalToolTest {

	@Test
	void getLocalImage() {
		ImageLocalTool imageLocalTool =new ImageLocalTool();
		String image = imageLocalTool.getLocalImage("1.png");
		System.out.println(image);

	}
}