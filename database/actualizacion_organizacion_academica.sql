-- ============================================================================
-- SCRIPT DE ACTUALIZACIÓN INCREMENTAL: ORGANIZACIÓN ACADÉMICA Y REPORTES
-- CETPRO Nuestra Señora de las Mercedes
-- No elimina tablas ni borra datos existentes. Es 100% idempotente.
-- ============================================================================

USE PlantillaWeb;
GO

-- 1. Agregar columna anio_academico en periodo_academico si no existe
IF COL_LENGTH('dbo.periodo_academico', 'anio_academico') IS NULL
BEGIN
    ALTER TABLE dbo.periodo_academico ADD anio_academico INT NULL;
    EXEC('UPDATE dbo.periodo_academico SET anio_academico = YEAR(fecha_inicio) WHERE anio_academico IS NULL;');
    ALTER TABLE dbo.periodo_academico ALTER COLUMN anio_academico INT NOT NULL;
END
GO

-- 2. Asegurar columna id_periodo en dbo.curso para asociar asignaturas a periodos específicos si se requiere
IF COL_LENGTH('dbo.curso', 'id_periodo') IS NULL
BEGIN
    ALTER TABLE dbo.curso ADD id_periodo INT NULL;
    ALTER TABLE dbo.curso ADD CONSTRAINT FK_curso_periodo FOREIGN KEY (id_periodo) REFERENCES dbo.periodo_academico(id_periodo);
    
    -- Asociar cursos existentes al primer periodo activo por defecto
    EXEC('DECLARE @idPer INT = (SELECT TOP 1 id_periodo FROM dbo.periodo_academico ORDER BY id_periodo ASC);
          UPDATE dbo.curso SET id_periodo = @idPer WHERE id_periodo IS NULL;');
END
GO

-- 3. Índices de rendimiento para consultas de organización académica y filtros de exportación
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_curso_programa_periodo' AND object_id = OBJECT_ID('dbo.curso'))
BEGIN
    CREATE INDEX IX_curso_programa_periodo ON dbo.curso(id_programa, id_periodo, id_docente);
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_matricula_estudiante_prog_per' AND object_id = OBJECT_ID('dbo.matricula'))
BEGIN
    CREATE INDEX IX_matricula_estudiante_prog_per ON dbo.matricula(id_estudiante, id_programa, id_periodo, estado);
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_matricula_curso_curso_mat' AND object_id = OBJECT_ID('dbo.matricula_curso'))
BEGIN
    CREATE INDEX IX_matricula_curso_curso_mat ON dbo.matricula_curso(id_curso, id_matricula, estado);
END
GO

-- 4. Asegurar registros de cursos y asignaciones para todos los programas si estuvieran vacíos
DECLARE @pSoft INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-SOFT');
DECLARE @pElec INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-ELEC');
DECLARE @pCont INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-CONT');
DECLARE @pGest INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-GEST');
DECLARE @dDoc1 INT = (SELECT TOP 1 id_docente FROM dbo.docente WHERE dni = '11223344');
DECLARE @dDoc2 INT = (SELECT TOP 1 id_docente FROM dbo.docente WHERE dni = '55667788');
DECLARE @idPeriodoDef INT = (SELECT TOP 1 id_periodo FROM dbo.periodo_academico ORDER BY id_periodo ASC);

IF @pCont IS NOT NULL AND NOT EXISTS (SELECT 1 FROM dbo.curso WHERE id_programa = @pCont)
BEGIN
    INSERT INTO dbo.curso (codigo, nombre, creditos, horas_semanales, semestre, id_programa, id_docente, id_periodo) VALUES
    ('CONT-101', 'Contabilidad General y Libros', 4, 6, 'I Semestre', @pCont, @dDoc2, @idPeriodoDef),
    ('CONT-102', 'Legislación Tributaria y Laboral', 3, 4, 'I Semestre', @pCont, @dDoc2, @idPeriodoDef);
END

IF @pGest IS NOT NULL AND NOT EXISTS (SELECT 1 FROM dbo.curso WHERE id_programa = @pGest)
BEGIN
    INSERT INTO dbo.curso (codigo, nombre, creditos, horas_semanales, semestre, id_programa, id_docente, id_periodo) VALUES
    ('GEST-101', 'Administración y Gestión Empresarial', 4, 6, 'I Semestre', @pGest, @dDoc2, @idPeriodoDef),
    ('GEST-102', 'Marketing Digital y Ventas', 3, 4, 'I Semestre', @pGest, @dDoc1, @idPeriodoDef);
END
GO

PRINT 'Actualización de Organización Académica completada exitosamente.';
GO
