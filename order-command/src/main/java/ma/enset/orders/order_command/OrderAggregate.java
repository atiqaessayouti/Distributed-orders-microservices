package ma.enset.orders.order_command;
import org.axonframework.spring.stereotype.Aggregate;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static ma.enset.orders.common.Model.*;
import static ma.enset.orders.common.Messages.*;
import java.util.*;
@Aggregate public class OrderAggregate {
 @AggregateIdentifier private String id; private Order state;
 protected OrderAggregate(){}
 @CommandHandler public OrderAggregate(CreateOrder c){Order d=c.data();
  if(d.customerId()==null||d.dateCommande()==null||d.adresseLivraison()==null||d.adresseLivraison().isBlank()||d.statut()!=StatutCommande.CREE||d.lignes()==null||d.lignes().isEmpty())throw new IllegalArgumentException("Commande invalide");
  if(d.dateLivraison()!=null&&d.dateLivraison().isBefore(d.dateCommande()))throw new IllegalArgumentException("Date livraison invalide");
  Set<String> ids=new HashSet<>(); for(OrderLine l:d.lignes()) if(l.id()==null||!ids.add(l.id())||l.productId()==null||l.quantite()<=0||l.prixUnitaire()==null||l.prixUnitaire().signum()<0||l.remise()==null||l.remise().signum()<0||l.remise().compareTo(java.math.BigDecimal.valueOf(100))>0)throw new IllegalArgumentException("Ligne invalide");
  apply(new OrderCreated(d));
 }
 @CommandHandler public void change(ChangeOrderStatus c){StatutCommande next=c.data().statut(); boolean ok=switch(state.statut()){
  case CREE -> next==StatutCommande.ACTIVEE||next==StatutCommande.ABANDONNEE;
  case ACTIVEE -> next==StatutCommande.EN_PREPARATION||next==StatutCommande.ABANDONNEE;
  case EN_PREPARATION -> next==StatutCommande.EXPEDIEE||next==StatutCommande.ABANDONNEE;
  case EXPEDIEE -> next==StatutCommande.LIVREE;
  default -> false;};
  if(!ok)throw new IllegalArgumentException("Transition interdite");
  var date=c.data().dateLivraison()==null?state.dateLivraison():c.data().dateLivraison(); if(date!=null&&date.isBefore(state.dateCommande()))throw new IllegalArgumentException("Date invalide"); if(next==StatutCommande.LIVREE&&date==null)throw new IllegalArgumentException("Date livraison obligatoire");
  apply(new OrderStatusChanged(new Order(id,state.customerId(),state.dateCommande(),date,state.adresseLivraison(),next,state.lignes())));
 }
 @EventSourcingHandler public void on(OrderCreated e){id=e.data().id();state=e.data();}
 @EventSourcingHandler public void on(OrderStatusChanged e){state=e.data();}
}