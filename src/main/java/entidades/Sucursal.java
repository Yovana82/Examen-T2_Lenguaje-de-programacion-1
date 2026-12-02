package entidades;

import java.time.LocalDate;

public record Sucursal(int id, String nombre, String region, String provincia,
        String distrito, String direccion, LocalDate fechaRegistro,
        String gerente, String dniGerente, boolean abierta) {
}
