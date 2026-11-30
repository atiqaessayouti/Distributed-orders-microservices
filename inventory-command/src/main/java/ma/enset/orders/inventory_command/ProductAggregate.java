package ma.enset.orders.inventory_command;
import org.axonframework.spring.stereotype.Aggregate;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static ma.enset.orders.common.Model.*;
import static ma.enset.orders.common.Messages.*;
@Aggregate public class ProductAggregate {
 @AggregateIdentifier private String id; private Product state;
 protected ProductAggregate() {}
 @CommandHandler public ProductAggregate(CreateProduct c){validate(c.data());apply(new ProductSaved(c.data()));}
 @CommandHandler public void update(UpdateProduct c){validate(c.data());apply(new ProductSaved(c.data()));}
 @CommandHandler public void stock(ChangeStock c){ Product d=new Product(state.id(),state.nom(),state.prix(),c.data().quantiteStock(),c.data().etat(),state.categoryId()); validate(d);apply(new ProductSaved(d));}
 @EventSourcingHandler public void on(ProductSaved e){id=e.data().id();state=e.data();}
 private static void validate(Product d){if(d.nom()==null||d.nom().isBlank()||d.prix()==null||d.prix().signum()<0||d.quantiteStock()<0||d.etat()==null||d.categoryId()==null|| (d.etat()==EtatProduit.DISPONIBLE && d.quantiteStock()==0) || (d.etat()==EtatProduit.RUPTURE && d.quantiteStock()!=0)) throw new IllegalArgumentException("Produit invalide");}
}