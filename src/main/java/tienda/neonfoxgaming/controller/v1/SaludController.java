package tienda.neonfoxgaming.controller.v1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaludController {

    @GetMapping(value = "/api/health", produces = "application/json")
    public String health() {
        return "{\"estado\":\"ok\"}";
    }
}