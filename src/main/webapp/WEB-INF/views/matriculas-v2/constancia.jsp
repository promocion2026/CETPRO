<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<c:set var="activo" value="matriculas" />
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<div class="container py-4">
    <div class="card shadow-sm border-0">
        <div class="card-header text-white fw-bold" style="background:#8B1419;">
            Constancia de Matrícula (Nuevo Módulo)
        </div>
        <div class="card-body">
            <c:if test="${not empty sessionScope.flashExito}">
                <div class="alert alert-success">${sessionScope.flashExito}</div>
                <c:remove var="flashExito" scope="session" />
            </c:if>
            <c:if test="${not empty sessionScope.flashError}">
                <div class="alert alert-warning">${sessionScope.flashError}</div>
                <c:remove var="flashError" scope="session" />
            </c:if>

            <c:choose>
                <c:when test="${not empty matricula}">
                    <p><strong>ID Matrícula:</strong> ${matricula.idMatricula}</p>
                    <p><strong>Código Solicitud:</strong> ${matricula.codigoSolicitud}</p>
                    <p><strong>Estudiante:</strong> ${matricula.nombreEstudiante}</p>
                    <p><strong>Estado:</strong> ${matricula.estadoSolicitud}</p>
                </c:when>
                <c:otherwise>
                    <p class="text-muted">No se encontró información de la matrícula solicitada.</p>
                </c:otherwise>
            </c:choose>

            <a href="${ctx}/matricula-v2" class="btn btn-outline-secondary mt-3">Registrar otra matrícula</a>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>
