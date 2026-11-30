package ma.enset.orders.order_query;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
@RestController @RequestMapping("/api") public class QueryController {
 private final Projection projection;public QueryController(Projection projection){this.projection=projection;}
@GetMapping("/orders") public List<JsonNode> allOrder(){return projection.all("orders");}
@GetMapping("/orders/{id}") public JsonNode oneOrder(@PathVariable String id){return projection.one("orders",id);}
}