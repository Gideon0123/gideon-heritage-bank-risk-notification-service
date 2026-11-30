package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheNames;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public RedisCacheConfiguration redisCacheConfiguration() {
        ObjectMapper redisObjectMapper = new ObjectMapper();
        redisObjectMapper.registerModule(new JavaTimeModule());
        redisObjectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        BasicPolymorphicTypeValidator validator =
                BasicPolymorphicTypeValidator.builder()
                        .allowIfSubType("com.gideonheritagebank.RISK_NOTIFICATION_SERVICE")
                        .allowIfSubType("java.util")
                        .allowIfSubType("java.time")
                        .build();

        redisObjectMapper.activateDefaultTyping(
                validator,
                ObjectMapper.DefaultTyping.EVERYTHING,
                JsonTypeInfo.As.PROPERTY
        );

        GenericJackson2JsonRedisSerializer valueSerializer =
                new GenericJackson2JsonRedisSerializer(redisObjectMapper);

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(2))
                .disableCachingNullValues()
                .computePrefixWith(name -> "ghb:cache:risk-notification:" + name + "::")
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new StringRedisSerializer()
                        )
                )
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(valueSerializer)
                );
    }

    @Bean(name = "cacheManager")
    public RedisCacheManager cacheManager(
            RedisConnectionFactory connectionFactory,
            RedisCacheConfiguration redisCacheConfiguration
    ) {
        Map<String, RedisCacheConfiguration> configurations = new HashMap<>();

        configurations.put(CacheNames.NOTIFICATION_INBOX,
                redisCacheConfiguration.entryTtl(Duration.ofMinutes(1)));
        configurations.put(CacheNames.NOTIFICATION_HISTORY,
                redisCacheConfiguration.entryTtl(Duration.ofMinutes(1)));
        configurations.put(CacheNames.NOTIFICATION_UNREAD_COUNT,
                redisCacheConfiguration.entryTtl(Duration.ofSeconds(30)));
        configurations.put(CacheNames.NOTIFICATION_DELIVERY_HISTORY,
                redisCacheConfiguration.entryTtl(Duration.ofSeconds(30)));
        configurations.put(CacheNames.NOTIFICATION_PREFERENCES,
                redisCacheConfiguration.entryTtl(Duration.ofMinutes(5)));
        configurations.put(CacheNames.NOTIFICATION_TEMPLATES,
                redisCacheConfiguration.entryTtl(Duration.ofMinutes(30)));
        configurations.put(CacheNames.RISK_RULES,
                redisCacheConfiguration.entryTtl(Duration.ofMinutes(5)));
        configurations.put(CacheNames.RISK_ASSESSMENTS,
                redisCacheConfiguration.entryTtl(Duration.ofMinutes(2)));
        configurations.put(CacheNames.RISK_CASES,
                redisCacheConfiguration.entryTtl(Duration.ofMinutes(1)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(redisCacheConfiguration)
                .withInitialCacheConfigurations(configurations)
                .transactionAware()
                .build();
    }
}
