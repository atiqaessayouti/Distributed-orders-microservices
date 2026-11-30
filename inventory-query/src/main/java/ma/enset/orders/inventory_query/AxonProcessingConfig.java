package ma.enset.orders.inventory_query;
import org.axonframework.config.EventProcessingConfigurer;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
@Configuration public class AxonProcessingConfig {
 @Autowired public void configure(EventProcessingConfigurer config){config.registerDefaultListenerInvocationErrorHandler(c->PropagatingErrorHandler.instance());}
}