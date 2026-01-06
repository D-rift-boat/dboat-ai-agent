package com.dboat.dboataiagent.tool;

import com.dboat.dboataiagent.constant.FileConstant;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class PdfGenerationTool {
	
	/**
	 * 生成PDF文件的工具方法
	 * @param fileName PDF文件名（无需后缀，方法内自动添加.pdf）
	 * @param content 要写入PDF的内容（支持换行符\n，会自动解析为PDF换行）
	 * @return 生成结果（成功返回文件路径，失败返回错误信息）
	 */
	@Tool(description = "Generate a PDF file from input content.")
	public String generatePdf(
			@ToolParam(description = "PDF fileName (do not include .pdf suffix, e.g. 'report2025')") String fileName,
			@ToolParam(description = "Text content to be written into PDF (support line breaks with \\n)") String content) {
		String fileDir = FileConstant.FILE_SAVE_DIR + "\\pdf";

		// 1. 校验入参
		if (fileName == null || fileName.trim().isEmpty()) {
			return "Error: PDF fileName cannot be empty";
		}
		if (content == null || content.trim().isEmpty()) {
			return "Error: PDF content cannot be empty";
		}

		// 2. 构建完整PDF文件路径（避免重复文件名，可追加时间戳，此处简化）
		String cleanFileName = fileName.trim().replaceAll("[\\\\/:*?\"<>|]", "_"); // 过滤非法文件名字符
		String pdfFullPath = fileDir + "/" + cleanFileName + ".pdf";

		// 3. 生成PDF核心逻辑
		try (
				// 初始化PDF写入器（自动关闭流）
				PdfWriter writer = new PdfWriter(pdfFullPath);
				// 初始化PDF文档
				PdfDocument pdfDoc = new PdfDocument(writer);
				// 初始化PDF内容容器（A4纸默认大小，边距20mm）
				Document document = new Document(pdfDoc)
		) {

			// 自定义字体（需要人工下载字体文件到特定目录）
//                String fontPath = Paths.get("src/main/resources/static/fonts/simsun.ttf")
//                        .toAbsolutePath().toString();
//                PdfFont font = PdfFontFactory.createFont(fontPath,
//                        PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);

			// 加载中文字体（iText默认不支持中文，需显式加载）
			// 此处使用iText自带的"STSong-Light"宋体（font-asian库提供）
			PdfFont chineseFont = PdfFontFactory.createFont("STSong-Light", "UniGB-UCS2-H");

			// 4. 配置PDF页面样式（字体、字号、对齐方式）
			Paragraph pdfParagraph = new Paragraph()
					.setFont(chineseFont)       // 中文支持字体
					.setFontSize(12)            // 字体大小
					.setTextAlignment(TextAlignment.LEFT) // 左对齐
					.setMarginBottom(8);        // 段落底部间距

			// 5. 解析内容中的换行符，逐行添加到PDF
			String[] contentLines = content.split("\n"); // 按\n分割换行
			for (String line : contentLines) {
				pdfParagraph.add(line);          // 添加一行内容
				pdfParagraph.add(new Paragraph());// 换行（相当于PDF中的回车）
			}

			// 6. 将内容写入PDF文档
			document.add(pdfParagraph);

			// 7. 生成成功：返回文件路径
			return "PDF generated successfully! File path: " + pdfFullPath;

		} catch (Exception e) {
			// 异常处理：返回具体错误信息
			return "Error generating PDF: " + e.getMessage() + " (File path: " + pdfFullPath + ")";
		}
	}

}
