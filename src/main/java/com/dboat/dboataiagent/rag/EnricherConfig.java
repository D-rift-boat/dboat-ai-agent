package com.dboat.dboataiagent.rag;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.transformer.SummaryMetadataEnricher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
class EnricherConfig {

	@Bean
	public SummaryMetadataEnricher summaryMetadata(ChatModel dashScopeChatModel) {
		return new SummaryMetadataEnricher(dashScopeChatModel,
				List.of(SummaryMetadataEnricher.SummaryType.PREVIOUS, SummaryMetadataEnricher.SummaryType.CURRENT, SummaryMetadataEnricher.SummaryType.NEXT));
	}
}