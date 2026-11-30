package ma.enset.orders.inventory_query;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
@RestController @RequestMapping("/api") public class QueryController {
 private final Projection projection;public QueryController(Projection projection){this.projection=projection;}
@GetMapping("/categories") public List<JsonNode> allCategory(){return projection.all("categories");}
@GetMapping("/categories/{id}") public JsonNode oneCategory(@PathVariable String id){return projection.one("categories",id);}
@GetMapping("/products") public List<JsonNode> allProduct(){return projection.all("products");}
@GetMapping("/products/{id}") public JsonNode oneProduct(@PathVariable String id){return projection.one("products",id);}
}