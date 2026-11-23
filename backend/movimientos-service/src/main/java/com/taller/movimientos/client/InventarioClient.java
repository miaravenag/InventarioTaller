package com.taller.movimientos.client;

import com.taller.movimientos.dto.ProductoRemoto;
import com.taller.movimientos.exception.ConflictoException;
import com.taller.movimientos.exception.RecursoNoEncontradoException;
import com.taller.movimientos.exception.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Cliente HTTP hacia el microservicio de inventario (comunicación entre microservicios).
 */
@Component
public class InventarioClient {

    private final RestClient restClient;

    public InventarioClient(@Value("${inventario.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    /** Llama a PATCH /api/productos/codigo/{codigo}/stock?delta=N del inventario. */
    public ProductoRemoto ajustarStock(String codigo, int delta) {
        try {
            return restClient.patch()
                    .uri("/api/productos/codigo/{codigo}/stock?delta={delta}", codigo, delta)
                    .retrieve()
                    .body(ProductoRemoto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNoEncontradoException("No existe un producto con el código " + codigo);
        } catch (HttpClientErrorException.Conflict e) {
            throw new ConflictoException("Stock insuficiente para registrar el movimiento");
        } catch (ResourceAccessException e) {
            throw new ServicioNoDisponibleException("El servicio de inventario no está disponible");
        }
    }
}
