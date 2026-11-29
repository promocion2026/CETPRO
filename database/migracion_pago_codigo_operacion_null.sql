-- Migracion segura e idempotente: permitir NULL en dbo.pago.codigo_operacion
-- Justificacion: el codigo de operacion es opcional (ej. pagos en efectivo o registro manual sin nro de voucher).
USE PlantillaWeb;
GO

IF EXISTS (
    SELECT 1
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = 'dbo'
      AND TABLE_NAME = 'pago'
      AND COLUMN_NAME = 'codigo_operacion'
      AND IS_NULLABLE = 'NO'
)
BEGIN
    ALTER TABLE dbo.pago ALTER COLUMN codigo_operacion VARCHAR(50) NULL;
    PRINT 'Columna dbo.pago.codigo_operacion actualizada a NULL.';
END
ELSE
BEGIN
    PRINT 'Columna dbo.pago.codigo_operacion ya permite NULL o no existe.';
END
GO
