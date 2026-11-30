package ma.enset.orders.customer_command;
import org.axonframework.spring.stereotype.Aggregate;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static ma.enset.orders.common.Model.*;
import static ma.enset.orders.common.Messages.*;
@Aggregate public class CustomerAggregate {
 @AggregateIdentifier private String id; private Customer state;
 protected CustomerAggregate() {}
 @CommandHandler public CustomerAggregate(CreateCustomer c){validate(c.data());apply(new CustomerSaved(c.data()));}
 @CommandHandler public void update(UpdateCustomer c){validate(c.data());apply(new CustomerSaved(c.data()));}

 @EventSourcingHandler public void on(CustomerSaved e){id=e.data().id();state=e.data();}
 private static void validate(Customer d){if(d.nom()==null||d.nom().isBlank()||d.email()==null||!d.email().contains("@")||d.adresse()==null||d.telephone()==null) throw new IllegalArgumentException("Client invalide");}
}