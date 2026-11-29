-- Migracion segura e idempotente: agregar rol Docente a dbo.rol si no existe
USE PlantillaWeb;
GO

IF NOT EXISTS (SELECT 1 FROM dbo.rol WHERE nombre = 'Docente')
BEGIN
    INSERT INTO dbo.rol (nombre) VALUES ('Docente');
    PRINT 'Rol Docente agregado a dbo.rol.';
END
ELSE
BEGIN
    PRINT 'Rol Docente ya existe en dbo.rol.';
END
GO
