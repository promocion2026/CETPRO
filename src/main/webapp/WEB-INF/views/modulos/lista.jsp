<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="titulo" value="Módulos Formativos" scope="request"/>
<c:set var="activo" value="modulos" scope="request"/>
<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<div class="page-content">

    <%-- Encabezado --%>
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
            <h4 class="fw-bold mb-1">
                <i class="fa-solid fa-cubes text-danger me-2"></i>Módulos Formativos
            </h4>
            <p class="text-muted small mb-0">
                Organización de módulos terminales por programa de estudios y ciclo formativo según el plan del CETPRO.
            </p>
        </div>
        <c:if test="${sessionScope.usuario.administrador}">
            <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#modalModulo"
                    onclick="abrirModalNuevoModulo()">
                <i class="fa-solid fa-plus me-1"></i>Nuevo Módulo
            </button>
        </c:if>
    </div>

    <%-- Filtros por Programa y Ciclo --%>
    <div class="card border-0 shadow-sm mb-4">
        <div class="card-body">
            <form method="get" action="${ctx}/modulos" id="formFiltros" class="row g-3 align-items-end">
                <div class="col-12 col-md-5">
                    <label class="form-label fw-semibold small" for="filtroPrograma">
                        <i class="fa-solid fa-graduation-cap me-1 text-danger"></i>Programa de Estudios
                    </label>
                    <select name="idPrograma" id="filtroPrograma" class="form-select" onchange="this.form.submit()">
                        <c:forEach var="p" items="${programas}">
                            <option value="${p.idPrograma}" ${selPrograma == p.idPrograma ? 'selected' : ''}>
                                <c:out value="${p.nombre}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-12 col-md-4">
                    <label class="form-label fw-semibold small" for="filtroCiclo">
                        <i class="fa-solid fa-layer-group me-1 text-primary"></i>Ciclo Académico
                    </label>
                    <select name="ciclo" id="filtroCiclo" class="form-select" onchange="this.form.submit()">
                        <option value="" ${empty selCiclo ? 'selected' : ''}>Todos los ciclos</option>
                        <option value="Auxiliar Técnico" ${selCiclo == 'Auxiliar Técnico' ? 'selected' : ''}>Auxiliar Técnico</option>
                        <option value="Técnico" ${selCiclo == 'Técnico' ? 'selected' : ''}>Técnico</option>
                        <option value="Ambos" ${selCiclo == 'Ambos' ? 'selected' : ''}>Ambos ciclos</option>
                    </select>
                </div>
                <div class="col-12 col-md-3">
                    <label class="form-label fw-semibold small" for="filtroBuscar">Buscar</label>
                    <div class="input-group">
                        <input type="text" name="q" id="filtroBuscar" class="form-control"
                               value="${fn:escapeXml(buscar)}" placeholder="Código o nombre...">
                        <button type="submit" class="btn btn-outline-primary">
                            <i class="fa-solid fa-magnifying-glass"></i>
                        </button>
                    </div>
                </div>
            </form>
        </div>
    </div>

    <%-- Tabla de Módulos Formativos --%>
    <div class="card border-0 shadow-sm">
        <div class="card-body table-responsive">
            <c:choose>
                <c:when test="${empty modulos}">
                    <div class="text-center py-5">
                        <div class="mb-3">
                            <i class="fa-solid fa-folder-open text-muted" style="font-size: 3rem;"></i>
                        </div>
                        <h5 class="fw-semibold text-secondary">Sin módulos formativos registrados</h5>
                        <p class="text-muted small mb-3">
                            Este programa de estudios aún no tiene módulos formativos registrados en este ciclo.<br>
                            Los módulos se crearán a medida que se cargue la oferta oficial aprobada del CETPRO.
                        </p>
                        <c:if test="${sessionScope.usuario.administrador}">
                            <button type="button" class="btn btn-sm btn-outline-primary" data-bs-toggle="modal" data-bs-target="#modalModulo"
                                    onclick="abrirModalNuevoModulo()">
                                <i class="fa-solid fa-plus me-1"></i>Registrar primer módulo
                            </button>
                        </c:if>
                    </div>
                </c:when>
                <c:otherwise>
                    <table id="tablaModulos" class="table table-hover align-middle w-100">
                        <thead class="table-light">
                        <tr>
                            <th class="text-center" style="width: 60px;">Orden</th>
                            <th style="width: 130px;">Código</th>
                            <th>Módulo Formativo</th>
                            <th>Ciclo</th>
                            <th class="text-center">Horas</th>
                            <th class="text-center">Créditos</th>
                            <th class="text-center">Estado</th>
                            <c:if test="${sessionScope.usuario.administrador}">
                                <th class="text-end" style="width: 110px;">Acción</th>
                            </c:if>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="m" items="${modulos}">
                            <tr>
                                <td class="text-center">
                                    <span class="badge bg-secondary-subtle text-dark border fw-bold">M${m.numeroOrden}</span>
                                </td>
                                <td>
                                    <span class="badge bg-light text-dark border fw-semibold"><c:out value="${m.codigo}"/></span>
                                </td>
                                <td>
                                    <div class="fw-semibold text-dark"><c:out value="${m.nombre}"/></div>
                                    <div class="text-muted small"><c:out value="${m.nombrePrograma}"/></div>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${m.ciclo == 'Auxiliar Técnico'}">
                                            <span class="badge badge-warning text-dark"><i class="fa-solid fa-certificate me-1"></i>Auxiliar Técnico</span>
                                        </c:when>
                                        <c:when test="${m.ciclo == 'Técnico'}">
                                            <span class="badge badge-info text-dark"><i class="fa-solid fa-award me-1"></i>Técnico</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary"><i class="fa-solid fa-layer-group me-1"></i>Ambos ciclos</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-center">
                                    <c:choose>
                                        <c:when test="${not empty m.horasTotales}">${m.horasTotales} hrs</c:when>
                                        <c:otherwise><span class="text-muted small">—</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-center">
                                    <c:choose>
                                        <c:when test="${not empty m.creditosTotales}">${m.creditosTotales} cr.</c:when>
                                        <c:otherwise><span class="text-muted small">—</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-center">
                                    <c:choose>
                                        <c:when test="${m.estado}"><span class="badge badge-success">Activo</span></c:when>
                                        <c:otherwise><span class="badge badge-danger">Inactivo</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <c:if test="${sessionScope.usuario.administrador}">
                                    <td class="text-end text-nowrap">
                                        <button type="button" class="btn btn-accion btn-accion-primary" title="Editar módulo"
                                                onclick="abrirModalEditarModulo(
                                                    '${m.idModuloFormativo}',
                                                    '${m.idPrograma}',
                                                    '${fn:escapeXml(m.ciclo)}',
                                                    '${fn:escapeXml(m.codigo)}',
                                                    '${fn:escapeXml(m.nombre)}',
                                                    '${m.numeroOrden}',
                                                    '${m.horasTotales != null ? m.horasTotales : ''}',
                                                    '${m.creditosTotales != null ? m.creditosTotales : ''}',
                                                    '${m.estado}'
                                                )">
                                            <i class="fa-solid fa-pen-to-square"></i>
                                        </button>
                                        <form method="post" action="${ctx}/modulos" class="d-inline">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                                            <input type="hidden" name="accion" value="cambiar_estado">
                                            <input type="hidden" name="idModuloFormativo" value="${m.idModuloFormativo}">
                                            <input type="hidden" name="nuevoEstado" value="${m.estado ? '0' : '1'}">
                                            <input type="hidden" name="idPrograma" value="${selPrograma}">
                                            <input type="hidden" name="ciclo" value="${selCiclo}">
                                            <button type="submit" class="btn btn-accion ${m.estado ? 'btn-accion-danger' : 'btn-accion-success'}"
                                                    title="${m.estado ? 'Desactivar módulo' : 'Activar módulo'}"
                                                    onclick="return confirm('¿Desea ${m.estado ? 'desactivar' : 'activar'} el módulo «${fn:escapeXml(m.nombre)}»?');">
                                                <i class="fa-solid ${m.estado ? 'fa-ban' : 'fa-check'}"></i>
                                            </button>
                                        </form>
                                    </td>
                                </c:if>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<%-- Modal: Crear / Editar Módulo Formativo --%>
<c:if test="${sessionScope.usuario.administrador}">
<div class="modal fade" id="modalModulo" tabindex="-1" aria-labelledby="modalModuloLabel" aria-hidden="true">
    <div class="modal-dialog modal-lg">
        <div class="modal-content">
            <div class="modal-header" style="background:#8B1419;">
                <h5 class="modal-title text-white fw-bold" id="modalModuloLabel">
                    <i class="fa-solid fa-cubes me-2"></i>
                    <span id="modalModuloTitulo">Nuevo Módulo Formativo</span>
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <form method="post" action="${ctx}/modulos" autocomplete="off">
                <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="accion" value="guardar">
                <input type="hidden" name="idModuloFormativo" id="hiddenIdModulo" value="0">
                <div class="modal-body p-4">
                    <div class="row g-3">
                        <%-- Programa --%>
                        <div class="col-12 col-md-8">
                            <label class="form-label fw-semibold" for="modalProg">
                                Programa de Estudios <span class="text-danger">*</span>
                            </label>
                            <select name="idPrograma" id="modalProg" class="form-select" required>
                                <c:forEach var="p" items="${programas}">
                                    <option value="${p.idPrograma}" ${selPrograma == p.idPrograma ? 'selected' : ''}>
                                        <c:out value="${p.nombre}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <%-- Ciclo --%>
                        <div class="col-12 col-md-4">
                            <label class="form-label fw-semibold" for="modalCiclo">
                                Ciclo Académico <span class="text-danger">*</span>
                            </label>
                            <select name="ciclo" id="modalCiclo" class="form-select" required>
                                <option value="Auxiliar Técnico">Auxiliar Técnico</option>
                                <option value="Técnico">Técnico</option>
                                <option value="Ambos">Ambos ciclos</option>
                            </select>
                        </div>

                        <%-- Código --%>
                        <div class="col-12 col-md-4">
                            <label class="form-label fw-semibold" for="modalCod">
                                Código Oficial <span class="text-danger">*</span>
                            </label>
                            <input type="text" name="codigo" id="modalCod" class="form-control text-uppercase"
                                   maxlength="20" placeholder="Ej: PAN-MF01" required>
                            <div class="form-text">Único dentro del programa y ciclo.</div>
                        </div>

                        <%-- N° de Orden --%>
                        <div class="col-6 col-md-4">
                            <label class="form-label fw-semibold" for="modalOrden">N° de Orden</label>
                            <input type="number" name="numeroOrden" id="modalOrden" class="form-control"
                                   min="1" max="20" value="1" required>
                            <div class="form-text">Posición en el plan (1 = Módulo I).</div>
                        </div>

                        <%-- Horas Totales --%>
                        <div class="col-6 col-md-2">
                            <label class="form-label fw-semibold" for="modalHoras">Horas Totales</label>
                            <input type="number" name="horasTotales" id="modalHoras" class="form-control"
                                   min="0" placeholder="Ej: 300">
                        </div>

                        <%-- Créditos Totales --%>
                        <div class="col-6 col-md-2">
                            <label class="form-label fw-semibold" for="modalCreditos">Créditos</label>
                            <input type="number" name="creditosTotales" id="modalCreditos" class="form-control"
                                   min="0" placeholder="Ej: 12">
                        </div>

                        <%-- Nombre Oficial del Módulo --%>
                        <div class="col-12">
                            <label class="form-label fw-semibold" for="modalNom">
                                Nombre del Módulo Formativo <span class="text-danger">*</span>
                            </label>
                            <input type="text" name="nombre" id="modalNom" class="form-control"
                                   maxlength="150" placeholder="Ej: Elaboración de Productos de Panadería" required>
                        </div>

                        <%-- Estado --%>
                        <div class="col-12" id="filaEstadoModulo" style="display:none;">
                            <div class="form-check form-switch">
                                <input class="form-check-input" type="checkbox" name="estado" id="modalEstadoModulo" value="1" checked>
                                <label class="form-check-label fw-semibold" for="modalEstadoModulo">Módulo activo</label>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button type="submit" class="btn btn-primary">
                        <i class="fa-solid fa-floppy-disk me-1"></i>Guardar Módulo
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
</c:if>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>
<script>
(function () {
    "use strict";
    function inicializarTablaModulos() {
        var tabla = document.getElementById("tablaModulos");
        if (tabla && typeof $ !== "undefined" && typeof $.fn.DataTable !== "undefined") {
            $(tabla).DataTable({
                language: window.datatables_es_config || {},
                pageLength: 25,
                order: [[0, "asc"], [1, "asc"]],
                columnDefs: [{ orderable: false, targets: [-1] }]
            });
        }
    }
    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", inicializarTablaModulos);
    } else {
        inicializarTablaModulos();
    }

    window.abrirModalNuevoModulo = function () {
        document.getElementById("modalModuloTitulo").textContent = "Nuevo Módulo Formativo";
        document.getElementById("hiddenIdModulo").value = "0";
        document.getElementById("modalCod").value = "";
        document.getElementById("modalNom").value = "";
        document.getElementById("modalOrden").value = "1";
        document.getElementById("modalHoras").value = "";
        document.getElementById("modalCreditos").value = "";
        document.getElementById("modalProg").value = "${selPrograma}";
        document.getElementById("modalCiclo").value = "${not empty selCiclo ? selCiclo : 'Auxiliar Técnico'}";
        document.getElementById("filaEstadoModulo").style.display = "none";
    };

    window.abrirModalEditarModulo = function (id, idPrograma, ciclo, codigo, nombre, orden, horas, creditos, estado) {
        document.getElementById("modalModuloTitulo").textContent = "Editar Módulo Formativo";
        document.getElementById("hiddenIdModulo").value = id;
        document.getElementById("modalProg").value = idPrograma;
        document.getElementById("modalCiclo").value = ciclo;
        document.getElementById("modalCod").value = codigo;
        document.getElementById("modalNom").value = nombre;
        document.getElementById("modalOrden").value = orden;
        document.getElementById("modalHoras").value = horas;
        document.getElementById("modalCreditos").value = creditos;
        document.getElementById("filaEstadoModulo").style.display = "";
        document.getElementById("modalEstadoModulo").checked = (estado === "true");
        new bootstrap.Modal(document.getElementById("modalModulo")).show();
    };
})();
</script>
