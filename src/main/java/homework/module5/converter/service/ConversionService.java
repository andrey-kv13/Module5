package homework.module5.converter.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import homework.module5.converter.conversion.ConverterResolver;
import homework.module5.converter.dto.ConversionCompletedEvent;
import homework.module5.converter.dto.ConversionRequestedEvent;
import homework.module5.converter.outbox.OutboxMessage;
import homework.module5.converter.outbox.OutboxMessageRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversionService {

    private final FileStorageService fileStorageService;
    private final ConverterResolver converterResolver;
    private final OutboxMessageRepository outboxMessageRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void convert(ConversionRequestedEvent event) throws Exception {
        byte[] input = fileStorageService.downloadFile(event.objectKey());
        byte[] pdf = converterResolver.convert(event.objectKey(), input);
        String objectKey = event.objectKey();
        String pdfKey = objectKey.substring(0, objectKey.lastIndexOf('.')) + ".pdf";
        fileStorageService.uploadFile(pdfKey, pdf, "application/pdf");

        String json = objectMapper.writeValueAsString(
                new ConversionCompletedEvent(event.messageId(), pdfKey));
        outboxMessageRepository.save(new OutboxMessage(json));
    }


}
