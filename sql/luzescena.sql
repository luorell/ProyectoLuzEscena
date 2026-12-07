CREATE DATABASE IF NOT EXISTS luzescena
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE luzescena;

CREATE TABLE IF NOT EXISTS organizador (
    codigo VARCHAR(8) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT chk_organizador_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$')
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS reserva (
    codigo VARCHAR(8) NOT NULL,
    tipo ENUM('FOCOLED', 'PROYECTOR') NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    cantidad_jornadas INT NOT NULL,
    estado ENUM('PENDIENTE', 'EN_PROCESO', 'FINALIZADA') NOT NULL DEFAULT 'PENDIENTE',
    organizador_codigo VARCHAR(8) NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT chk_reserva_codigo CHECK (codigo REGEXP '^LUZ-[0-9]{4}$'),
    CONSTRAINT chk_reserva_jornadas CHECK (cantidad_jornadas BETWEEN 1 AND 100),
    CONSTRAINT fk_reserva_organizador FOREIGN KEY (organizador_codigo)
        REFERENCES organizador (codigo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS foco_led (
    reserva_codigo VARCHAR(8) NOT NULL,
    potencia_watts INT NOT NULL,
    montaje ENUM('BASICO', 'REFORZADO') NOT NULL,
    PRIMARY KEY (reserva_codigo),
    CONSTRAINT chk_foco_potencia CHECK (potencia_watts BETWEEN 1 AND 500),
    CONSTRAINT fk_foco_reserva FOREIGN KEY (reserva_codigo)
        REFERENCES reserva (codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS proyector (
    reserva_codigo VARCHAR(8) NOT NULL,
    resolucion ENUM('HD', 'FULL_HD') NOT NULL,
    soporte ENUM('MESA', 'TRIPODE') NOT NULL,
    PRIMARY KEY (reserva_codigo),
    CONSTRAINT fk_proyector_reserva FOREIGN KEY (reserva_codigo)
        REFERENCES reserva (codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE = InnoDB;

DROP TRIGGER IF EXISTS validar_foco_led_antes_insertar;
DROP TRIGGER IF EXISTS validar_proyector_antes_insertar;
DROP TRIGGER IF EXISTS validar_foco_led_antes_actualizar;
DROP TRIGGER IF EXISTS validar_proyector_antes_actualizar;

DELIMITER $$

CREATE TRIGGER validar_foco_led_antes_insertar
BEFORE INSERT ON foco_led
FOR EACH ROW
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM reserva
        WHERE codigo = NEW.reserva_codigo AND tipo = 'FOCOLED'
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La reserva debe existir y ser de tipo FOCOLED.';
    END IF;
    IF EXISTS (SELECT 1 FROM proyector WHERE reserva_codigo = NEW.reserva_codigo) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Una reserva no puede ser foco LED y proyector a la vez.';
    END IF;
END$$

CREATE TRIGGER validar_proyector_antes_insertar
BEFORE INSERT ON proyector
FOR EACH ROW
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM reserva
        WHERE codigo = NEW.reserva_codigo AND tipo = 'PROYECTOR'
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La reserva debe existir y ser de tipo PROYECTOR.';
    END IF;
    IF EXISTS (SELECT 1 FROM foco_led WHERE reserva_codigo = NEW.reserva_codigo) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Una reserva no puede ser proyector y foco LED a la vez.';
    END IF;
END$$

CREATE TRIGGER validar_foco_led_antes_actualizar
BEFORE UPDATE ON foco_led
FOR EACH ROW
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM reserva
        WHERE codigo = NEW.reserva_codigo AND tipo = 'FOCOLED'
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La reserva debe existir y ser de tipo FOCOLED.';
    END IF;
    IF EXISTS (SELECT 1 FROM proyector WHERE reserva_codigo = NEW.reserva_codigo) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Una reserva no puede ser foco LED y proyector a la vez.';
    END IF;
END$$

CREATE TRIGGER validar_proyector_antes_actualizar
BEFORE UPDATE ON proyector
FOR EACH ROW
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM reserva
        WHERE codigo = NEW.reserva_codigo AND tipo = 'PROYECTOR'
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La reserva debe existir y ser de tipo PROYECTOR.';
    END IF;
    IF EXISTS (SELECT 1 FROM foco_led WHERE reserva_codigo = NEW.reserva_codigo) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Una reserva no puede ser proyector y foco LED a la vez.';
    END IF;
END$$

DELIMITER ;
