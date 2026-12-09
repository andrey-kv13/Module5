package homework.module5.converter.service;

import homework.module5.converter.kafka.KafkaProducer;
import homework.module5.converter.outbox.OutboxMessage;
import homework.module5.converter.outbox.OutboxMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxRelayService {
    private final OutboxMessageRepository outboxMessageRepository;
    private final KafkaProducer kafkaProducer;

    @Scheduled(fixedDelay = 5000)
    public void sendNewMessages() {
        List<OutboxMessage> messages = outboxMessageRepository.findByStatus("NEW");
        for (OutboxMessage message : messages) {
            kafkaProducer.sendMessage(message.getPayload());
            message.markSent();
            outboxMessageRepository.save(message);
        }


    }

}
