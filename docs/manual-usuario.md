# Manual de usuario

Sistema web de gestión y seguimiento de trabajos del taller mecánico. Este manual explica la instalación, el uso por perfil y la copia y restauración de la información.

## 1. Instalación

| Uso | Documento |
|---|---|
| Ejecutar en un computador para pruebas (sin Oracle) | `README.md`, sección "Ejecutar en modo desarrollo" |
| Conectar con Oracle Autonomous y verificar con Postman | `docs/oracle-autonomous.md` |
| Publicar en Azure | `docs/despliegue-azure.md` |

El sistema se usa desde el navegador (Chrome, Edge, Firefox o Safari actualizados), en computador o celular. No requiere instalar nada en los equipos del personal.

## 2. Ingreso y perfiles

Ingrese a la dirección del sistema con su usuario y contraseña. Si la cuenta está desactivada, el ingreso se rechaza. Para salir use **Cerrar sesión** en el menú.

| Perfil | Menú disponible |
|---|---|
| Administración | Órdenes, Clientes y vehículos, Servicios y tarifas, Inventario, Indicadores, Usuarios |
| Recepción | Órdenes, Clientes y vehículos, Servicios y tarifas, Inventario |
| Mecánico | Mis trabajos (solo las órdenes asignadas) |

En el celular, el menú se abre con el botón de la barra superior.

## 3. Recepción

### Registrar un cliente y su vehículo

1. **Clientes y vehículos > Nuevo cliente**. Elija persona o empresa, ingrese RUT, nombre y contacto, y presione **Guardar cliente**. Un RUT inválido o repetido se rechaza.
2. En la ficha del cliente, **Agregar vehículo**: patente, marca, modelo y año. La patente no puede estar registrada en otro vehículo.
3. Para buscar, escriba RUT, nombre o patente y presione **Buscar**. La ficha del vehículo muestra su historial de órdenes.

### Recibir un vehículo

1. En la ficha del vehículo, **Recibir vehículo**.
2. Registre motivo de ingreso, kilometraje, nivel de combustible y pertenencias, y presione **Registrar orden**.
3. En la orden, pestaña **Avances y fotos**, use **Subir foto** para dejar registro del estado de recepción (JPG o PNG, máximo 5 MB).
4. En la pestaña **Resumen**, elija el mecánico y presione **Asignar**.

### Preparar el presupuesto

1. En la orden, pestaña **Diagnóstico y presupuesto**, presione **Crear presupuesto** (o **Nueva versión** si ya existe uno).
2. Agregue servicios con **Agregar servicio** y repuestos con **Agregar repuesto**, según el diagnóstico del mecánico. **Quitar** elimina una línea del borrador.
3. Administración revisa el borrador y lo autoriza; solo entonces el cliente lo ve en su enlace.

### Repuestos y pagos

- Pestaña **Repuestos**: seleccione el repuesto y la cantidad, y presione **Agregar repuesto**. Si no hay stock suficiente, el consumo se rechaza.
- Pestaña **Pagos**: ingrese el monto en pesos, sin puntos ni decimales, el método y una referencia opcional, y presione **Registrar pago**. El monto no puede superar el saldo. Con **Ver PDF** se obtiene el comprobante interno, que no es una boleta ni factura.

### Publicar avances y compartir el enlace

- En **Avances y fotos**, cada nota o foto es interna hasta que se presiona **Publicar al cliente**. **Retirar del portal** la oculta de nuevo.
- En la pestaña **Cliente** aparece el enlace privado emitido por administración, con su fecha de vencimiento. Use **Enviar por WhatsApp** o **Enviar por correo**: se abre el mensaje con el enlace y usted decide si lo envía. El sistema no envía mensajes automáticos.

### Entregar el vehículo

Con la orden en **Lista para entrega** y el saldo en cero, en **Avanzar etapa** presione **Entregada**.

## 4. Mecánico

1. **Mis trabajos** muestra solo las órdenes asignadas, agrupadas por etapa.
2. En la orden, pestaña **Diagnóstico y presupuesto**, describa la falla y los repuestos necesarios y presione **Guardar diagnóstico**. Con ese diagnóstico, recepción prepara el presupuesto.
3. Cuando el cliente aprueba el presupuesto, avance la orden a **En reparación** desde **Avanzar etapa**. El sistema no lo permite sin presupuesto aprobado.
4. Registre el avance en **Avances y fotos** con **Guardar nota** o **Subir foto**.
5. Al terminar, con la orden aún en reparación, use **Registrar control** con el resultado. Si es satisfactorio, avance a **Lista para entrega**; si no, indique la observación y continúe la reparación.

## 5. Administración

Además de todo lo que hace recepción:

- **Presupuestos**: revise el borrador y presione **Autorizar y enviar al cliente**. Cada cambio posterior genera una nueva versión; la vigente es la última aprobada.
- **Enlace del cliente**: en la pestaña **Cliente**, **Emitir enlace privado**. Solo hay un enlace activo por orden; emitir uno nuevo invalida el anterior y **Revocar** lo desactiva de inmediato.
- **Anular un pago**: en **Pagos**, **Anular** e indique el motivo.
- **Inventario**: **Nuevo repuesto**, **Registrar entrada**, **Registrar ajuste** (con motivo) y **Revertir** un consumo. Los repuestos bajo el stock mínimo aparecen destacados.
- **Servicios y tarifas**: **Nuevo servicio** con precio fijo o por hora. Los presupuestos ya emitidos conservan el precio con que se cotizaron.
- **Indicadores**: elija el período y presione **Consultar** para ver cobros, saldos pendientes, servicios aprobados y tiempo promedio de recepción a entrega.
- **Usuarios**: **Nuevo usuario** con nombre, usuario, perfil y contraseña. Un usuario no se elimina: se desactiva.

## 6. Cliente (sin cuenta)

El cliente abre el enlace que recibe por WhatsApp o correo y ve el vehículo, la etapa del trabajo, el presupuesto, los avances publicados y los pagos. Si hay un presupuesto pendiente, puede **Aprobar presupuesto** o **Rechazar**; el sistema pide confirmar antes de registrar la decisión. El enlace deja de funcionar al vencer o al ser revocado.

## 7. Copia y restauración

El procedimiento completo, para la base Oracle y la carpeta de fotos, está en `docs/respaldo-restauracion.md`. Resumen:

1. Respaldar el esquema TALLER (en Oracle Autonomous, con un respaldo manual o un clon desde la consola) y la carpeta de fotos (`TALLER_ARCHIVOS`, o el recurso compartido `fotos` de Azure Files).
2. Para restaurar, detener la aplicación, importar el esquema, copiar las fotos y volver a iniciar.
3. Comprobar que las órdenes, pagos y fotos restaurados se ven en el sistema (caso de prueba CP29).

## 8. Mensajes frecuentes

| Mensaje | Qué hacer |
|---|---|
| "El monto supera el saldo pendiente" | Registrar un monto igual o menor al saldo mostrado |
| "La orden no tiene un presupuesto aprobado" | Esperar la aprobación del cliente antes de cobrar o reparar |
| "Stock insuficiente" | Registrar una entrada del repuesto o usar otro |
| "El archivo supera el tamaño máximo permitido" | Reducir la foto a menos de 5 MB |
| El cliente ve "No encontramos lo que busca" | El enlace venció o fue revocado: administración debe emitir uno nuevo |
