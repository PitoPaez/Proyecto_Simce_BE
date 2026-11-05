package OH.simce.proyecto.DTO;

import lombok.Data;

@Data
public class OpcionDTO {

    private String texto;

    private Boolean correcta = false; //Solo sera correcta cuando se indique lo contrario al crear la opcion

    private String feedback;

}
