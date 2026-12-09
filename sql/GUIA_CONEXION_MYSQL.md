# Guía de conexión de LuzEscena con MySQL

Esta guía explica cómo preparar el esquema de la aplicación, crear y comprobar el usuario de conexión y configurar IntelliJ IDEA para ejecutar LuzEscena.

## 1. Preparar el esquema como administrador

En MySQL Workbench, conéctate con una cuenta que tenga permisos administrativos y ejecuta una vez el script [`luzescena.sql`](luzescena.sql).

El script crea el esquema `luzescena`, sus tablas, triggers y datos de ejemplo. Si ya lo ejecutaste correctamente, puedes saltarte este paso.

## 2. Crear el usuario de la aplicación

Con Workbench conectado como administrador, abre y ejecuta [`usuario.sql`](usuario.sql).

Antes de ejecutarlo, reemplaza `REEMPLAZA_POR_UNA_CLAVE_PROPIA` por la contraseña que usarás para la aplicación. El usuario recibe permisos de consulta y modificación sobre el esquema `luzescena`.

No guardes una contraseña personal en el repositorio. Si editas el script para ejecutarlo, restaura el marcador antes de crear un commit.

## 3. Comprobar el usuario

Crea una conexión nueva en MySQL Workbench para probar la cuenta:

- **Hostname:** `localhost`
- **Port:** `3306`
- **Username:** `luzescena_app`
- **Password:** la contraseña que definiste en `usuario.sql`

Pulsa **Test Connection**. Si la prueba es correcta, el usuario puede conectarse al servidor.

## 4. Configurar LuzEscena en IntelliJ IDEA

1. Abre **Run > Edit Configurations…**.
2. Pulsa **+** y selecciona **Application**.
3. Completa la configuración:
   - **Name:** `LuzEscena MySQL`
   - **Main class:** `cl.luzescena.app.Launcher`
   - **Use classpath of module:** selecciona el módulo de este proyecto.
4. Si no aparece **Environment variables**, pulsa **Modify options** y actívalo.
5. En **Environment variables**, abre el editor y agrega estas filas:

   | Nombre | Valor |
   | --- | --- |
   | `LUZ_DB_URL` | `jdbc:mysql://localhost:3306/luzescena?serverTimezone=America/Santiago&useSSL=false&allowPublicKeyRetrieval=true` |
   | `LUZ_DB_USER` | `luzescena_app` |
   | `LUZ_DB_PASS` | La contraseña que asignaste al usuario |

6. Pulsa **Apply** y **OK**, selecciona `LuzEscena MySQL` en el selector de configuraciones y pulsa **Run**.

## 5. Confirmar la persistencia

Al iniciar la aplicación, deberían aparecer las solicitudes de ejemplo. Para probar que la aplicación guarda en MySQL, registra una solicitud con un código nuevo, cierra la aplicación y vuelve a iniciarla. La solicitud debe seguir apareciendo en el listado.

Si MySQL Workbench conecta con el usuario, pero la aplicación no, comprueba que las variables de entorno coincidan con la conexión probada y que el URL use `localhost` y el esquema `luzescena`.
