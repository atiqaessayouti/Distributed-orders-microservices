package ma.enset.orders.order_command;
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
@PostMapping("/orders") public ResponseEntity<Map<String,String>> createOrder(@RequestBody Order d,@RequestHeader("Authorization") String token){require("http://customer-query:8080/api/customers/"+d.customerId(),token); if(d.lignes()!=null) for(var l:d.lignes()) require("http://inventory-query:8080/api/products/"+l.productId(),token);String id=d.id()==null||d.id().isBlank()?UUID.randomUUID().toString():d.id(); gateway.sendAndWait(new CreateOrder(id,new Order(id,d.customerId(),d.dateCommande()==null?java.time.LocalDate.now():d.dateCommande(),d.dateLivraison(),d.adresseLivraison(),StatutCommande.CREE,d.lignes())));return ResponseEntity.accepted().body(Map.of("id",id));}
@PatchMapping("/orders/{id}/status") public ResponseEntity<Void> status(@PathVariable String id,@RequestBody StatusRequest d){gateway.sendAndWait(new ChangeOrderStatus(id,d));return ResponseEntity.accepted().build();}
@ExceptionHandler({IllegalArgumentException.class,org.axonframework.commandhandling.CommandExecutionException.class}) public ResponseEntity<Map<String,String>> invalid(Exception e){return ResponseEntity.badRequest().body(Map.of("error",String.valueOf(e.getMessage())));}
}