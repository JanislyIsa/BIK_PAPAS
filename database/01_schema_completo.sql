--------------------------------------------------------------------------
-- BIK-PAPAS - Script de Base de Datos Oracle (CORREGIDO Y COMPLETO)
--------------------------------------------------------------------------
-- Cambios respecto al script original:
--  1. Se reordenaron las CREATE TABLE para respetar dependencias de FK
--     (ORDEN y CLIENTE ahora se crean ANTES de VENTA, que las referencia).
--  2. Se agrego la tabla LOG_ACCESO (auditoria de seguridad) + su secuencia.
--  3. Se corrigio el INSERT del usuario admin (ver 03_seed_data.sql).
--  4. Se elimino la sentencia SQL invalida que estaba al final del script
--     original ("SELECT WHERE DATE = ...").
--------------------------------------------------------------------------

-- ===================== TABLAS DE REFERENCIA / CATALOGO =====================

CREATE TABLE rol (
    id_rol      NUMBER         NOT NULL,
    nombre      VARCHAR2(80)   NOT NULL,
    descripcion VARCHAR2(255),
    CONSTRAINT pk_rol        PRIMARY KEY (id_rol),
    CONSTRAINT uq_rol_nombre UNIQUE (nombre)
);

CREATE TABLE forma_pago (
    id_forma  NUMBER        NOT NULL,
    nombre    VARCHAR2(50)  NOT NULL,
    CONSTRAINT pk_forma_pago   PRIMARY KEY (id_forma),
    CONSTRAINT uq_forma_nombre UNIQUE (nombre)
);

CREATE TABLE estado_empleado (
    id_estado_empleado NUMBER       NOT NULL,
    nombre             VARCHAR2(20) NOT NULL,
    CONSTRAINT pk_estado_empleado PRIMARY KEY (id_estado_empleado)
);

CREATE TABLE estado_evaluacion (
    id_estado_evaluacion NUMBER       NOT NULL,
    nombre               VARCHAR2(20) NOT NULL,
    CONSTRAINT pk_estado_evaluacion PRIMARY KEY (id_estado_evaluacion)
);

CREATE TABLE estado_contrato (
    id_estado_contrato NUMBER       NOT NULL,
    nombre             VARCHAR2(20) NOT NULL,
    CONSTRAINT pk_estado_contrato PRIMARY KEY (id_estado_contrato)
);

CREATE TABLE estado_cargo (
    id_estado_cargo NUMBER       NOT NULL,
    nombre          VARCHAR2(20) NOT NULL,
    CONSTRAINT pk_estado_cargo PRIMARY KEY (id_estado_cargo)
);

CREATE TABLE tipo_retiro (
    id_tipo_retiro NUMBER       NOT NULL,
    nombre_tipo    VARCHAR2(20) NOT NULL,
    CONSTRAINT pk_tipo_retiro PRIMARY KEY (id_tipo_retiro)
);

-- ===================== MODULO DE RECURSOS HUMANOS =====================

CREATE TABLE persona (
    id_persona NUMBER        NOT NULL,
    nombre     VARCHAR2(60)  NOT NULL,
    apellido   VARCHAR2(60)  NOT NULL,
    dni        VARCHAR2(15)  NOT NULL,
    sexo       CHAR(1)       NOT NULL,
    telefono   VARCHAR2(15),
    direccion  VARCHAR2(150),
    CONSTRAINT pk_persona      PRIMARY KEY (id_persona),
    CONSTRAINT uq_persona_dni  UNIQUE (dni),
    CONSTRAINT ck_persona_sexo CHECK (sexo IN ('M','F'))
);

CREATE TABLE postulante (
    id_postulante NUMBER        NOT NULL,
    id_persona    NUMBER        NOT NULL,
    archivo_cv    VARCHAR2(255),
    CONSTRAINT pk_postulante      PRIMARY KEY (id_postulante),
    CONSTRAINT uq_postulante_pers UNIQUE (id_persona),
    CONSTRAINT fk_post_persona
        FOREIGN KEY (id_persona) REFERENCES persona (id_persona)
);

CREATE TABLE empleado (
    id_empleado        NUMBER NOT NULL,
    id_postulante      NUMBER NOT NULL,
    id_estado_empleado NUMBER NOT NULL,
    fecha_ingreso      DATE   NOT NULL,
    CONSTRAINT pk_empleado      PRIMARY KEY (id_empleado),
    CONSTRAINT uq_empleado_post UNIQUE (id_postulante),
    CONSTRAINT fk_emp_postulante
        FOREIGN KEY (id_postulante)      REFERENCES postulante (id_postulante),
    CONSTRAINT fk_emp_estado
        FOREIGN KEY (id_estado_empleado) REFERENCES estado_empleado (id_estado_empleado)
);

CREATE TABLE usuario (
    id_usuario  NUMBER         NOT NULL,
    id_empleado NUMBER         NOT NULL,
    id_rol      NUMBER         NOT NULL,
    username    VARCHAR2(100)  NOT NULL,
    password    VARCHAR2(255)  NOT NULL,
    CONSTRAINT pk_usuario      PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_emp  UNIQUE (id_empleado),
    CONSTRAINT uq_username     UNIQUE (username),
    CONSTRAINT fk_usuario_emp
        FOREIGN KEY (id_empleado) REFERENCES empleado (id_empleado),
    CONSTRAINT fk_usuario_rol
        FOREIGN KEY (id_rol)      REFERENCES rol (id_rol)
);

CREATE TABLE evaluacion (
    id_evaluacion        NUMBER       NOT NULL,
    id_postulante        NUMBER       NOT NULL,
    id_estado_evaluacion NUMBER       NOT NULL,
    fecha_evaluacion     DATE         NOT NULL,
    calificacion         NUMBER(5,2),
    CONSTRAINT pk_evaluacion PRIMARY KEY (id_evaluacion),
    CONSTRAINT fk_eval_post
        FOREIGN KEY (id_postulante)        REFERENCES postulante (id_postulante),
    CONSTRAINT fk_eval_estado
        FOREIGN KEY (id_estado_evaluacion) REFERENCES estado_evaluacion (id_estado_evaluacion)
);

CREATE TABLE cargo (
    id_cargo        NUMBER        NOT NULL,
    id_estado_cargo NUMBER        NOT NULL,
    nombre_cargo    VARCHAR2(80)  NOT NULL,
    descripcion     VARCHAR2(255),
    CONSTRAINT pk_cargo PRIMARY KEY (id_cargo),
    CONSTRAINT fk_cargo_estado
        FOREIGN KEY (id_estado_cargo) REFERENCES estado_cargo (id_estado_cargo)
);

CREATE TABLE contrato (
    id_contrato        NUMBER       NOT NULL,
    id_empleado        NUMBER       NOT NULL,
    id_cargo           NUMBER       NOT NULL,
    id_estado_contrato NUMBER       NOT NULL,
    fecha_inicio       DATE         NOT NULL,
    fecha_fin          DATE,
    sueldo             NUMBER(10,2) NOT NULL,
    CONSTRAINT pk_contrato        PRIMARY KEY (id_contrato),
    CONSTRAINT ck_contrato_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio),
    CONSTRAINT fk_contrato_emp
        FOREIGN KEY (id_empleado)        REFERENCES empleado (id_empleado),
    CONSTRAINT fk_contrato_cargo
        FOREIGN KEY (id_cargo)           REFERENCES cargo (id_cargo),
    CONSTRAINT fk_contrato_estado
        FOREIGN KEY (id_estado_contrato) REFERENCES estado_contrato (id_estado_contrato)
);

CREATE TABLE asistencia (
    id_asistencia NUMBER NOT NULL,
    id_empleado   NUMBER NOT NULL,
    fecha         DATE   NOT NULL,
    hora_ingreso  DATE,
    hora_salida   DATE,
    CONSTRAINT pk_asistencia PRIMARY KEY (id_asistencia),
    CONSTRAINT fk_asistencia_emp
        FOREIGN KEY (id_empleado) REFERENCES empleado (id_empleado)
);

CREATE TABLE boleta_pago (
    id_boleta       NUMBER        NOT NULL,
    id_empleado     NUMBER        NOT NULL,
    fecha_emision   DATE          NOT NULL,
    dias_trabajados NUMBER(3)     NOT NULL,
    sueldo_base     NUMBER(10,2)  NOT NULL,
    descuentos      NUMBER(10,2)  DEFAULT 0 NOT NULL,
    sueldo_neto     NUMBER(10,2)  NOT NULL,
    CONSTRAINT pk_boleta PRIMARY KEY (id_boleta),
    CONSTRAINT fk_boleta_emp
        FOREIGN KEY (id_empleado) REFERENCES empleado (id_empleado)
);

CREATE TABLE retiro_personal (
    id_retiro      NUMBER        NOT NULL,
    id_empleado    NUMBER        NOT NULL,
    id_tipo_retiro NUMBER        NOT NULL,
    fecha_retiro   DATE          NOT NULL,
    motivo         VARCHAR2(255),
    CONSTRAINT pk_retiro     PRIMARY KEY (id_retiro),
    CONSTRAINT uq_retiro_emp UNIQUE (id_empleado),
    CONSTRAINT fk_retiro_emp
        FOREIGN KEY (id_empleado)    REFERENCES empleado (id_empleado),
    CONSTRAINT fk_retiro_tipo
        FOREIGN KEY (id_tipo_retiro) REFERENCES tipo_retiro (id_tipo_retiro)
);

-- ===================== MODULO DE VENTAS / CAJA =====================
-- (CLIENTE, PRODUCTO y ORDEN se adelantan aqui porque VENTA depende de ORDEN)

CREATE TABLE cliente (
    id_cliente     NUMBER        NOT NULL,
    nombre         VARCHAR2(100) NOT NULL,
    datos_contacto VARCHAR2(200),
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente)
);

CREATE TABLE producto (
    id_producto      NUMBER        NOT NULL,
    nombre_producto  VARCHAR2(150) NOT NULL,
    precio           NUMBER(10,2)  NOT NULL,
    stock_disponible NUMBER(10)    DEFAULT 0 NOT NULL,
    disponible       NUMBER(1)     DEFAULT 1 NOT NULL,
    CONSTRAINT pk_producto    PRIMARY KEY (id_producto),
    CONSTRAINT chk_disponible CHECK (disponible IN (0,1))
);

CREATE TABLE orden (
    id_orden    NUMBER        NOT NULL,
    fecha_hora  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP NOT NULL,
    estado      VARCHAR2(30)  DEFAULT 'pendiente' NOT NULL,
    monto_total NUMBER(10,2)  DEFAULT 0 NOT NULL,
    estado_pago VARCHAR2(20)  DEFAULT 'pendiente' NOT NULL,
    id_cliente  NUMBER        NOT NULL,
    CONSTRAINT pk_orden     PRIMARY KEY (id_orden),
    CONSTRAINT chk_ord_est  CHECK (estado IN ('pendiente','en_preparacion','listo_para_entregar','entregado')),
    CONSTRAINT chk_ord_pago CHECK (estado_pago IN ('pendiente','completado','fallido')),
    CONSTRAINT fk_ord_cli
        FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente)
);

CREATE TABLE sesion_caja (
    id_sesion             NUMBER        NOT NULL,
    fecha_apertura        DATE          NOT NULL,
    monto_apertura        NUMBER(10,2)  NOT NULL,
    fecha_cierre          DATE,
    monto_efectivo_cierre NUMBER(10,2),
    monto_yape_plin       NUMBER(10,2),
    total_ventas_sistema  NUMBER(10,2),
    observacion           VARCHAR2(500),
    motivo                VARCHAR2(255),
    monto_fondo_vuelto    NUMBER(10,2),
    estado_sesion         VARCHAR2(10)  DEFAULT 'ABIERTA' NOT NULL,
    id_usuario            NUMBER        NOT NULL,
    CONSTRAINT pk_sesion_caja PRIMARY KEY (id_sesion),
    CONSTRAINT chk_sesion_est CHECK (estado_sesion IN ('ABIERTA','CERRADA')),
    CONSTRAINT fk_sesion_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
);

CREATE TABLE venta (
    id_venta    NUMBER        NOT NULL,
    total       NUMBER(10,2)  NOT NULL,
    fecha_venta DATE          DEFAULT SYSDATE NOT NULL,
    id_sesion   NUMBER        NOT NULL,
    id_forma    NUMBER        NOT NULL,
    id_orden    NUMBER,
    CONSTRAINT pk_venta        PRIMARY KEY (id_venta),
    CONSTRAINT fk_venta_sesion FOREIGN KEY (id_sesion) REFERENCES sesion_caja (id_sesion),
    CONSTRAINT fk_venta_forma  FOREIGN KEY (id_forma)  REFERENCES forma_pago (id_forma),
    CONSTRAINT fk_venta_orden  FOREIGN KEY (id_orden)  REFERENCES orden (id_orden)
);

CREATE TABLE orden_empleado (
    id_orden    NUMBER NOT NULL,
    id_empleado NUMBER NOT NULL,
    CONSTRAINT pk_ord_emp PRIMARY KEY (id_orden, id_empleado),
    CONSTRAINT fk_oe_ord
        FOREIGN KEY (id_orden)    REFERENCES orden (id_orden),
    CONSTRAINT fk_oe_emp
        FOREIGN KEY (id_empleado) REFERENCES empleado (id_empleado)
);

CREATE TABLE detalle_orden (
    id_detalle      NUMBER       NOT NULL,
    cantidad        NUMBER(10)   NOT NULL,
    precio_unitario NUMBER(10,2) NOT NULL,
    subtotal        NUMBER(10,2) GENERATED ALWAYS AS (cantidad * precio_unitario) VIRTUAL,
    id_orden        NUMBER       NOT NULL,
    id_producto     NUMBER       NOT NULL,
    CONSTRAINT pk_detalle  PRIMARY KEY (id_detalle),
    CONSTRAINT chk_det_qty CHECK (cantidad > 0),
    CONSTRAINT fk_det_ord
        FOREIGN KEY (id_orden)    REFERENCES orden (id_orden),
    CONSTRAINT fk_det_pro
        FOREIGN KEY (id_producto) REFERENCES producto (id_producto)
);

CREATE TABLE pago (
    id_pago        NUMBER        NOT NULL,
    monto_pagado   NUMBER(10,2)  NOT NULL,
    fecha_pago     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP NOT NULL,
    estado_pago    VARCHAR2(20)  DEFAULT 'completado' NOT NULL,
    id_orden       NUMBER        NOT NULL,
    id_forma       NUMBER        NOT NULL,
    CONSTRAINT pk_pago       PRIMARY KEY (id_pago),
    CONSTRAINT uq_pago_orden UNIQUE (id_orden),
    CONSTRAINT chk_pago_est  CHECK (estado_pago IN ('completado','fallido','reintento')),
    CONSTRAINT fk_pago_ord
        FOREIGN KEY (id_orden) REFERENCES orden (id_orden),
    CONSTRAINT fk_pago_forma
        FOREIGN KEY (id_forma) REFERENCES forma_pago (id_forma)
);

CREATE TABLE ticket (
    id_ticket      NUMBER        NOT NULL,
    numero_orden   VARCHAR2(20)  NOT NULL,
    nombre_cliente VARCHAR2(100) NOT NULL,
    fecha_emision  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP NOT NULL,
    id_orden       NUMBER        NOT NULL,
    id_empleado    NUMBER        NOT NULL,
    CONSTRAINT pk_ticket       PRIMARY KEY (id_ticket),
    CONSTRAINT uq_ticket_orden UNIQUE (id_orden),
    CONSTRAINT fk_tick_ord
        FOREIGN KEY (id_orden)    REFERENCES orden (id_orden),
    CONSTRAINT fk_tick_emp
        FOREIGN KEY (id_empleado) REFERENCES empleado (id_empleado)
);

-- ===================== TABLA NUEVA DE SEGURIDAD =====================
-- No existia en el esquema original. Registra cada intento de login
-- (exitoso o fallido) para auditoria, requerido por SecurityConfig.java
-- (AuthenticationSuccessHandler / AuthenticationFailureHandler).

CREATE TABLE log_acceso (
    id_log           NUMBER         NOT NULL,
    username_intento VARCHAR2(100)  NOT NULL,
    exitoso          NUMBER(1)      NOT NULL,
    fecha_hora       TIMESTAMP      DEFAULT CURRENT_TIMESTAMP NOT NULL,
    ip_origen        VARCHAR2(45),
    motivo_fallo     VARCHAR2(255),
    id_usuario       NUMBER,
    CONSTRAINT pk_log_acceso  PRIMARY KEY (id_log),
    CONSTRAINT chk_log_exito  CHECK (exitoso IN (0,1)),
    CONSTRAINT fk_log_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
);
