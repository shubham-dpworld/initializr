package {{packageName}}.servicebus;

import com.azure.messaging.servicebus.*;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Creates reusable Sender & Receiver clients for Azure Service Bus.
 * Plug & play configuration – just inject in any service class.
 */
@Configuration
@Getter
public class ServiceBusConfig {

    @Value("${azure.servicebus.connection-string}")
    private String connectionString;

    @Value("${azure.servicebus.queue-name}")
    private String queueName;

    @Value("${azure.servicebus.topic-name}")
    private String topicName;

    @Value("${azure.servicebus.subscription-name}")
    private String subscriptionName;

    /**
     * Queue Sender – used when you want to send messages to a queue.
     */
    @Bean
    public ServiceBusSenderClient queueSender() {
        return new ServiceBusClientBuilder()
                .connectionString(connectionString)
                .sender()
                .queueName(queueName)
                .buildClient();
    }

    /**
     * Topic Sender – used to publish messages to topics.
     */
    @Bean
    public ServiceBusSenderClient topicSender() {
        return new ServiceBusClientBuilder()
                .connectionString(connectionString)
                .sender()
                .topicName(topicName)
                .buildClient();
    }

    /**
     * Queue Processor – async receiver for queues.
     */
    @Bean
    public ServiceBusProcessorClient queueProcessor() {
        return new ServiceBusClientBuilder()
                .connectionString(connectionString)
                .processor()
                .queueName(queueName)
                .processMessage(new QueueMessageProcessor())
                .processError(errorContext -> {
                    System.err.println("Error in queue processor: " + errorContext.getException());
                })
                .buildProcessorClient();
    }

    /**
     * Topic/Subscription Processor – async listener.
     */
    @Bean
    public ServiceBusProcessorClient topicProcessor() {
        return new ServiceBusClientBuilder()
                .connectionString(connectionString)
                .processor()
                .topicName(topicName)
                .subscriptionName(subscriptionName)
                .processMessage(new TopicMessageProcessor())
                .processError(errorContext -> {
                    System.err.println("Error in topic processor: " + errorContext.getException());
                })
                .buildProcessorClient();
    }
}
