package ma.enset.orders.analytics_service;
import org.springframework.web.bind.annotation.*;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.*;
import java.time.Instant;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/analytics") public class AnalyticsController {
 private final StreamsBuilderFactoryBean factory;public AnalyticsController(StreamsBuilderFactoryBean factory){this.factory=factory;}
 public record Window(Instant debut,Instant fin,long nombre,BigDecimal total){}
 @GetMapping("/windows") public List<Window> windows(){try{
 ReadOnlyWindowStore<String,String> store=factory.getKafkaStreams().store(StoreQueryParameters.fromNameAndType("order-windows",QueryableStoreTypes.windowStore()));
 List<Window> result=new ArrayList<>();try(var it=store.fetch("all",Instant.now().minusSeconds(86400),Instant.now())){while(it.hasNext()){var kv=it.next();var p=kv.value.split("\\|");result.add(new Window(Instant.ofEpochMilli(kv.key),Instant.ofEpochMilli(kv.key+5000),Long.parseLong(p[0]),new BigDecimal(p[1])));}}return result;
 }catch(org.apache.kafka.streams.errors.InvalidStateStoreException|NullPointerException e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Kafka Streams en démarrage");}}
}