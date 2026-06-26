package com.cibertec.denticore.notificaciones.listeners;

import com.cibertec.denticore.config.RabbitMQConfig;
import com.cibertec.denticore.crm.dto.event.CitaCreadaEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NotificacionListener {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_CITAS_NOTIFICACIONES)
    public void consumirEventoCitaCreada(CitaCreadaEvent evento) {
        log.info("Simulando envío de push notification vía FCM al paciente [{}] para su cita el [{}]",
                evento.getIdPaciente(), evento.getFechaHora());
    }
}
