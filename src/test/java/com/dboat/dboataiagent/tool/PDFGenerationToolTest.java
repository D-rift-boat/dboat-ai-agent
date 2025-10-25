package com.dboat.dboataiagent.tool;

import org.junit.jupiter.api.Test;

class PdfGenerationToolTest {

	@Test
	void generatePdf() {
		PdfGenerationTool pdfGenerationTool = new PdfGenerationTool();
		String res = pdfGenerationTool.generatePdf("垂钓手册", "钓鱼诚可贵，生命价更高");
		System.out.println(res);
	}
}