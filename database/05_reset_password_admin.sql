--------------------------------------------------------------------------
-- Ejecutar este script si ya tienes la BD creada y quieres
-- resetear la contraseña del admin.
-- Usuario: admin
-- Contraseña: admin123
--------------------------------------------------------------------------
UPDATE usuario
SET password = '$2a$10$SG5bCpGj.tydytOZFF7VgOa2kynjKzZJnDuNr.Un7OcQpmXLS98Ii'
WHERE username = 'admin';

COMMIT;
