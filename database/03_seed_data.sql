--------------------------------------------------------------------------
-- BIK-PAPAS - Datos semilla (catalogos + usuario administrador)
-- EJECUTAR SOLO UNA VEZ sobre una BD limpia (tablas vacias).
--------------------------------------------------------------------------

-- ---- Roles ----
INSERT INTO rol (id_rol, nombre, descripcion) VALUES (seq_rol.NEXTVAL, 'Administrador',  'Acceso total al sistema');
INSERT INTO rol (id_rol, nombre, descripcion) VALUES (seq_rol.NEXTVAL, 'Cajero',         'Procesa cobros y emite tickets - RF09, RF10');
INSERT INTO rol (id_rol, nombre, descripcion) VALUES (seq_rol.NEXTVAL, 'Recepcionista',  'Registra pedidos y verifica disponibilidad - RF06, RF07, RF08, RF13');
INSERT INTO rol (id_rol, nombre, descripcion) VALUES (seq_rol.NEXTVAL, 'Cocinero',       'Prepara y despacha ordenes - RF11, RF12');

-- ---- Formas de pago ----
INSERT INTO forma_pago (id_forma, nombre) VALUES (seq_forma_pago.NEXTVAL, 'Efectivo');
INSERT INTO forma_pago (id_forma, nombre) VALUES (seq_forma_pago.NEXTVAL, 'Yape');
INSERT INTO forma_pago (id_forma, nombre) VALUES (seq_forma_pago.NEXTVAL, 'Plin');
INSERT INTO forma_pago (id_forma, nombre) VALUES (seq_forma_pago.NEXTVAL, 'Mixto');

-- ---- Estados ----
INSERT INTO estado_empleado   (id_estado_empleado, nombre) VALUES (seq_estado_empleado.NEXTVAL, 'activo');
INSERT INTO estado_empleado   (id_estado_empleado, nombre) VALUES (seq_estado_empleado.NEXTVAL, 'inactivo');

INSERT INTO estado_evaluacion (id_estado_evaluacion, nombre) VALUES (seq_estado_eval.NEXTVAL, 'aprobado');
INSERT INTO estado_evaluacion (id_estado_evaluacion, nombre) VALUES (seq_estado_eval.NEXTVAL, 'no aprobado');

INSERT INTO estado_contrato   (id_estado_contrato, nombre) VALUES (seq_estado_contrato.NEXTVAL, 'vigente');
INSERT INTO estado_contrato   (id_estado_contrato, nombre) VALUES (seq_estado_contrato.NEXTVAL, 'finalizado');
INSERT INTO estado_contrato   (id_estado_contrato, nombre) VALUES (seq_estado_contrato.NEXTVAL, 'cancelado');

INSERT INTO estado_cargo      (id_estado_cargo, nombre) VALUES (seq_estado_cargo.NEXTVAL, 'activo');
INSERT INTO estado_cargo      (id_estado_cargo, nombre) VALUES (seq_estado_cargo.NEXTVAL, 'inactivo');

INSERT INTO tipo_retiro       (id_tipo_retiro, nombre_tipo) VALUES (seq_tipo_retiro.NEXTVAL, 'renuncia');
INSERT INTO tipo_retiro       (id_tipo_retiro, nombre_tipo) VALUES (seq_tipo_retiro.NEXTVAL, 'despido');

-- ---- Usuario administrador semilla ----
-- Cadena requerida: PERSONA -> POSTULANTE -> EMPLEADO -> USUARIO
-- Password: admin123  (BCrypt $2a$10$... generado con BCryptPasswordEncoder)
-- IMPORTANTE: cambiar esta contrasena despues del primer login en produccion.

INSERT INTO persona (id_persona, nombre, apellido, dni, sexo, telefono, direccion)
VALUES (seq_persona.NEXTVAL, 'Administrador', 'Sistema', '00000000', 'M', NULL, NULL);

INSERT INTO postulante (id_postulante, id_persona, archivo_cv)
VALUES (seq_postulante.NEXTVAL,
        (SELECT id_persona FROM persona WHERE dni = '00000000'),
        NULL);

INSERT INTO empleado (id_empleado, id_postulante, id_estado_empleado, fecha_ingreso)
VALUES (
    seq_empleado.NEXTVAL,
    (SELECT id_postulante FROM postulante
     WHERE id_persona = (SELECT id_persona FROM persona WHERE dni = '00000000')),
    (SELECT id_estado_empleado FROM estado_empleado WHERE nombre = 'activo'),
    SYSDATE
);

-- Hash BCrypt de "admin123" con prefijo $2a$ (compatible con BCryptPasswordEncoder de Spring)
INSERT INTO usuario (id_usuario, id_empleado, id_rol, username, password)
VALUES (
    seq_usuario.NEXTVAL,
    (SELECT id_empleado FROM empleado WHERE id_postulante =
        (SELECT id_postulante FROM postulante WHERE id_persona =
            (SELECT id_persona FROM persona WHERE dni = '00000000'))),
    (SELECT id_rol FROM rol WHERE nombre = 'Administrador'),
    'admin',
    '$2a$10$SG5bCpGj.tydytOZFF7VgOa2kynjKzZJnDuNr.Un7OcQpmXLS98Ii'
);

COMMIT;
