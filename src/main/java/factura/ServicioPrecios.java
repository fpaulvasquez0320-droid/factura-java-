package factura;

/** Consulta el precio unitario de un producto. En producción llama a una base de datos. */
public interface ServicioPrecios {
    double precioDe(String codigo);
}
