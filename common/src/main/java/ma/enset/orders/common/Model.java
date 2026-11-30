package ma.enset.orders.common;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public final class Model {
 public enum EtatProduit { DISPONIBLE, RUPTURE, PRODUCTION, ABANDON }
 public enum StatutCommande { CREE, ACTIVEE, ABANDONNEE, EN_PREPARATION, EXPEDIEE, LIVREE }
 public record Customer(String id,String nom,String adresse,String email,String telephone) {}
 public record Category(String id,String nom,String description) {}
 public record Product(String id,String nom,BigDecimal prix,int quantiteStock,EtatProduit etat,String categoryId) {}
 public record OrderLine(String id,String productId,int quantite,BigDecimal prixUnitaire,BigDecimal remise) {
  public BigDecimal total(){return prixUnitaire.multiply(BigDecimal.valueOf(quantite)).multiply(BigDecimal.ONE.subtract(remise.movePointLeft(2)));}
 }
 public record Order(String id,String customerId,LocalDate dateCommande,LocalDate dateLivraison,String adresseLivraison,StatutCommande statut,List<OrderLine> lignes) {
  public BigDecimal total(){return lignes.stream().map(OrderLine::total).reduce(BigDecimal.ZERO,BigDecimal::add);}
 }
 public record StatusRequest(StatutCommande statut,LocalDate dateLivraison) {}
 public record StockRequest(int quantiteStock,EtatProduit etat) {}
}