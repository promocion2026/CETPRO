<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<c:set var="activo" value="academico" />
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<style>
/* ─── ESTILOS ORGANIZACIÓN ACADÉMICA CETPRO MERCEDES ─── */
.academico-container {
    padding: 24px 32px 60px 32px;
    background-color: #F4F5F8;
    min-height: calc(100vh - 70px);
    font-family: 'Poppins', sans-serif;
    color: #1E293B;
}

@media (max-width: 768px) {
    .academico-container { padding: 14px 10px 40px 10px; }
}

.academico-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    margin-bottom: 24px;
    flex-wrap: wrap;
    gap: 16px;
}

.academico-title {
    font-size: 2rem;
    font-weight: 800;
    color: #0F172A;
    letter-spacing: -0.4px;
    margin-bottom: 4px;
    line-height: 1.15;
}

.academico-subtitle {
    font-size: 0.9rem;
    color: #64748B;
    margin-bottom: 0;
}

.badge-inst {
    background: #FFFFFF;
    border: 1.5px solid #F0DCDC;
    border-radius: 50px;
    padding: 8px 22px;
    font-weight: 700;
    font-size: 0.82rem;
    color: #8B1419;
    box-shadow: 0 2px 10px rgba(139,20,25,0.07);
    display: inline-flex;
    align-items: center;
    gap: 7px;
}

/* Tarjeta de Filtros */
.filtro-card {
    background: #FFFFFF;
    border: 1px solid #E8EDF4;
    border-radius: 20px;
    padding: 24px 26px;
    margin-bottom: 24px;
    box-shadow: 0 4px 18px rgba(15,23,42,0.03);
}

.filtro-card-title {
    font-size: 1rem;
    font-weight: 700;
    color: #0F172A;
    margin-bottom: 18px;
    display: flex;
    align-items: center;
    gap: 9px;
}

.filtro-icon-box {
    width: 34px; height: 34px;
    background: #FEE2E2;
    color: #8B1419;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 0.9rem;
}

.form-label-custom {
    font-size: 0.76rem;
    font-weight: 700;
    color: #64748B;
    text-transform: uppercase;
    letter-spacing: 0.5px;
    margin-bottom: 6px;
    display: block;
}

.form-select-custom, .form-input-custom {
    width: 100%;
    padding: 9px 14px;
    border: 1.5px solid #E2E8F0;
    border-radius: 12px;
    font-size: 0.86rem;
    font-family: 'Poppins', sans-serif;
    color: #1E293B;
    background: #F8FAFC;
    outline: none;
    transition: all 0.2s ease;
}

.form-select-custom:focus, .form-input-custom:focus {
    border-color: #8B1419;
    background: #FFFFFF;
    box-shadow: 0 0 0 3px rgba(139,20,25,0.08);
}

/* Botones de Acción */
.btn-filtrar {
    background: #0F172A;
    color: #FFFFFF;
    border: none;
    border-radius: 50px;
    padding: 10px 24px;
    font-weight: 700;
    font-size: 0.86rem;
    cursor: pointer;
    display: inline-flex;
    align-items: center;
    gap: 7px;
    transition: all 0.2s ease;
}

.btn-filtrar:hover {
    background: #1E293B;
    transform: translateY(-1px);
    color: #FFFFFF;
}

.btn-exportar-excel {
    background: linear-gradient(135deg, #16A34A, #22C55E);
    color: #FFFFFF;
    border: none;
    border-radius: 50px;
    padding: 10px 24px;
    font-weight: 700;
    font-size: 0.86rem;
    text-decoration: none;
    display: inline-flex;
    align-items: center;
    gap: 8px;
    box-shadow: 0 4px 14px rgba(22,163,74,0.3);
    transition: all 0.25s ease;
}

.btn-exportar-excel:hover {
    background: linear-gradient(135deg, #15803D, #16A34A);
    transform: translateY(-2px);
    box-shadow: 0 6px 18px rgba(21,128,61,0.4);
    color: #FFFFFF;
}

/* Cursos Cards en Grid */
.cursos-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(290px, 1fr));
    gap: 14px;
    margin-bottom: 24px;
}

.curso-item-card {
    background: #FFFFFF;
    border: 1px solid #E8EDF4;
    border-radius: 16px;
    padding: 16px 18px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    transition: all 0.2s ease;
}

.curso-item-card:hover {
    border-color: #8B1419;
    box-shadow: 0 6px 16px rgba(139,20,25,0.06);
    transform: translateY(-2px);
}

.curso-code-badge {
    background: #FEE2E2;
    color: #8B1419;
    font-size: 0.72rem;
    font-weight: 700;
    padding: 3px 9px;
    border-radius: 8px;
    letter-spacing: 0.4px;
}

.curso-title {
    font-size: 0.92rem;
    font-weight: 700;
    color: #0F172A;
    margin: 6px 0;
}

.curso-docente-row {
    display: flex;
    align-items: center;
    gap: 7px;
    font-size: 0.78rem;
    color: #64748B;
    margin-top: 4px;
}

/* Tabla Estudiantes */
.tabla-card {
    background: #FFFFFF;
    border: 1px solid #E8EDF4;
    border-radius: 20px;
    box-shadow: 0 4px 20px rgba(15,23,42,0.035);
    overflow: hidden;
}

.tabla-card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px 24px;
    border-bottom: 1px solid #F1F5F9;
    flex-wrap: wrap;
    gap: 12px;
}

.tabla-custom {
    width: 100%;
    border-collapse: collapse;
    font-size: 0.86rem;
}

.tabla-custom thead tr { background: #F8FAFC; }

.tabla-custom th {
    padding: 12px 18px;
    font-size: 0.7rem;
    font-weight: 700;
    color: #64748B;
    text-transform: uppercase;
    letter-spacing: 0.6px;
    border-bottom: 1px solid #F1F5F9;
    white-space: nowrap;
}

.tabla-custom td {
    padding: 14px 18px;
    border-bottom: 1px solid #F8FAFC;
    vertical-align: middle;
}

.tabla-custom tbody tr:hover { background: #FAFBFF; }

.avatar-mini {
    width: 36px; height: 36px;
    border-radius: 50%;
    object-fit: cover;
    border: 2px solid #F1F5F9;
}

.status-badge {
    display: inline-flex;
    align-items: center;
    gap: 5px;
    padding: 4px 12px;
    border-radius: 50px;
    font-size: 0.72rem;
    font-weight: 700;
}

.status-badge.activo { background: #DCFCE7; color: #15803D; }
.status-badge.inactivo { background: #FEF2F2; color: #C0141B; }
</style>

<div class="academico-container">

    <!-- ── ENCABEZADO ── -->
    <div class="academico-header">
        <div>
            <h1 class="academico-title">
                <i class="fa-solid fa-sitemap me-2" style="color:#8B1419;font-size:1.6rem;vertical-align:middle;"></i>
                Organización Académica y Nómina
            </h1>
            <p class="academico-subtitle">
                Gestión jerárquica de Programas de Estudio, Años, Periodos, Cursos, Docentes y Estudiantes Inscritos
            </p>
        </div>
        <div>
            <span class="badge-inst">
                <i class="fa-solid fa-graduation-cap"></i> CETPRO Las Mercedes &bull; 2025
            </span>
        </div>
    </div>

    <!-- ── PANEL DE FILTROS EN CASCADA ── -->
    <div class="filtro-card">
        <div class="filtro-card-title">
            <div class="filtro-icon-box"><i class="fa-solid fa-filter"></i></div>
            Criterios de Filtrado y Organización Académica
        </div>

        <form method="GET" action="${pageContext.request.contextPath}/academico" id="formFiltros">
            <div class="row g-3">
                
                <!-- 1. Programa / Carrera -->
                <div class="col-12 col-md-4">
                    <label class="form-label-custom">Programa de Estudio / Carrera</label>
                    <select name="idPrograma" class="form-select-custom" onchange="document.getElementById('formFiltros').submit()">
                        <option value="">-- Todos los Programas --</option>
                        <c:forEach var="p" items="${programas}">
                            <option value="${p.idPrograma}" ${selPrograma == p.idPrograma ? 'selected' : ''}>
                                <c:out value="${p.nombre}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <!-- 2. Año Académico -->
                <div class="col-12 col-md-2">
                    <label class="form-label-custom">Año Académico</label>
                    <select name="anio" class="form-select-custom" onchange="document.getElementById('formFiltros').submit()">
                        <option value="">Todos los años</option>
                        <c:forEach var="a" items="${anios}">
                            <option value="${a}" ${selAnio == a ? 'selected' : ''}>${a}</option>
                        </c:forEach>
                    </select>
                </div>

                <!-- 3. Periodo Académico -->
                <div class="col-12 col-md-3">
                    <label class="form-label-custom">Periodo Académico</label>
                    <select name="idPeriodo" class="form-select-custom" onchange="document.getElementById('formFiltros').submit()">
                        <option value="">-- Todos los Periodos --</option>
                        <c:forEach var="per" items="${periodos}">
                            <option value="${per.idPeriodo}" ${selPeriodo == per.idPeriodo ? 'selected' : ''}>
                                <c:out value="${per.codigo}" /> - <c:out value="${per.nombre}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <!-- 4. Estado Estudiante -->
                <div class="col-12 col-md-3">
                    <label class="form-label-custom">Estado del Estudiante</label>
                    <select name="estado" class="form-select-custom">
                        <option value="" ${empty selEstado ? 'selected' : ''}>Todos los estados</option>
                        <option value="activo" ${selEstado == 'activo' ? 'selected' : ''}>Estudiantes Activos</option>
                        <option value="Activa" ${selEstado == 'Activa' ? 'selected' : ''}>Matrícula Activa</option>
                        <option value="inactivo" ${selEstado == 'inactivo' ? 'selected' : ''}>Estudiantes Inactivos</option>
                    </select>
                </div>

                <!-- 5. Curso / Módulo Formativo -->
                <div class="col-12 col-md-6">
                    <label class="form-label-custom">Curso o Módulo Formativo</label>
                    <select name="idCurso" class="form-select-custom">
                        <option value="">-- Todos los Cursos / Módulos --</option>
                        <c:forEach var="c" items="${cursos}">
                            <option value="${c.idCurso}" ${selCurso == c.idCurso ? 'selected' : ''}>
                                [<c:out value="${c.codigo}" />] <c:out value="${c.nombre}" /> (${c.semestre})
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <!-- 6. Docente Responsable -->
                <div class="col-12 col-md-6">
                    <label class="form-label-custom">Docente Responsable</label>
                    <select name="idDocente" class="form-select-custom">
                        <option value="">-- Todos los Docentes --</option>
                        <c:forEach var="d" items="${docentes}">
                            <option value="${d.idDocente}" ${selDocente == d.idDocente ? 'selected' : ''}>
                                <c:out value="${d.apellido}" />, <c:out value="${d.nombre}" /> (<c:out value="${d.especialidad}" />)
                            </option>
                        </c:forEach>
                    </select>
                </div>

            </div>

            <!-- Botones de Acción -->
            <div class="d-flex justify-content-between align-items-center mt-4 pt-2 border-top flex-wrap gap-2">
                <div class="text-muted small">
                    <i class="fa-solid fa-circle-info me-1 text-primary"></i>
                    Aplica filtros para consultar nóminas específicas y exportar la lista oficial.
                </div>
                <div class="d-flex gap-2">
                    <a href="${pageContext.request.contextPath}/academico" class="btn btn-outline-secondary rounded-pill px-3 py-2 btn-sm fw-semibold">
                        <i class="fa-solid fa-arrow-rotate-left me-1"></i> Limpiar
                    </a>
                    <button type="submit" class="btn-filtrar">
                        <i class="fa-solid fa-magnifying-glass"></i> Filtrar Resultados
                    </button>
                    <!-- BOTÓN EXPORTAR EXCEL / CSV -->
                    <a href="${pageContext.request.contextPath}/academico/exportar?idPrograma=${selPrograma}&anio=${selAnio}&idPeriodo=${selPeriodo}&idCurso=${selCurso}&idDocente=${selDocente}&estado=${selEstado}" 
                       class="btn-exportar-excel" 
                       title="Descargar lista oficial compatible con Microsoft Excel">
                        <i class="fa-solid fa-file-excel"></i> Exportar a Excel (.CSV)
                    </a>
                </div>
            </div>
        </form>
    </div>

    <!-- ── BLOQUE DE CURSOS Y DOCENTES ASIGNADOS AL PROGRAMA ── -->
    <c:if test="${not empty cursos}">
        <div class="mb-4">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h6 class="fw-bold text-dark mb-0" style="font-size:0.95rem;">
                    <i class="fa-solid fa-book-open me-2" style="color:#8B1419;"></i>
                    Módulos y Asignaturas a Cargo (${totalCursosPrograma})
                </h6>
                <span class="text-muted small">Docentes titulares asignados en el programa</span>
            </div>

            <div class="cursos-grid">
                <c:forEach var="c" items="${cursos}">
                    <div class="curso-item-card">
                        <div>
                            <div class="d-flex justify-content-between align-items-center mb-1">
                                <span class="curso-code-badge"><c:out value="${c.codigo}" /></span>
                                <span class="badge bg-light text-muted border" style="font-size:0.7rem;"><c:out value="${c.horasSemanales}" /> h/sem</span>
                            </div>
                            <div class="curso-title"><c:out value="${c.nombre}" /></div>
                        </div>
                        <div class="border-top pt-2 mt-2">
                            <div class="curso-docente-row">
                                <i class="fa-solid fa-chalkboard-user text-danger"></i>
                                <span><strong>Docente:</strong> <c:out value="${c.nombreDocente != null ? c.nombreDocente : 'Sin asignar'}" /></span>
                            </div>
                            <div class="d-flex justify-content-between align-items-center mt-1 text-muted" style="font-size:0.73rem;">
                                <span>Semestre: <c:out value="${c.semestre}" /></span>
                                <span><i class="fa-solid fa-users me-1"></i><c:out value="${c.totalEstudiantes}" /> inscritos</span>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </c:if>

    <!-- ── NÓMINA DE ESTUDIANTES RESULTANTES ── -->
    <div class="tabla-card">
        <div class="tabla-card-header">
            <div>
                <h2 class="mb-0 fw-bold" style="font-size:1.05rem;color:#0F172A;">
                    <i class="fa-solid fa-users-viewfinder me-2" style="color:#8B1419;"></i>
                    Estudiantes Inscritos
                </h2>
                <span class="text-muted small">Resultados obtenidos según los filtros seleccionados</span>
            </div>
            <div class="d-flex align-items-center gap-2">
                <span class="badge bg-light text-dark border px-3 py-2 rounded-pill fw-bold">
                    <i class="fa-solid fa-user-check me-1 text-success"></i> ${totalEstudiantesEncontrados} Estudiantes
                </span>
            </div>
        </div>

        <div class="table-responsive">
            <table class="tabla-custom">
                <thead>
                    <tr>
                        <th>N°</th>
                        <th>Estudiante</th>
                        <th>Documento</th>
                        <th>Contacto</th>
                        <th>Ubicación</th>
                        <th>Estado</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="e" items="${estudiantes}" varStatus="status">
                        <tr>
                            <td class="text-muted fw-bold" style="font-size:0.8rem;">${status.count}</td>
                            <td>
                                <div class="d-flex align-items-center gap-2">
                                    <img src="${pageContext.request.contextPath}/assets/images/users/${e.avatar != null ? e.avatar : 'sofia.svg'}" 
                                         class="avatar-mini" alt="Avatar"
                                         onerror="this.src='${pageContext.request.contextPath}/assets/images/users/sofia.svg'">
                                    <div>
                                        <div class="fw-bold text-dark"><c:out value="${e.apellidoPaterno}" /> <c:out value="${e.apellidoMaterno}" />, <c:out value="${e.nombres}" /></div>
                                        <div class="text-muted small" style="font-size:0.72rem;">Código: EST-2025-<c:out value="${e.numeroDocumento}" /></div>
                                    </div>
                                </div>
                            </td>
                            <td>
                                <span class="badge bg-light text-secondary border font-monospace px-2 py-1">
                                    <c:out value="${e.tipoDocumento}" />: <c:out value="${e.numeroDocumento}" />
                                </span>
                            </td>
                            <td>
                                <div style="font-size:0.8rem;">
                                    <i class="fa-solid fa-phone me-1 text-muted"></i> <c:out value="${e.telefono}" />
                                </div>
                                <div class="text-muted small" style="font-size:0.75rem;">
                                    <i class="fa-solid fa-envelope me-1 text-muted"></i> <c:out value="${e.email}" />
                                </div>
                            </td>
                            <td>
                                <span style="font-size:0.8rem;color:#475569;">
                                    <c:out value="${e.distrito}" />, <c:out value="${e.provincia}" />
                                </span>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${e.estado}">
                                        <span class="status-badge activo"><i class="fa-solid fa-circle-check"></i> Activo</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="status-badge inactivo"><i class="fa-solid fa-circle-xmark"></i> Inactivo</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty estudiantes}">
                        <tr>
                            <td colspan="6" class="text-center py-5 text-muted">
                                <i class="fa-solid fa-folder-open fs-2 d-block mb-2 text-secondary opacity-50"></i>
                                No se encontraron estudiantes que coincidan con los criterios de filtrado seleccionados.
                                <div class="mt-2">
                                    <a href="${pageContext.request.contextPath}/academico" class="btn btn-sm btn-outline-danger rounded-pill px-3">
                                        Restablecer Filtros
                                    </a>
                                </div>
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

</div>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>
