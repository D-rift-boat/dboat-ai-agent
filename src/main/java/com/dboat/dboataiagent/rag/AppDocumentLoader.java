package com.dboat.dboataiagent.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.ai.model.transformer.SummaryMetadataEnricher;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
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

	private final ChatModel dashScopeChatModel;

	private final SummaryMetadataEnricher summaryMetadataEnricher;

	//  从类路径资源加载
	AppDocumentLoader(ResourcePatternResolver resourcePatternResolver,ChatModel dashScopeChatModel,SummaryMetadataEnricher summaryMetadataEnricher) {
		this.dashScopeChatModel = dashScopeChatModel;
		this.resourcePatternResolver = resourcePatternResolver;
		this.summaryMetadataEnricher = summaryMetadataEnricher;
	}

	/**
	 * 加载markdown文件  读取成 List<Document>
	 * @return
	 */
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
						.withAdditionalMetadata("filename", filename)    //将文件名作为 一个元信息
						.build();

				MarkdownDocumentReader reader = new MarkdownDocumentReader(resource, config);
				list.addAll(reader.get());
			}
		} catch (IOException e) {
			log.error("加载markdown文件失败"+e.getMessage(),e);
		}
		return list;
	}

	public List<Document> splitDocumentListByDefaultToken(List<Document> docList) {
		TokenTextSplitter splitter = new TokenTextSplitter();
		List<Document> documentList = splitter.apply(docList);
		return documentList;
	}

	public List<Document> splitDocumentListByMyToken(List<Document> docList) {
		TokenTextSplitter splitter = new TokenTextSplitter(1000, 400, 10, 5000, true);
		List<Document> documentList = splitter.apply(docList);
		return documentList;
	}

	public List<Document> getMetaInfoByKeyword(List<Document> docList) {
		// 创建一个关键词元信息添加器
		KeywordMetadataEnricher enricher = KeywordMetadataEnricher.builder(dashScopeChatModel)
				.keywordCount(5)
				.build();

		// Or use custom templates
		//KeywordMetadataEnricher enricher = KeywordMetadataEnricher.builder(chatModel)
		//		.keywordsTemplate(YOUR_CUSTOM_TEMPLATE)
		//		.build();
		return enricher.apply(docList);
	}

	public List<Document> getMetaInfoBySummaryMetadataEnricher(List<Document> docList) {
		// 创建一个摘要元信息添加器
		return summaryMetadataEnricher.apply(docList);
	}

}
