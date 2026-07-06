--------------------------------------------------------------------------
-- BIK-PAPAS - Vistas
--------------------------------------------------------------------------
CREATE OR REPLACE VIEW vista_ordenes_completas AS
SELECT
    o.id_orden,
    c.nombre                        AS cliente,
    o.fecha_hora,
    o.estado                        AS estado_orden,
    o.estado_pago,
    o.monto_total,
    fp.nombre                       AS forma_pago,
    t.numero_orden                  AS numero_ticket
FROM orden o
JOIN cliente       c  ON c.id_cliente = o.id_cliente
LEFT JOIN pago     p  ON p.id_orden   = o.id_orden
LEFT JOIN forma_pago fp ON fp.id_forma = p.id_forma
LEFT JOIN ticket   t  ON t.id_orden   = o.id_orden;

CREATE OR REPLACE VIEW vista_sesiones_caja AS
SELECT
    sc.id_sesion,
    u.username,
    pe.nombre || ' ' || pe.apellido                             AS nombre_empleado,
    r.nombre                                                     AS rol,
    sc.fecha_apertura,
    sc.fecha_cierre,
    sc.monto_apertura,
    sc.total_ventas_sistema,
    (NVL(sc.monto_efectivo_cierre,0) + NVL(sc.monto_yape_plin,0))
        - NVL(sc.total_ventas_sistema,0)                        AS monto_diferencia,
    sc.estado_sesion
FROM sesion_caja sc
JOIN usuario    u  ON u.id_usuario    = sc.id_usuario
JOIN empleado   e  ON e.id_empleado   = u.id_empleado
JOIN postulante po ON po.id_postulante = e.id_postulante
JOIN persona    pe ON pe.id_persona   = po.id_persona
JOIN rol        r  ON r.id_rol        = u.id_rol;
