package ma.enset.orders.inventory_query;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.config.ProcessingGroup;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;
import com.fasterxml.jackson.databind.*;
import java.util.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import static ma.enset.orders.common.Messages.*;
@Component @ProcessingGroup("inventory-projection") public class Projection {
 private final JdbcTemplate db; private final ObjectMapper json;
 public Projection(JdbcTemplate db,ObjectMapper json){this.db=db;this.json=json;}
 private void save(String table,String id,Object data){try{db.update("INSERT INTO "+table+"(id,payload) VALUES (?,?) ON DUPLICATE KEY UPDATE payload=VALUES(payload)",id,json.writeValueAsString(data));}catch(com.fasterxml.jackson.core.JsonProcessingException e){throw new IllegalStateException(e);}}
 private JsonNode parse(String value){try{return json.readTree(value);}catch(Exception e){throw new IllegalStateException(e);}}
 public List<JsonNode> all(String table){return db.query("SELECT payload FROM "+table+" ORDER BY id",(r,n)->parse(r.getString(1)));}
 public JsonNode one(String table,String id){return db.query("SELECT payload FROM "+table+" WHERE id=?",(r,n)->parse(r.getString(1)),id).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 @EventHandler public void on(CategorySaved e){save("categories",e.data().id(),e.data());}
@EventHandler public void on(ProductSaved e){save("products",e.data().id(),e.data());}

}