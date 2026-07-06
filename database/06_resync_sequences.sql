--------------------------------------------------------------------------
-- BIK-PAPAS - Resincronizar secuencias con los datos existentes
--------------------------------------------------------------------------
-- CUANDO USAR ESTE SCRIPT:
-- El script original (version vieja) insertaba filas con IDs fijos
-- (por ejemplo INSERT INTO persona (id_persona, ...) VALUES (1, ...))
-- en vez de usar SEQ.NEXTVAL. Si esa version llego a ejecutarse contra
-- tu base de datos, las secuencias (seq_persona, seq_postulante, etc.)
-- quedaron en 1 mientras la tabla ya tenia una fila con id = 1.
--
-- Efecto real: la primera vez que alguien registra un postulante (o
-- cualquier otro registro) desde la aplicacion, JPA pide
-- seq_persona.NEXTVAL, que devuelve 1 otra vez -> choca con la fila que
-- ya existe -> ORA-00001: unique constraint violated -> el formulario
-- "no deja registrar" (la app no mostraba el motivo real del error).
--
-- Este script mueve cada secuencia a MAX(id)+1 de su tabla, sin borrar
-- ni modificar ningun dato. Es seguro ejecutarlo las veces que haga
-- falta. Ejecutalo una vez despues de crear el esquema y cargar datos,
-- y de nuevo si en algun momento insertaste filas manualmente con IDs
-- fijos.
--------------------------------------------------------------------------

DECLARE
    PROCEDURE resync(p_seq VARCHAR2, p_tabla VARCHAR2, p_columna VARCHAR2) IS
        v_max      NUMBER;
        v_curr     NUMBER;
        v_incremento NUMBER;
    BEGIN
        EXECUTE IMMEDIATE 'SELECT NVL(MAX(' || p_columna || '),0) FROM ' || p_tabla
            INTO v_max;

        EXECUTE IMMEDIATE 'SELECT ' || p_seq || '.NEXTVAL FROM dual' INTO v_curr;

        v_incremento := (v_max + 1) - (v_curr + 1);

        IF v_incremento <> 0 THEN
            EXECUTE IMMEDIATE 'ALTER SEQUENCE ' || p_seq || ' INCREMENT BY ' || v_incremento;
            EXECUTE IMMEDIATE 'SELECT ' || p_seq || '.NEXTVAL FROM dual' INTO v_curr;
            EXECUTE IMMEDIATE 'ALTER SEQUENCE ' || p_seq || ' INCREMENT BY 1';
        END IF;

        DBMS_OUTPUT.PUT_LINE(p_seq || ' -> proximo valor: ' || (v_max + 1));
    END;
BEGIN
    resync('seq_rol',             'rol',             'id_rol');
    resync('seq_forma_pago',      'forma_pago',      'id_forma');
    resync('seq_estado_empleado', 'estado_empleado', 'id_estado_empleado');
    resync('seq_estado_eval',     'estado_evaluacion','id_estado_evaluacion');
    resync('seq_estado_contrato', 'estado_contrato', 'id_estado_contrato');
    resync('seq_estado_cargo',    'estado_cargo',    'id_estado_cargo');
    resync('seq_tipo_retiro',     'tipo_retiro',     'id_tipo_retiro');
    resync('seq_persona',         'persona',         'id_persona');
    resync('seq_postulante',      'postulante',      'id_postulante');
    resync('seq_empleado',        'empleado',        'id_empleado');
    resync('seq_usuario',         'usuario',         'id_usuario');
    resync('seq_evaluacion',      'evaluacion',      'id_evaluacion');
    resync('seq_cargo',           'cargo',           'id_cargo');
    resync('seq_contrato',        'contrato',        'id_contrato');
    resync('seq_asistencia',      'asistencia',      'id_asistencia');
    resync('seq_boleta_pago',     'boleta_pago',     'id_boleta');
    resync('seq_retiro',          'retiro_personal', 'id_retiro');
    resync('seq_sesion_caja',     'sesion_caja',     'id_sesion');
    resync('seq_venta',           'venta',           'id_venta');
    resync('seq_cliente',         'cliente',         'id_cliente');
    resync('seq_producto',        'producto',        'id_producto');
    resync('seq_orden',           'orden',           'id_orden');
    resync('seq_detalle_orden',   'detalle_orden',   'id_detalle');
    resync('seq_pago',            'pago',            'id_pago');
    resync('seq_ticket',          'ticket',          'id_ticket');
    resync('seq_log_acceso',      'log_acceso',      'id_log');
END;
/
