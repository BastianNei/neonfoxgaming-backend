package tienda.neonfoxgaming.dto;

import java.time.LocalDateTime;

public record ContactoDto(Long id, String nombre, String correo, String contenido, LocalDateTime fecha) { }
