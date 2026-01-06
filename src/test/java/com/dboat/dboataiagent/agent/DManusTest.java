package com.dboat.dboataiagent.agent;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DManusTest {

	@Resource
	private DManus dManus;

	@Test
	public void testRun(){
		String userPrompt = "今天是2026.01.06，明天我要在浙江千岛湖 给我推荐1个钓鱼地点(只需要随意查到一个地点 不要查很多信息)，并画图标注(没有画图工具就用字符变相画出肉眼可识别的图案)，输出成pdf,文件目录你随意 放在项目根目录就行";
		String res = dManus.run(userPrompt);
		System.out.println(res);
	}

}