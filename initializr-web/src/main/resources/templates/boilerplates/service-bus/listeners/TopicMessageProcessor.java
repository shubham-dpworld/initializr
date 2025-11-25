package {{packageName}}.servicebus;

import com.azure.messaging.servicebus.ServiceBusReceivedMessageContext;

public class TopicMessageProcessor implements java.util.function.Consumer<ServiceBusReceivedMessageContext> {

    @Override
    public void accept(ServiceBusReceivedMessageContext context) {
        String body = context.getMessage().getBody().toString();

        // TODO: Add business logic here
        System.out.println("Received message from Topic: " + body);
    }
}
