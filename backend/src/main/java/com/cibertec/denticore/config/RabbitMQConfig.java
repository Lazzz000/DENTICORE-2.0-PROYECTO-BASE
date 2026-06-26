package com.cibertec.denticore.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_CITAS_NOTIFICACIONES = "q.citas.notificaciones";
    public static final String EXCHANGE_DENTICORE = "x.denticore";
    public static final String ROUTING_KEY_CITA_CREADA = "rk.cita.creada";

    @Bean
    public Queue citasNotificacionesQueue() {
        return new Queue(QUEUE_CITAS_NOTIFICACIONES, true);
    }

    @Bean
    public TopicExchange denticoreExchange() {
        return new TopicExchange(EXCHANGE_DENTICORE);
    }

    @Bean
    public Binding bindingCitaCreada(Queue citasNotificacionesQueue, TopicExchange denticoreExchange) {
        return BindingBuilder
                .bind(citasNotificacionesQueue)
                .to(denticoreExchange)
                .with(ROUTING_KEY_CITA_CREADA);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
