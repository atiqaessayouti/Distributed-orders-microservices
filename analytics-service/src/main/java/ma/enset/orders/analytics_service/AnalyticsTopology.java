package ma.enset.orders.analytics_service;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.*;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.*;
import org.apache.kafka.streams.processor.ProcessorContext;
import org.springframework.context.annotation.*;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.config.TopicBuilder;
import org.apache.kafka.clients.admin.NewTopic;
import java.time.Duration;
import java.math.BigDecimal;
import java.util.List;
@Configuration @EnableKafkaStreams public class AnalyticsTopology {
 @Bean NewTopic ordersTopic(){return TopicBuilder.name("orders-created").partitions(1).replicas(1).build();}
 @Bean NewTopic statsTopic(){return TopicBuilder.name("order-stats").partitions(1).replicas(1).build();}
 @Bean KStream<String,String> topology(StreamsBuilder builder){
  builder.addStateStore(Stores.keyValueStoreBuilder(Stores.persistentKeyValueStore("seen-orders"),Serdes.String(),Serdes.String()));
  KStream<String,String> stream=builder.stream("orders-created",Consumed.with(Serdes.String(),Serdes.String()));
  stream.flatTransform(()->new Transformer<String,String,Iterable<KeyValue<String,String>>>(){
   private KeyValueStore<String,String> seen;
   public void init(ProcessorContext c){seen=c.getStateStore("seen-orders");}
   public Iterable<KeyValue<String,String>> transform(String key,String value){if(key==null||value==null||seen.get(key)!=null)return List.of();seen.put(key,"1");return List.of(KeyValue.pair("all",value));}
   public void close(){}
  },"seen-orders").groupByKey(Grouped.with(Serdes.String(),Serdes.String()))
   .windowedBy(TimeWindows.ofSizeAndGrace(Duration.ofSeconds(5),Duration.ofSeconds(30)))
   .aggregate(()->"0|0",(k,v,a)->{String[] p=a.split("\\|");return (Long.parseLong(p[0])+1)+"|"+new BigDecimal(p[1]).add(new BigDecimal(v)).toPlainString();},Materialized.<String,String,WindowStore<org.apache.kafka.common.utils.Bytes,byte[]>>as("order-windows").withKeySerde(Serdes.String()).withValueSerde(Serdes.String()).withRetention(Duration.ofHours(24)))
   .toStream().map((k,v)->KeyValue.pair(Long.toString(k.window().start()),v)).to("order-stats",Produced.with(Serdes.String(),Serdes.String()));
  return stream;
 }
}