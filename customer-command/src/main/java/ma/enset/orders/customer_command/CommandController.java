package ma.enset.orders.customer_command;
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
@PostMapping("/customers") public ResponseEntity<Map<String,String>> createCustomer(@RequestBody Customer d,@RequestHeader("Authorization") String token){String id=d.id()==null||d.id().isBlank()?UUID.randomUUID().toString():d.id(); gateway.sendAndWait(new CreateCustomer(id,new Customer(id,d.nom(),d.adresse(),d.email(),d.telephone())));return ResponseEntity.accepted().body(Map.of("id",id));}
@PutMapping("/customers/{id}") public ResponseEntity<Void> updateCustomer(@PathVariable String id,@RequestBody Customer d,@RequestHeader("Authorization") String token){gateway.sendAndWait(new UpdateCustomer(id,new Customer(id,d.nom(),d.adresse(),d.email(),d.telephone())));return ResponseEntity.accepted().build();}
@ExceptionHandler({IllegalArgumentException.class,org.axonframework.commandhandling.CommandExecutionException.class}) public ResponseEntity<Map<String,String>> invalid(Exception e){return ResponseEntity.badRequest().body(Map.of("error",String.valueOf(e.getMessage())));}
}