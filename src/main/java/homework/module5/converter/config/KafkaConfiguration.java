package homework.module5.converter.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfiguration {

    @Bean
    public NewTopic conversionRequestTopic() {
        return new NewTopic("conversion-request", 1, (short) 1);
    }

    @Bean
    public NewTopic conversionResultTopic() {
        return new NewTopic("conversion-result", 1, (short) 1);
    }
}
