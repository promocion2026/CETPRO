<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="titulo" value="Programas Académicos" scope="request"/>
<c:set var="activo" value="programas" scope="request"/>
<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<div class="page-content">

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
            <h4 class="fw-bold mb-1">
                <i class="fa-solid fa-layer-group text-danger me-2"></i>Programas de Estudio
            </h4>
            <p class="text-muted small mb-0">
                Gestión de programas disponibles, en configuración e históricos. Solo los disponibles con cursos y turnos activos aparecen en Matrícula.
            </p>
        </div>
        <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#modalPrograma"
                onclick="abrirModalNuevoPrograma()">
            <i class="fa-solid fa-plus me-1"></i>Nuevo Programa
        </button>
    </div>

    <%-- Resumen por estado --%>
    <div class="row g-3 mb-4">
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-body py-3">
                    <div class="text-muted small">Total registrados</div>
                    <div class="fs-4 fw-bold">${totalProgramas}</div>
                </div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-body py-3">
                    <div class="text-muted small">Disponibles</div>
                    <div class="fs-4 fw-bold text-success">${totalDisponibles}</div>
                </div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-body py-3">
                    <div class="text-muted small">En configuración</div>
                    <div class="fs-4 fw-bold text-warning">${totalConfiguracion}</div>
                </div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-body py-3">
                    <div class="text-muted small">Históricos</div>
                    <div class="fs-4 fw-bold text-secondary">${totalHistoricos}</div>
                </div>
            </div>
        </div>
    </div>

    <%-- Filtros --%>
    <div class="card border-0 shadow-sm mb-4">
        <div class="card-body">
            <form method="get" action="${ctx}/programas" class="row g-3 align-items-end">
                <div class="col-12 col-md-4">
                    <label class="form-label fw-semibold small" for="filtroEstado">Estado</label>
                    <select name="estado" id="filtroEstado" class="form-select" onchange="this.form.submit()">
                        <option value="" ${empty filtroEstado ? 'selected' : ''}>Todos los estados</option>
                        <option value="disponible" ${filtroEstado == 'disponible' ? 'selected' : ''}>Disponible</option>
                        <option value="sin_vacantes" ${filtroEstado == 'sin_vacantes' ? 'selected' : ''}>Sin vacantes</option>
                        <option value="en_configuracion" ${filtroEstado == 'en_configuracion' ? 'selected' : ''}>En configuración</option>
                        <option value="historico" ${filtroEstado == 'historico' ? 'selected' : ''}>Histórico</option>
                        <option value="inactivo" ${filtroEstado == 'inactivo' ? 'selected' : ''}>Inactivo</option>
                    </select>
                </div>
                <div class="col-12 col-md-5">
                    <label class="form-label fw-semibold small" for="filtroBuscar">Buscar por código o nombre</label>
                    <input type="text" name="q" id="filtroBuscar" class="form-control"
                           value="${fn:escapeXml(buscar)}" placeholder="Ej: Panadería, PROG-...">
                </div>
                <div class="col-12 col-md-3 d-flex gap-2">
                    <button type="submit" class="btn btn-outline-primary flex-grow-1">
                        <i class="fa-solid fa-magnifying-glass me-1"></i>Filtrar
                    </button>
                    <a href="${ctx}/programas" class="btn btn-outline-secondary">Limpiar</a>
                </div>
            </form>
        </div>
    </div>

    <%-- Tabla de programas --%>
    <div class="card border-0 shadow-sm">
        <div class="card-body table-responsive">
            <table id="tablaProgramas" class="table table-hover align-middle w-100">
                <thead class="table-light">
                <tr>
                    <th>Código</th>
                    <th>Programa</th>
                    <th>Duración</th>
                    <th class="text-end">Costo Mat.</th>
                    <th class="text-center">Cursos</th>
                    <th class="text-center">Turnos</th>
                    <th class="text-center">Matrículas</th>
                    <th class="text-center">Estado</th>
                    <th class="text-center">Matrícula</th>
                    <th class="text-end">Acción</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="p" items="${programas}">
                    <tr>
                        <td><span class="badge bg-light text-dark border fw-semibold"><c:out value="${p.codigo}"/></span></td>
                        <td>
                            <div class="fw-semibold"><c:out value="${p.nombre}"/></div>
                            <div class="text-muted small text-truncate" style="max-width: 280px;"><c:out value="${p.descripcion}"/></div>
                        </td>
                        <td><c:out value="${p.duracionTexto}"/></td>
                        <td class="text-end">S/ ${p.costoMatricula}</td>
                        <td class="text-center">
                            <span class="badge ${p.totalCursos > 0 ? 'bg-primary' : 'bg-light text-muted border'}">${p.totalCursos}</span>
                        </td>
                        <td class="text-center">
                            <span class="badge ${p.totalTurnos > 0 ? 'bg-info text-dark' : 'bg-light text-muted border'}">${p.totalTurnos}</span>
                        </td>
                        <td class="text-center">
                            <span class="badge ${p.totalMatriculas > 0 ? 'bg-dark' : 'bg-light text-muted border'}">${p.totalMatriculas}</span>
                        </td>
                        <td class="text-center">
                            <c:choose>
                                <c:when test="${p.estado == 'disponible'}"><span class="badge bg-success">Disponible</span></c:when>
                                <c:when test="${p.estado == 'sin_vacantes'}"><span class="badge bg-warning text-dark">Sin vacantes</span></c:when>
                                <c:when test="${p.estado == 'en_configuracion'}"><span class="badge bg-info text-dark">En configuración</span></c:when>
                                <c:when test="${p.estado == 'historico'}"><span class="badge bg-secondary">Histórico</span></c:when>
                                <c:otherwise><span class="badge bg-danger">Inactivo</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td class="text-center">
                            <c:choose>
                                <c:when test="${(p.estado == 'disponible' || p.estado == 'sin_vacantes') && p.tieneOfertaCompleta}">
                                    <span class="badge bg-success-subtle text-success border border-success-subtle">Habilitado</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-light text-muted border" title="Requiere estado disponible/sin_vacantes, >=1 curso activo y >=1 turno activo">No visible</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="text-end text-nowrap">
                            <button type="button" class="btn btn-accion btn-accion-primary" title="Editar programa"
                                    onclick="abrirModalEditarPrograma(
                                        '${p.idPrograma}',
                                        '${fn:escapeXml(p.codigo)}',
                                        '${fn:escapeXml(p.nombre)}',
                                        '${fn:escapeXml(p.descripcion)}',
                                        '${p.duracionHoras}',
                                        '${fn:escapeXml(p.duracionTexto)}',
                                        '${fn:escapeXml(p.requisitos)}',
                                        '${p.costoMatricula}',
                                        '${fn:escapeXml(p.estado)}'
                                    )">
                                <i class="fa-solid fa-pen-to-square"></i>
                            </button>
                            <form method="post" action="${ctx}/programas" class="d-inline">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                                <input type="hidden" name="accion" value="cambiar_estado">
                                <input type="hidden" name="idPrograma" value="${p.idPrograma}">
                                <select name="nuevoEstado" class="form-select form-select-sm d-inline-block w-auto"
                                        onchange="if(confirm('¿Cambiar estado del programa?')) this.form.submit(); else this.value='${p.estado}';">
                                    <option value="disponible" ${p.estado == 'disponible' ? 'selected' : ''}>Disponible</option>
                                    <option value="en_configuracion" ${p.estado == 'en_configuracion' ? 'selected' : ''}>En configuración</option>
                                    <option value="historico" ${p.estado == 'historico' ? 'selected' : ''}>Histórico</option>
                                    <option value="sin_vacantes" ${p.estado == 'sin_vacantes' ? 'selected' : ''}>Sin vacantes</option>
                                    <option value="inactivo" ${p.estado == 'inactivo' ? 'selected' : ''}>Inactivo</option>
                                </select>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%-- Modal Crear / Editar Programa --%>
<div class="modal fade" id="modalPrograma" tabindex="-1" aria-labelledby="modalProgramaLabel" aria-hidden="true">
    <div class="modal-dialog modal-lg">
        <div class="modal-content">
            <div class="modal-header" style="background:#8B1419;">
                <h5 class="modal-title text-white fw-bold" id="modalProgramaLabel">
                    <i class="fa-solid fa-layer-group me-2"></i>
                    <span id="modalProgramaTitulo">Nuevo Programa</span>
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <form method="post" action="${ctx}/programas" autocomplete="off">
                <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="accion" value="guardar">
                <input type="hidden" name="idPrograma" id="progId" value="0">
                <div class="modal-body p-4">
                    <div class="row g-3">
                        <div class="col-12 col-md-4">
                            <label class="form-label fw-semibold" for="progCodigo">Código oficial *</label>
                            <input type="text" name="codigo" id="progCodigo" class="form-control text-uppercase" maxlength="20" required>
                        </div>
                        <div class="col-12 col-md-8">
                            <label class="form-label fw-semibold" for="progNombre">Nombre institucional *</label>
                            <input type="text" name="nombre" id="progNombre" class="form-control" maxlength="150" required>
                        </div>
                        <div class="col-12">
                            <label class="form-label fw-semibold" for="progDescripcion">Descripción oficial *</label>
                            <textarea name="descripcion" id="progDescripcion" class="form-control" rows="2" required></textarea>
                        </div>
                        <div class="col-6 col-md-4">
                            <label class="form-label fw-semibold" for="progHoras">Duración (horas) *</label>
                            <input type="number" name="duracionHoras" id="progHoras" class="form-control" min="1" required>
                        </div>
                        <div class="col-6 col-md-4">
                            <label class="form-label fw-semibold" for="progDuracionTexto">Duración (texto) *</label>
                            <input type="text" name="duracionTexto" id="progDuracionTexto" class="form-control" maxlength="100" required>
                        </div>
                        <div class="col-12 col-md-4">
                            <label class="form-label fw-semibold" for="progCosto">Costo matrícula (S/) *</label>
                            <input type="number" step="0.01" min="0" name="costoMatricula" id="progCosto" class="form-control" required>
                        </div>
                        <div class="col-12 col-md-8">
                            <label class="form-label fw-semibold" for="progRequisitos">Requisitos oficiales *</label>
                            <input type="text" name="requisitos" id="progRequisitos" class="form-control" required>
                        </div>
                        <div class="col-12 col-md-4">
                            <label class="form-label fw-semibold" for="progEstado">Estado *</label>
                            <select name="estado" id="progEstado" class="form-select" required>
                                <option value="en_configuracion">En configuración</option>
                                <option value="disponible">Disponible</option>
                                <option value="sin_vacantes">Sin vacantes</option>
                                <option value="historico">Histórico</option>
                                <option value="inactivo">Inactivo</option>
                            </select>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button type="submit" class="btn btn-primary">
                        <i class="fa-solid fa-floppy-disk me-1"></i>Guardar Programa
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

</div>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>
<script>
(function () {
    "use strict";
    function inicializarTablaProgramas() {
        var tabla = document.getElementById("tablaProgramas");
        if (tabla && typeof $ !== "undefined" && typeof $.fn.DataTable !== "undefined") {
            $(tabla).DataTable({
                language: window.datatables_es_config || {},
                pageLength: 25,
                order: [[1, "asc"]],
                columnDefs: [{ orderable: false, targets: [-1] }]
            });
        }
    }
    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", inicializarTablaProgramas);
    } else {
        inicializarTablaProgramas();
    }

    window.abrirModalNuevoPrograma = function () {
        document.getElementById("modalProgramaTitulo").textContent = "Nuevo Programa";
        document.getElementById("progId").value = "0";
        document.getElementById("progCodigo").value = "";
        document.getElementById("progNombre").value = "";
        document.getElementById("progDescripcion").value = "";
        document.getElementById("progHoras").value = "";
        document.getElementById("progDuracionTexto").value = "";
        document.getElementById("progRequisitos").value = "";
        document.getElementById("progCosto").value = "";
        document.getElementById("progEstado").value = "en_configuracion";
    };

    window.abrirModalEditarPrograma = function (id, codigo, nombre, desc, horas, durTexto, req, costo, estado) {
        document.getElementById("modalProgramaTitulo").textContent = "Editar Programa";
        document.getElementById("progId").value = id;
        document.getElementById("progCodigo").value = codigo;
        document.getElementById("progNombre").value = nombre;
        document.getElementById("progDescripcion").value = desc;
        document.getElementById("progHoras").value = horas;
        document.getElementById("progDuracionTexto").value = durTexto;
        document.getElementById("progRequisitos").value = req;
        document.getElementById("progCosto").value = costo;
        document.getElementById("progEstado").value = estado;
        new bootstrap.Modal(document.getElementById("modalPrograma")).show();
    };
})();
</script>
