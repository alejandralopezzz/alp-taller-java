package mx.taller.cuentas_api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SucursalRequestDto {

    private String clave;
    private String nombre;
    private String ciudad;
}