-- Script de Base de Datos para Oracle 11g
-- Microservicio de Cuentas Bancarias

-- Eliminar tablas si existen (para reiniciar)
DROP TABLE MOVIMIENTOS CASCADE CONSTRAINTS;
DROP TABLE CUENTAS CASCADE CONSTRAINTS;
DROP TABLE CLIENTES CASCADE CONSTRAINTS;

-- Eliminar secuencias si existen
DROP SEQUENCE CLIENTE_SEQ;
DROP SEQUENCE CUENTA_SEQ;
DROP SEQUENCE MOVIMIENTO_SEQ;

-- Crear secuencias
CREATE SEQUENCE CLIENTE_SEQ START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE CUENTA_SEQ START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE MOVIMIENTO_SEQ START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- Tabla CLIENTES (hereda de Persona)
CREATE TABLE CLIENTES (
    cliente_id NUMBER(19) PRIMARY KEY,
    nombre VARCHAR2(100) NOT NULL,
    genero VARCHAR2(20) NOT NULL,
    edad NUMBER(10) NOT NULL,
    identificacion VARCHAR2(20) NOT NULL UNIQUE,
    direccion VARCHAR2(200) NOT NULL,
    telefono VARCHAR2(20) NOT NULL,
    contrasena VARCHAR2(100) NOT NULL,
    estado NUMBER(1) NOT NULL,
    CONSTRAINT chk_estado_cliente CHECK (estado IN (0, 1))
);

-- Tabla CUENTAS
CREATE TABLE CUENTAS (
    cuenta_id NUMBER(19) PRIMARY KEY,
    numero_cuenta VARCHAR2(20) NOT NULL UNIQUE,
    tipo_cuenta VARCHAR2(20) NOT NULL,
    saldo_inicial NUMBER(15,2) NOT NULL,
    estado NUMBER(1) NOT NULL,
    cliente_id NUMBER(19) NOT NULL,
    CONSTRAINT fk_cuenta_cliente FOREIGN KEY (cliente_id) REFERENCES CLIENTES(cliente_id),
    CONSTRAINT chk_estado_cuenta CHECK (estado IN (0, 1))
);

-- Tabla MOVIMIENTOS
CREATE TABLE MOVIMIENTOS (
    movimiento_id NUMBER(19) PRIMARY KEY,
    fecha TIMESTAMP NOT NULL,
    tipo_movimiento VARCHAR2(50) NOT NULL,
    valor NUMBER(15,2) NOT NULL,
    saldo NUMBER(15,2) NOT NULL,
    cuenta_id NUMBER(19) NOT NULL,
    CONSTRAINT fk_movimiento_cuenta FOREIGN KEY (cuenta_id) REFERENCES CUENTAS(cuenta_id)
);

-- Crear índices para mejorar el rendimiento
CREATE INDEX idx_cliente_identificacion ON CLIENTES(identificacion);
CREATE INDEX idx_cuenta_numero ON CUENTAS(numero_cuenta);
CREATE INDEX idx_cuenta_cliente ON CUENTAS(cliente_id);
CREATE INDEX idx_movimiento_cuenta ON MOVIMIENTOS(cuenta_id);
CREATE INDEX idx_movimiento_fecha ON MOVIMIENTOS(fecha);

-- Insertar datos de ejemplo (Casos de Uso)

-- 1. Creación de Clientes
INSERT INTO CLIENTES (cliente_id, nombre, genero, edad, identificacion, direccion, telefono, contrasena, estado)
VALUES (CLIENTE_SEQ.NEXTVAL, 'Jose Lema', 'Masculino', 35, '1234567890', 'Otavalo sn y principal', '098254785', '1234', 1);

INSERT INTO CLIENTES (cliente_id, nombre, genero, edad, identificacion, direccion, telefono, contrasena, estado)
VALUES (CLIENTE_SEQ.NEXTVAL, 'Marianela Montalvo', 'Femenino', 30, '0987654321', 'Amazonas y NNUU', '097548965', '5678', 1);

INSERT INTO CLIENTES (cliente_id, nombre, genero, edad, identificacion, direccion, telefono, contrasena, estado)
VALUES (CLIENTE_SEQ.NEXTVAL, 'Juan Osorio', 'Masculino', 28, '1122334455', '13 junio y Equinoccial', '098874587', '1245', 1);

-- 2. Creación de Cuentas
INSERT INTO CUENTAS (cuenta_id, numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id)
VALUES (CUENTA_SEQ.NEXTVAL, '478758', 'Ahorro', 2000, 1, 1);

INSERT INTO CUENTAS (cuenta_id, numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id)
VALUES (CUENTA_SEQ.NEXTVAL, '225487', 'Corriente', 100, 1, 2);

INSERT INTO CUENTAS (cuenta_id, numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id)
VALUES (CUENTA_SEQ.NEXTVAL, '495878', 'Ahorros', 0, 1, 3);

INSERT INTO CUENTAS (cuenta_id, numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id)
VALUES (CUENTA_SEQ.NEXTVAL, '496825', 'Ahorros', 540, 1, 2);

-- 3. Cuenta Corriente adicional para Jose Lema
INSERT INTO CUENTAS (cuenta_id, numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id)
VALUES (CUENTA_SEQ.NEXTVAL, '585545', 'Corriente', 1000, 1, 1);

-- 4. Crear movimientos de ejemplo
-- Retiro de 575 en cuenta 478758
INSERT INTO MOVIMIENTOS (movimiento_id, fecha, tipo_movimiento, valor, saldo, cuenta_id)
VALUES (MOVIMIENTO_SEQ.NEXTVAL, TO_TIMESTAMP('2022-02-08 10:30:00', 'YYYY-MM-DD HH24:MI:SS'), 'Retiro', -575, 1425, 1);

-- Deposito de 600 en cuenta 225487
INSERT INTO MOVIMIENTOS (movimiento_id, fecha, tipo_movimiento, valor, saldo, cuenta_id)
VALUES (MOVIMIENTO_SEQ.NEXTVAL, TO_TIMESTAMP('2022-02-10 14:15:00', 'YYYY-MM-DD HH24:MI:SS'), 'Deposito', 600, 700, 2);

-- Deposito de 150 en cuenta 495878
INSERT INTO MOVIMIENTOS (movimiento_id, fecha, tipo_movimiento, valor, saldo, cuenta_id)
VALUES (MOVIMIENTO_SEQ.NEXTVAL, TO_TIMESTAMP('2022-02-09 09:00:00', 'YYYY-MM-DD HH24:MI:SS'), 'Deposito', 150, 150, 3);

-- Retiro de 540 en cuenta 496825
INSERT INTO MOVIMIENTOS (movimiento_id, fecha, tipo_movimiento, valor, saldo, cuenta_id)
VALUES (MOVIMIENTO_SEQ.NEXTVAL, TO_TIMESTAMP('2022-02-08 16:45:00', 'YYYY-MM-DD HH24:MI:SS'), 'Retiro', -540, 0, 4);

-- Confirmar cambios
COMMIT;

-- Consultas de verificación
SELECT 'CLIENTES' AS TABLA, COUNT(*) AS TOTAL FROM CLIENTES
UNION ALL
SELECT 'CUENTAS', COUNT(*) FROM CUENTAS
UNION ALL
SELECT 'MOVIMIENTOS', COUNT(*) FROM MOVIMIENTOS;

-- Ver todos los datos
SELECT * FROM CLIENTES;
SELECT * FROM CUENTAS;
SELECT * FROM MOVIMIENTOS;