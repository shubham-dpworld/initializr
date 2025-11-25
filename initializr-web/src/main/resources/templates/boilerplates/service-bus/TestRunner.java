package {{packageName}}.servicebus;

import {{packageName}}.servicebus.ServiceBusSenderService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Auto-test the integration by sending a demo message on startup. you can remove this after testing
 */
@Component
@RequiredArgsConstructor
public class TestRunner implements CommandLineRunner {

    private final ServiceBusSenderService senderService;

    @Override
    public void run(String... args) {
        senderService.sendToQueue("Hello Queue!");
        senderService.sendToTopic("Hello Topic!");
    }
}
