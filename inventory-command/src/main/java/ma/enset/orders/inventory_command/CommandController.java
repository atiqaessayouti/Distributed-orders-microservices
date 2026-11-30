package ma.enset.orders.inventory_command;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import java.util.*;
import static ma.enset.orders.common.Model.*;
import static ma.enset.orders.common.Messages.*;
import org.springframework.web.client.RestClient;
@RestController @RequestMapping("/api") public class CommandController {
 private final CommandGateway gateway; public CommandController(CommandGateway gateway){this.gateway=gateway;}
 private void require(String url,String token){try{RestClient.create().get().uri(url).header("Authorization",token).retrieve().toBodilessEntity();}catch(org.springframework.web.client.RestClientException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Référence absente ou service Query indisponible",ex);}}
@PostMapping("/categories") public ResponseEntity<Map<String,String>> createCategory(@RequestBody Category d,@RequestHeader("Authorization") String token){String id=d.id()==null||d.id().isBlank()?UUID.randomUUID().toString():d.id(); gateway.sendAndWait(new CreateCategory(id,new Category(id,d.nom(),d.description())));return ResponseEntity.accepted().body(Map.of("id",id));}
@PutMapping("/categories/{id}") public ResponseEntity<Void> updateCategory(@PathVariable String id,@RequestBody Category d,@RequestHeader("Authorization") String token){gateway.sendAndWait(new UpdateCategory(id,new Category(id,d.nom(),d.description())));return ResponseEntity.accepted().build();}
@PostMapping("/products") public ResponseEntity<Map<String,String>> createProduct(@RequestBody Product d,@RequestHeader("Authorization") String token){require("http://inventory-query:8080/api/categories/"+d.categoryId(),token);String id=d.id()==null||d.id().isBlank()?UUID.randomUUID().toString():d.id(); gateway.sendAndWait(new CreateProduct(id,new Product(id,d.nom(),d.prix(),d.quantiteStock(),d.etat(),d.categoryId())));return ResponseEntity.accepted().body(Map.of("id",id));}
@PutMapping("/products/{id}") public ResponseEntity<Void> updateProduct(@PathVariable String id,@RequestBody Product d,@RequestHeader("Authorization") String token){require("http://inventory-query:8080/api/categories/"+d.categoryId(),token);gateway.sendAndWait(new UpdateProduct(id,new Product(id,d.nom(),d.prix(),d.quantiteStock(),d.etat(),d.categoryId())));return ResponseEntity.accepted().build();}
@PatchMapping("/products/{id}/stock") public ResponseEntity<Void> stock(@PathVariable String id,@RequestBody StockRequest d){gateway.sendAndWait(new ChangeStock(id,d));return ResponseEntity.accepted().build();}
@ExceptionHandler({IllegalArgumentException.class,org.axonframework.commandhandling.CommandExecutionException.class}) public ResponseEntity<Map<String,String>> invalid(Exception e){return ResponseEntity.badRequest().body(Map.of("error",String.valueOf(e.getMessage())));}
}