CREATE USER 'luzescena_app'@'localhost'
IDENTIFIED BY 'REEMPLAZA_POR_UNA_CLAVE_PROPIA';

GRANT SELECT, INSERT, UPDATE, DELETE
      ON luzescena.*
          TO 'luzescena_app'@'localhost';

SHOW GRANTS FOR 'luzescena_app'@'localhost';