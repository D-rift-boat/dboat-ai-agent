package com.dboat.dboataiagent.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.resource.ResourceResolver;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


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
