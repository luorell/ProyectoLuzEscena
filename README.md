# LuzEscena

Aplicación de escritorio para administrar solicitudes de iluminación escénica, sus equipos y las organizaciones que las solicitan. Está construida con Java 21, JavaFX y MySQL.

## Requisitos

- JDK 21 o superior.
- MySQL 8.0.16 o superior. El esquema usa restricciones `CHECK` que MySQL aplica desde la versión 8.0.16.
- Windows: se puede usar el wrapper Maven incluido (`mvnw.cmd`). En otros sistemas, usar `./mvnw`.

## Preparar la base de datos

1. Inicia el servicio MySQL.
2. Ejecuta `sql/luzescena.sql` con un usuario que pueda crear bases de datos, tablas y triggers. En PowerShell con el cliente MySQL instalado:

   ```powershell
   Get-Content .\sql\luzescena.sql | mysql -u root -p
   ```

   El script crea la base `luzescena`, sus tablas y triggers. No elimina tablas ni registros existentes. Los dos organizadores y las dos solicitudes de ejemplo se agregan solo cuando sus códigos aún no existen.

3. Configura las variables de conexión antes de iniciar la aplicación:

   ```powershell
   $env:LUZ_DB_URL = 'jdbc:mysql://localhost:3306/luzescena?serverTimezone=America/Santiago&useSSL=false&allowPublicKeyRetrieval=true'
   $env:LUZ_DB_USER = 'root'
   $env:LUZ_DB_PASS = 'tu_clave_local'
   ```

   `LUZ_DB_URL` es opcional si se usa la URL local predeterminada. Si no configuras credenciales, el desarrollo local usa `root` / `cambiar_clave`; configura tus propias variables para tu instalación.

   En IntelliJ IDEA, las variables pueden definirse en **Run > Edit Configurations > Environment variables**. No guardes contraseñas reales en el repositorio.

## Ejecutar

En PowerShell:

```powershell
.\mvnw.cmd javafx:run
```

En Linux o macOS:

```bash
./mvnw javafx:run
```

También se puede abrir el proyecto en IntelliJ IDEA seleccionando la carpeta que contiene `pom.xml` y ejecutando `cl.luzescena.app.Launcher`.

## Funciones

- Registrar, buscar, actualizar y eliminar solicitudes de focos LED y proyectores.
- Cotizar automáticamente según jornadas y características del equipo.
- Avanzar las solicitudes por los estados Pendiente, En proceso y Finalizada.
- Administrar organizadores y buscar solicitudes por código, descripción, organizador, estado o equipo.
- Proteger la persistencia con validaciones, claves foráneas, triggers y transacciones para la solicitud y su subtipo.

## Estructura

- `app`: inicio JavaFX y controlador de la interfaz.
- `modelo`: organizadores, solicitudes, equipos, estados y validaciones de negocio.
- `dao`: conexión JDBC, contratos e implementaciones MySQL.
- `repositorio`: fachada que coordina los DAO.
- `excepciones`: errores de validación, estado y persistencia.
- `src/main/resources/cl/luzescena/app`: vista FXML y estilos CSS.
- `sql/luzescena.sql`: esquema, restricciones, triggers y datos de ejemplo.
- `docs/MER.md`: modelo entidad-relación.
- `docs/GUIA_GIT.md`: sugerencias para organizar el trabajo y los commits.
