--------------------------------------------------------------------------
-- BIK-PAPAS - Ejecutar TODO en orden (SQL*Plus / SQL Developer / DBeaver)
--------------------------------------------------------------------------
@@01_schema_completo.sql
@@02_sequences.sql
@@03_seed_data.sql
@@04_views.sql

-- NOTA: si esta base de datos llego a usarse con una version anterior del
-- script (que insertaba IDs fijos en vez de usar secuencias), ejecuta
-- tambien 06_resync_sequences.sql para evitar choques de llave primaria
-- (ORA-00001) al registrar datos nuevos desde la aplicacion.
