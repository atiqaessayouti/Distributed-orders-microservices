package ma.enset.orders.common;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import static ma.enset.orders.common.Model.*;
public final class Messages {
 public record CreateCustomer(@TargetAggregateIdentifier String id, Customer data) {}
 public record UpdateCustomer(@TargetAggregateIdentifier String id, Customer data) {}
 public record CustomerSaved(Customer data) {}
 public record CreateCategory(@TargetAggregateIdentifier String id, Category data) {}
 public record UpdateCategory(@TargetAggregateIdentifier String id, Category data) {}
 public record CategorySaved(Category data) {}
 public record CreateProduct(@TargetAggregateIdentifier String id, Product data) {}
 public record UpdateProduct(@TargetAggregateIdentifier String id, Product data) {}
 public record ChangeStock(@TargetAggregateIdentifier String id, StockRequest data) {}
 public record ProductSaved(Product data) {}
 public record CreateOrder(@TargetAggregateIdentifier String id, Order data) {}
 public record ChangeOrderStatus(@TargetAggregateIdentifier String id, StatusRequest data) {}
 public record OrderCreated(Order data) {}
 public record OrderStatusChanged(Order data) {}
}