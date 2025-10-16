package com.dboat.dboataiagent.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/***
 * 本地资源加载器
 * 基于springAI 的 markdown文档解析器进行文档切割  切割成 List<Document>
 */
@Component
@Slf4j
public class AppDocumentLoader {

	private final ResourcePatternResolver resourcePatternResolver;

	//  从类路径资源加载
	AppDocumentLoader(ResourcePatternResolver resourcePatternResolver) {
		this.resourcePatternResolver = resourcePatternResolver;
	}


	public List<Document> loadMarkdown() {
		ArrayList<Document> list = new ArrayList<>();
		try {
			Resource[] resources = resourcePatternResolver.getResources("classpath:docs/*.md");
			for (Resource resource : resources) {
				String filename = resource.getFilename();
				MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
						.withHorizontalRuleCreateDocument(true)
						.withIncludeCodeBlock(false)
						.withIncludeBlockquote(false)
						.withAdditionalMetadata("filename", filename)
						.build();

				MarkdownDocumentReader reader = new MarkdownDocumentReader(resource, config);
				list.addAll(reader.get());
			}
		} catch (IOException e) {
			log.error("加载markdown文件失败"+e.getMessage(),e);
		}
		return list;
	}

}
