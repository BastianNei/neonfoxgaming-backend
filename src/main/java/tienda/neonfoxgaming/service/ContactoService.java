package tienda.neonfoxgaming.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tienda.neonfoxgaming.dto.ContactoDto;
import tienda.neonfoxgaming.dto.ContactoRequest;
import tienda.neonfoxgaming.model.Contacto;
import tienda.neonfoxgaming.repository.ContactoRepository;

@Service
@Transactional(readOnly = true)
public class ContactoService {
    private final ContactoRepository contactos;

    public ContactoService(ContactoRepository contactos) {
        this.contactos = contactos;
    }

    public List<ContactoDto> todos() {
        return contactos.findAll(Sort.by(Sort.Direction.DESC, "fecha")).stream().map(this::aDto).toList();
    }

    public ContactoDto porId(Long id) {
        return aDto(contactos.findById(id).orElseThrow(() -> noExiste(id)));
    }

    @Transactional
    public ContactoDto crear(ContactoRequest request) {
        Contacto contacto = new Contacto(
                request.nombre().trim(),
                request.correo().trim(),
                request.contenido().trim());
        return aDto(contactos.save(contacto));
    }

    @Transactional
    public void eliminar(Long id) {
        Contacto contacto = contactos.findById(id).orElseThrow(() -> noExiste(id));
        contactos.delete(contacto);
    }

    private ContactoDto aDto(Contacto c) {
        return new ContactoDto(c.getId(), c.getNombre(), c.getCorreo(), c.getContenido(), c.getFecha());
    }

    private ResponseStatusException noExiste(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el mensaje de contacto " + id + ".");
    }
}
