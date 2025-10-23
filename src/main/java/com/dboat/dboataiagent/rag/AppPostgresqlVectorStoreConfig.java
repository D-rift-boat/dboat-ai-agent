package com.dboat.dboataiagent.rag;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgDistanceType.COSINE_DISTANCE;
import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgIndexType.HNSW;

@Configuration
@RequiredArgsConstructor
public class AppPostgresqlVectorStoreConfig {

	//private final EmbeddingModel dashScopeEmbeddingModel;
	//private final JdbcTemplate jdbcTemplate;

	//@Bean
	public VectorStore postgresqlVectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel dashScopeEmbeddingModel) {
		return PgVectorStore.builder(jdbcTemplate, dashScopeEmbeddingModel)
				.dimensions(1536)                    // Optional: defaults to model dimensions or 1536
				.distanceType(COSINE_DISTANCE)       // Optional: defaults to COSINE_DISTANCE  距离计算类型
				.indexType(HNSW)                     // Optional: defaults to HNSW
				.initializeSchema(true)              // Optional: defaults to false   初始化自动见表
				.schemaName("public")                // Optional: defaults to "public"	主题名称
				.vectorTableName("vector_store")     // Optional: defaults to "vector_store"	表名称
				.maxDocumentBatchSize(10000)         // Optional: defaults to 10000
				.build();
	}
}
