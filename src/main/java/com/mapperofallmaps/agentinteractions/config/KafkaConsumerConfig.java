package com.mapperofallmaps.agentinteractions.config;

import com.mapperofallmaps.agentinteractions.messaging.AgentEventMessage;
import com.mapperofallmaps.agentinteractions.messaging.InteractionEventMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Two topics carry two different message shapes, so each gets its own
 * consumer factory with a JsonDeserializer pinned to the right target type
 * (type headers are ignored so this also works with non-Spring producers).
 */
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    private Map<String, Object> baseConsumerProps() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        return props;
    }

    @Bean
    public ConsumerFactory<String, AgentEventMessage> agentConsumerFactory() {
        JsonDeserializer<AgentEventMessage> deserializer = new JsonDeserializer<>(AgentEventMessage.class);
        deserializer.addTrustedPackages("com.mapperofallmaps.agentinteractions.messaging");
        deserializer.ignoreTypeHeaders();
        return new DefaultKafkaConsumerFactory<>(baseConsumerProps(), new StringDeserializer(), deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AgentEventMessage> agentKafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, AgentEventMessage> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(agentConsumerFactory());
        return factory;
    }

    @Bean
    public ConsumerFactory<String, InteractionEventMessage> interactionConsumerFactory() {
        JsonDeserializer<InteractionEventMessage> deserializer = new JsonDeserializer<>(InteractionEventMessage.class);
        deserializer.addTrustedPackages("com.mapperofallmaps.agentinteractions.messaging");
        deserializer.ignoreTypeHeaders();
        return new DefaultKafkaConsumerFactory<>(baseConsumerProps(), new StringDeserializer(), deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, InteractionEventMessage> interactionKafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, InteractionEventMessage> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(interactionConsumerFactory());
        return factory;
    }
}
