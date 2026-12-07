package tienda.neonfoxgaming.controller.v1;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tienda.neonfoxgaming.dto.ContactoDto;
import tienda.neonfoxgaming.dto.ContactoRequest;
import tienda.neonfoxgaming.service.ContactoService;

@RestController("contactoControllerV1")
@RequestMapping("/api/v1/contactos")
public class ContactoController {
    private final ContactoService service;
    public ContactoController(ContactoService service) { this.service = service; }

    // Público: lo usa el formulario de contacto de la tienda
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ContactoDto crear(@Valid @RequestBody ContactoRequest request) { return service.crear(request); }

    // Solo ADMIN (ver SecurityConfig)
    @GetMapping public List<ContactoDto> todos() { return service.todos(); }
    @GetMapping("/{id}") public ContactoDto porId(@PathVariable Long id) { return service.porId(id); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
