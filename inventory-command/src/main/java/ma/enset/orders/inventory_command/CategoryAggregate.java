package ma.enset.orders.inventory_command;
import org.axonframework.spring.stereotype.Aggregate;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static ma.enset.orders.common.Model.*;
import static ma.enset.orders.common.Messages.*;
@Aggregate public class CategoryAggregate {
 @AggregateIdentifier private String id; private Category state;
 protected CategoryAggregate() {}
 @CommandHandler public CategoryAggregate(CreateCategory c){validate(c.data());apply(new CategorySaved(c.data()));}
 @CommandHandler public void update(UpdateCategory c){validate(c.data());apply(new CategorySaved(c.data()));}

 @EventSourcingHandler public void on(CategorySaved e){id=e.data().id();state=e.data();}
 private static void validate(Category d){if(d.nom()==null||d.nom().isBlank()||d.description()==null) throw new IllegalArgumentException("Catégorie invalide");}
}