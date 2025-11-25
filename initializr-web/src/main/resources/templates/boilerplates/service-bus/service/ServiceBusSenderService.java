package {{packageName}}.servicebus;

import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Plug-and-play service for sending messages to Azure Service Bus.
 * Supports both Queue & Topic.
 */
@Service
@RequiredArgsConstructor
public class ServiceBusSenderService {

    private final ServiceBusSenderClient queueSender;
    private final ServiceBusSenderClient topicSender;

    /**
     * Sends message to Queue
     */
    public void sendToQueue(String message) {
        queueSender.sendMessage(new ServiceBusMessage(message));
        System.out.println("Sent to Queue: " + message);
    }

    /**
     * Sends message to Topic
     */
    public void sendToTopic(String message) {
        topicSender.sendMessage(new ServiceBusMessage(message));
        System.out.println("Sent to Topic: " + message);
    }
}
