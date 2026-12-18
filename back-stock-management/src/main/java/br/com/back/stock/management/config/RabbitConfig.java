package br.com.back.stock.management.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Binding.DestinationType;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbitmq.client.AmqpConnectionFactory;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpAdmin;
import org.springframework.amqp.rabbitmq.client.config.RabbitAmqpListenerContainerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@EnableRabbit
public class RabbitConfig {
    static final String DEAD_LETTER_EXCHANGE = "stock.update.dlx";
    static final String DEAD_LETTER_ROUTING_KEY = "stock.update.dlq";

    @Bean(name = "rabbitListenerContainerFactory")
    RabbitAmqpListenerContainerFactory rabbitListenerContainerFactory(AmqpConnectionFactory connectionFactory) {
        return new RabbitAmqpListenerContainerFactory(connectionFactory);
    }

    @Bean
    RabbitAmqpAdmin rabbitAmqpAdmin(AmqpConnectionFactory connectionFactory) {
        return new RabbitAmqpAdmin(connectionFactory);
    }

    @Bean
    Queue stockUpdateQueue(@Value("${stock.update.queue}") String queueName) {
        return new Queue(queueName, true, false, false, Map.of(
                "x-dead-letter-exchange", DEAD_LETTER_EXCHANGE,
                "x-dead-letter-routing-key", DEAD_LETTER_ROUTING_KEY));
    }

    @Bean
    DirectExchange stockDeadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue stockDeadLetterQueue(@Value("${stock.update.queue}") String queueName) {
        return new Queue(queueName + ".dlq", true);
    }

    @Bean
    Binding stockDeadLetterBinding(
            @Qualifier("stockDeadLetterQueue") Queue stockDeadLetterQueue,
            DirectExchange stockDeadLetterExchange) {
        return new Binding(stockDeadLetterQueue.getName(), DestinationType.QUEUE,
                stockDeadLetterExchange.getName(), DEAD_LETTER_ROUTING_KEY, null);
    }
}
