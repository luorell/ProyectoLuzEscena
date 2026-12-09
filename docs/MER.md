# Modelo entidad-relación de LuzEscena

```mermaid
erDiagram
    ORGANIZADOR ||--o{ RESERVA : realiza
    RESERVA ||--o| FOCO_LED : "tiene tipo"
    RESERVA ||--o| PROYECTOR : "tiene tipo"

    ORGANIZADOR {
        varchar8 codigo PK "ENT-0001"
        varchar100 nombre "NOT NULL"
        varchar120 correo "NOT NULL"
    }
    RESERVA {
        varchar8 codigo PK "LUZ-0001"
        enum tipo "FOCOLED | PROYECTOR"
        varchar200 descripcion "NOT NULL"
        int cantidad_jornadas "1 a 100"
        enum estado "PENDIENTE | EN_PROCESO | FINALIZADA"
        varchar8 organizador_codigo FK
    }
    FOCO_LED {
        varchar8 reserva_codigo PK, FK
        int potencia_watts "1 a 500"
        enum montaje "BASICO | REFORZADO"
    }
    PROYECTOR {
        varchar8 reserva_codigo PK, FK
        enum resolucion "HD | FULL_HD"
        enum soporte "MESA | TRIPODE"
    }
```

## Decisiones de diseño

- `reserva` almacena los atributos comunes; `foco_led` y `proyector` guardan solo los datos propios de cada equipo. La clave del subtipo también referencia a `reserva`.
- Cada reserva pertenece a un organizador. El organizador puede tener ninguna o varias reservas.
- Los códigos identifican de forma única cada registro: `ENT-0000` para organizadores y `LUZ-0000` para reservas.
- Las jornadas admiten valores entre 1 y 100; la potencia de los focos, entre 1 y 500 watts.
- El valor cotizado se calcula desde el modelo y no se almacena en la base.
- Los triggers comprueban que el subtipo coincida con `reserva.tipo` y evitan guardar una reserva en ambas tablas de subtipo.
- Los DAO insertan la reserva y su subtipo en una única transacción. Como MySQL no ofrece claves foráneas diferibles, una escritura SQL directa aún puede dejar una reserva sin subtipo; los DAO y el mapeo de lectura detectan ese caso.

## Relaciones y borrado

- Organizador → reservas: `ON DELETE RESTRICT`, para impedir eliminar una entidad con solicitudes asociadas.
- Reserva → subtipo: `ON DELETE CASCADE`, para borrar el detalle al eliminar su solicitud.

El diagrama se puede visualizar con Mermaid en IntelliJ IDEA o en cualquier visor compatible.
