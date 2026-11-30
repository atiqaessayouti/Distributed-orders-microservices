package ma.enset.orders.order_query;
import org.springframework.stereotype.Component;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.kafka.core.KafkaTemplate;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import static ma.enset.orders.common.Messages.*;
@Component @ProcessingGroup("order-kafka") public class OrderKafkaPublisher {
 private final KafkaTemplate<String,String> kafka; public OrderKafkaPublisher(KafkaTemplate<String,String> kafka){this.kafka=kafka;}
 @EventHandler public void on(OrderCreated e,@Timestamp Instant timestamp) throws Exception {kafka.send("orders-created",null,timestamp.toEpochMilli(),e.data().id(),e.data().total().toPlainString()).get(15,TimeUnit.SECONDS);}
}