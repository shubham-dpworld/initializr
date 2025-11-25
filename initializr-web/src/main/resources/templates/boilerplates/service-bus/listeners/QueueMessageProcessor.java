package {{packageName}}.servicebus;

import com.azure.messaging.servicebus.ServiceBusReceivedMessageContext;
import com.azure.messaging.servicebus.ServiceBusErrorContext;
import com.azure.messaging.servicebus.ServiceBusErrorSource;
import com.azure.messaging.servicebus.ServiceBusProcessorClient;

public class QueueMessageProcessor implements java.util.function.Consumer<ServiceBusReceivedMessageContext> {

    @Override
    public void accept(ServiceBusReceivedMessageContext context) {
        String body = context.getMessage().getBody().toString();

        // TODO: Add business logic here
        System.out.println("Received message from Queue: " + body);

        // Biz logic → DB insert → API call → Processing etc.
    }
}
