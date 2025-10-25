package com.dboat.dboataiagent.tool;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ResourceDownloadToolTest {

	@Test
	void downloadResource() {
		String url = "https://image.baidu.com/search/detail?adpicid=0&b_applid=11190589608038811570&bdtype=0&commodity=&copyright=&cs=295494945%2C140828864&di=7552572858984038401&fr=click-pic&fromurl=http%253A%252F%252Fweili.ooopic.com%252Fweili_37024998.html&gsm=1e&hd=&height=0&hot=&ic=&ie=utf-8&imgformat=&imgratio=&imgspn=0&is=0%2C0&isImgSet=&latest=&lid=&lm=&objurl=https%253A%252F%252Fbpic.wotucdn.com%252F%252F37%252F02%252F49%252F37024998-707cab467be85b0e95f64028613f55b6.jpg%2521%252Ffw%252F1024%252Fquality%252F80%252Funsharp%252Ftrue%252Fcompress%252Ftrue%252Fwatermark%252Furl%252FbG9nby53YXRlci52NS5wbmc%253D%252Frepeat%252Ftrue%252Falign%252Fcenter%252Fformat%252Fjpg&os=1454103746%2C3253245801&pd=image_content&pi=0&pn=6&rn=1&simid=3260775844%2C182275380&tn=baiduimagedetail&width=0&word=png&z=";
		String fileName = "logo.png";
		ResourceDownloadTool resourceDownloadTool = new ResourceDownloadTool();
		String res = resourceDownloadTool.downloadResource(url, fileName);
		System.out.println(res);
	}
}