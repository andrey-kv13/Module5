package homework.module5.converter.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import homework.module5.converter.dto.ConversionRequestedEvent;
import homework.module5.converter.inbox.InboxMessage;
import homework.module5.converter.inbox.InboxMessageRepository;
import lombok.RequiredArgsConstructor;
import homework.module5.converter.service.ConversionService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaConsumer {
    private final ObjectMapper objectMapper;
    private final InboxMessageRepository inboxMessageRepository;
    private final ConversionService conversionService;

    @KafkaListener(topics = "conversion-request", groupId = "my_consumer")
    public void listen(String message) throws Exception {

        ConversionRequestedEvent event =
                objectMapper.readValue(message, ConversionRequestedEvent.class);
        if (inboxMessageRepository.existsByMessageId(event.messageId())) {
            return;
        }
        inboxMessageRepository.save(new InboxMessage(event.messageId()));

        conversionService.convert(event);
    }

}
