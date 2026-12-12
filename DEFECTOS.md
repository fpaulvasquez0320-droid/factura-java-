# Reporte de Defectos - Factura 
 
- **Cantidad invalida en `agregar` (R1):** El metodo `agregar(codigo, cantidad)` acepta valores menores a 1 (como 0 o numeros negativos) en vez de lanzar `IllegalArgumentException`. 
- **Orden de descuento e IVA en `total` (R4 / R6):** El metodo `total()` calcula el impuesto antes de restar el descuento porcentual, alterando el valor final esperado.
