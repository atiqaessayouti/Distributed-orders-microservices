package ma.enset.orders.customer_query;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
@RestController @RequestMapping("/api") public class QueryController {
 private final Projection projection;public QueryController(Projection projection){this.projection=projection;}
@GetMapping("/customers") public List<JsonNode> allCustomer(){return projection.all("customers");}
@GetMapping("/customers/{id}") public JsonNode oneCustomer(@PathVariable String id){return projection.one("customers",id);}
}