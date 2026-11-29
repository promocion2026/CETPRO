<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<c:set var="activo" value="dashboard" />
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<style>
    /* ─── ESTILOS ACTUALIZADOS DASHBOARD CETPRO MERCEDES ─── */
    .dashboard-container {
        font-family: 'Poppins', sans-serif;
        color: #2D3748;
    }

    /* Animación de entrada suave (fade-in con ligero movimiento desde abajo) */
    @keyframes fadeInUpDashboard {
        from {
            opacity: 0;
            transform: translateY(18px);
        }
        to {
            opacity: 1;
            transform: translateY(0);
        }
    }

    .anim-fade-in-up {
        animation: fadeInUpDashboard 0.55s cubic-bezier(0.16, 1, 0.3, 1) both;
    }
    .anim-delay-1 { animation-delay: 0.05s; }
    .anim-delay-2 { animation-delay: 0.12s; }
    .anim-delay-3 { animation-delay: 0.19s; }
    .anim-delay-4 { animation-delay: 0.26s; }
    .anim-delay-section { animation-delay: 0.32s; }

    .dashboard-header-title {
        color: #1A202C;
        font-size: 2.15rem;
        font-weight: 800;
        line-height: 1.15;
        margin-bottom: 4px;
        letter-spacing: -0.3px;
    }

    .dashboard-header-sub {
        color: #718096;
        font-size: 0.95rem;
        font-weight: 400;
        margin-bottom: 0;
    }

    .badge-institucional-2025 {
        background-color: #FFFFFF;
        border: 1.5px solid #F0DCDC;
        border-radius: 50px;
        padding: 8px 22px;
        font-weight: 700;
        font-size: 0.85rem;
        color: #8B1A1E;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03);
        display: inline-block;
        white-space: nowrap;
    }



    /* Tarjetas de Estadísticas */
    .dashboard-stat-card {
        background-color: #FFFFFF;
        border-radius: 20px;
        padding: 22px 24px;
        border: 1px solid rgba(226, 232, 240, 0.9);
        border-top: 3px solid transparent;
        box-shadow: 0 4px 18px rgba(0, 0, 0, 0.025);
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        height: 100%;
        transition: transform 0.3s cubic-bezier(0.16, 1, 0.3, 1), 
                    box-shadow 0.3s cubic-bezier(0.16, 1, 0.3, 1), 
                    border-top-color 0.3s ease;
        cursor: default;
    }

    .dashboard-stat-card:hover {
        transform: translateY(-5px);
        box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
        border-top-color: #8B1A1E;
    }

    .stat-card-accent-pink:hover {
        border-top-color: #E29598;
    }

    .stat-card-accent-dark:hover {
        border-top-color: #1E293B;
    }

    .stat-card-top {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 8px;
    }

    .stat-label-text {
        font-size: 0.72rem;
        font-weight: 700;
        color: #64748B;
        letter-spacing: 0.6px;
        text-transform: uppercase;
    }

    .stat-indicator-dot {
        width: 9px;
        height: 9px;
        border-radius: 50%;
        display: inline-block;
    }

    .dot-red { background-color: #8B1A1E; }
    .dot-pink { background-color: #E29598; }
    .dot-dark { background-color: #1E293B; }

    .stat-main-number {
        font-size: 2.15rem;
        font-weight: 800;
        color: #1A1A1A;
        line-height: 1.15;
        margin-bottom: 8px;
        white-space: nowrap;
        font-variant-numeric: tabular-nums;
    }

    .stat-currency-split {
        font-size: 2.05rem;
        line-height: 1.12;
    }

    .stat-trend-wrap {
        display: flex;
        align-items: center;
        gap: 5px;
        font-size: 0.82rem;
        font-weight: 600;
    }

    .trend-positive {
        color: #16A34A;
    }

    .trend-negative {
        color: #DC2626;
    }

    /* Tarjetas de Secciones */
    .dashboard-section-card {
        background-color: #FFFFFF;
        border-radius: 22px;
        padding: 26px 28px;
        border: 1px solid rgba(226, 232, 240, 0.9);
        box-shadow: 0 4px 18px rgba(0, 0, 0, 0.025);
        height: 100%;
    }

    .section-title-mercedes {
        font-size: 1.32rem;
        font-weight: 800;
        color: #7B181E;
        margin-bottom: 0;
    }

    .section-link-all {
        color: #B81419;
        font-weight: 700;
        font-size: 0.90rem;
        text-decoration: none;
        display: inline-flex;
        align-items: center;
        padding: 4px 10px;
        border-radius: 8px;
        transition: transform 0.2s ease, box-shadow 0.2s ease, background-color 0.2s ease;
    }

    .section-link-all:hover {
        transform: scale(1.02);
        box-shadow: 0 4px 12px rgba(184, 20, 25, 0.15);
        background-color: rgba(184, 20, 25, 0.05);
        text-decoration: none;
        color: #8B1A1E;
    }

    /* Tabla de Matrículas Recientes */
    .table-matriculas {
        width: 100%;
        margin-top: 14px;
        border-collapse: separate;
        border-spacing: 0;
    }

    .table-matriculas th {
        font-size: 0.74rem;
        font-weight: 600;
        color: #718096;
        padding: 10px 12px 14px 12px;
        border-bottom: 1.5px solid #EDF2F7;
    }

    .table-matriculas td {
        padding: 14px 12px;
        border-bottom: 1px solid #F1F5F9;
        vertical-align: middle;
    }

    .table-matriculas tbody tr {
        transition: background-color 0.2s ease;
        cursor: pointer;
    }

    .table-matriculas tbody tr:hover {
        background-color: #f8f9fa;
    }

    .table-matriculas tr:last-child td {
        border-bottom: none;
    }

    .avatar-estudiante {
        width: 36px;
        height: 36px;
        border-radius: 50%;
        object-fit: cover;
    }

    .nombre-estudiante {
        font-size: 0.92rem;
        font-weight: 700;
        color: #1E293B;
    }

    .programa-estudiante {
        font-size: 0.86rem;
        color: #64748B;
    }

    .fecha-estudiante {
        font-size: 0.86rem;
        color: #64748B;
        text-align: right;
    }

    /* Badges de Estado */
    .badge-estado-pill {
        font-size: 0.76rem;
        font-weight: 600;
        padding: 4px 14px;
        border-radius: 50px;
        display: inline-block;
        white-space: nowrap;
    }

    .estado-completado {
        background-color: #DCFCE7;
        color: #15803D;
    }

    .estado-pendiente {
        background-color: #FEF3C7;
        color: #B45309;
    }

    .estado-en-proceso {
        background-color: #DBEAFE;
        color: #2563EB;
    }

    /* Lista de Vencimientos */
    .subtitulo-vencimientos {
        font-size: 0.84rem;
        color: #718096;
        margin-top: 3px;
        margin-bottom: 20px;
    }

    .item-vencimiento-card {
        border-radius: 14px;
        padding: 13px 16px;
        margin-bottom: 12px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 12px;
        transition: background-color 0.2s ease, transform 0.2s ease, box-shadow 0.2s ease;
    }

    .item-vencimiento-card:hover {
        transform: translateX(4px);
    }

    /* Primer elemento: destacada en rojo */
    .vencimiento-destacado {
        background-color: #FEF2F2;
        border: 1px solid #FECACA;
    }

    .vencimiento-destacado:hover {
        background-color: #FEE2E2;
    }

    .vencimiento-normal {
        background-color: #FFFFFF;
        border: 1px solid #F1F5F9;
        box-shadow: 0 1px 3px rgba(0, 0, 0, 0.02);
    }

    .vencimiento-normal:hover {
        background-color: #F8FAFC;
        border-color: #E2E8F0;
    }

    .vencimiento-titulo-red {
        font-size: 0.87rem;
        font-weight: 700;
        color: #C0141B;
        line-height: 1.25;
    }

    .vencimiento-titulo-dark {
        font-size: 0.87rem;
        font-weight: 700;
        color: #1F2937;
        line-height: 1.25;
    }

    .vencimiento-sub {
        font-size: 0.76rem;
        color: #718096;
        margin-top: 2px;
    }

    .vencimiento-fecha-red {
        font-size: 0.82rem;
        font-weight: 700;
        color: #C0141B;
        white-space: nowrap;
    }

    .vencimiento-fecha-amber {
        font-size: 0.82rem;
        font-weight: 700;
        color: #B45309;
        white-space: nowrap;
    }
</style>

<div class="dashboard-container">

    <!-- Encabezado Principal del Dashboard -->
    <div class="d-flex justify-content-between align-items-start mb-4 flex-wrap gap-3">
        <div>
            <h1 class="dashboard-header-title">Bienvenido, <c:out value="${sessionScope.usuario.nombres}" /></h1>
            <p class="dashboard-header-sub">Panel de Control General - CETPRO "Nuestra Señora de las Mercedes"</p>
        </div>
        <div class="d-flex align-items-center gap-2 flex-wrap">
            <div class="badge-institucional-2025">
                <c:choose>
                    <c:when test="${not empty periodoVigente}">
                        Período Vigente: <c:out value="${periodoVigente.codigo}" /> (<c:out value="${periodoVigente.nombre}" />)
                    </c:when>
                    <c:otherwise>
                        Sin período académico activo
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <!-- 4 Tarjetas de Estadísticas Principales (100% SQL Server) -->
    <div class="row g-3 mb-4">
        
        <!-- Tarjeta 1: Estudiantes Activos -->
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="dashboard-stat-card anim-fade-in-up anim-delay-1">
                <div>
                    <div class="stat-card-top">
                        <span class="stat-label-text">ESTUDIANTES REGISTRADOS</span>
                        <span class="stat-indicator-dot dot-red"></span>
                    </div>
                    <div class="stat-main-number" data-count-up="${estudiantesActivos}" data-type="int"><c:out value="${estudiantesActivos}" /></div>
                </div>
                <div class="stat-trend-wrap trend-positive">
                    <i class="fa-solid fa-users me-1"></i> En base de datos institucional
                </div>
            </div>
        </div>

        <!-- Tarjeta 2: Matrículas -->
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="dashboard-stat-card anim-fade-in-up anim-delay-2">
                <div>
                    <div class="stat-card-top">
                        <span class="stat-label-text">MATRÍCULAS REGISTRADAS</span>
                        <span class="stat-indicator-dot dot-red"></span>
                    </div>
                    <div class="stat-main-number" data-count-up="${totalMatriculas}" data-type="int"><c:out value="${totalMatriculas}" /></div>
                </div>
                <div class="stat-trend-wrap">
                    <i class="fa-solid fa-clock me-1"></i> <c:out value="${matriculasPendientes}" /> pendientes &bull; <c:out value="${matriculasActivas}" /> activas
                </div>
            </div>
        </div>

        <!-- Tarjeta 3: Ingresos Confirmados -->
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="dashboard-stat-card stat-card-accent-pink anim-fade-in-up anim-delay-3">
                <div>
                    <div class="stat-card-top">
                        <span class="stat-label-text">INGRESOS CONFIRMADOS</span>
                        <span class="stat-indicator-dot dot-pink"></span>
                    </div>
                    <div class="stat-main-number" data-count-up="${totalIngresos}" data-type="currency" data-prefix="S/ " data-decimals="2"><c:out value="${totalIngresosTexto}" /></div>
                </div>
                <div class="stat-trend-wrap trend-positive">
                    <i class="fa-solid fa-receipt me-1"></i> <c:out value="${totalPagos}" /> pagos en sistema
                </div>
            </div>
        </div>

        <!-- Tarjeta 4: Oferta Académica -->
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="dashboard-stat-card stat-card-accent-dark anim-fade-in-up anim-delay-4">
                <div>
                    <div class="stat-card-top">
                        <span class="stat-label-text">PROGRAMAS CON OFERTA</span>
                        <span class="stat-indicator-dot dot-dark"></span>
                    </div>
                    <div class="stat-main-number" data-count-up="${programasVigentes}" data-type="int"><c:out value="${programasVigentes}" /></div>
                </div>
                <div class="stat-trend-wrap">
                    <i class="fa-solid fa-book me-1"></i> <c:out value="${totalCursos}" /> cursos &bull; <c:out value="${totalDocentes}" /> docentes
                </div>
            </div>
        </div>

    </div>

    <!-- Sección Inferior: Matrículas Recientes y Períodos Configurados -->
    <div class="row g-3">
        
        <!-- Columna Izquierda: Matrículas Recientes -->
        <div class="col-12 col-xl-8">
            <div class="dashboard-section-card anim-fade-in-up anim-delay-section">
                <div class="d-flex align-items-center justify-content-between mb-2">
                    <h2 class="section-title-mercedes">Matrículas Recientes</h2>
                    <a href="${ctx}/matricula" class="section-link-all">Ver todas &rarr;</a>
                </div>

                <div class="table-responsive">
                    <table class="table-matriculas">
                        <thead>
                            <tr>
                                <th>Estudiante</th>
                                <th>Programa Técnico</th>
                                <th>Estado</th>
                                <th style="text-align: right;">Período</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="m" items="${matriculasRecientes}">
                                <tr onclick="window.location.href='${ctx}/matricula?accion=constancia&id=${m.idMatricula}';" title="Ver constancia de matrícula">
                                    <td>
                                        <div class="d-flex align-items-center gap-2">
                                            <img src="${ctx}/assets/images/users/${m.avatar}" alt="${m.nombreEstudiante}" class="avatar-estudiante" onerror="this.src='${ctx}/assets/images/users/admin_avatar.svg';">
                                            <span class="nombre-estudiante"><c:out value="${m.nombreEstudiante}" /></span>
                                        </div>
                                    </td>
                                    <td>
                                        <span class="programa-estudiante"><c:out value="${m.nombrePrograma}" /></span>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${m.estadoSolicitud == 'Activa' || m.estadoSolicitud == 'Matriculada' || m.estadoSolicitud == 'Completada'}">
                                                <span class="badge-estado-pill estado-completado"><c:out value="${m.estadoSolicitud}" /></span>
                                            </c:when>
                                            <c:when test="${m.estadoSolicitud == 'Pendiente'}">
                                                <span class="badge-estado-pill estado-pendiente">Pendiente</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge-estado-pill estado-en-proceso"><c:out value="${m.estadoSolicitud}" /></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="fecha-estudiante"><c:out value="${m.nombrePeriodo}" /></td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty matriculasRecientes}">
                                <tr>
                                    <td colspan="4" class="text-center text-muted py-4">No hay matrículas registradas en la base de datos.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Columna Derecha: Períodos Académicos Configurados -->
        <div class="col-12 col-xl-4">
            <div class="dashboard-section-card anim-fade-in-up anim-delay-section">
                <h2 class="section-title-mercedes">Períodos Académicos</h2>
                <p class="subtitulo-vencimientos">Fechas configuradas en el sistema</p>

                <c:forEach var="per" items="${periodos}">
                    <div class="item-vencimiento-card ${per.estado ? 'vencimiento-destacado' : 'vencimiento-normal'}">
                        <div>
                            <div class="${per.estado ? 'vencimiento-titulo-red' : 'vencimiento-titulo-dark'}">
                                <c:out value="${per.codigo}" /> &mdash; <c:out value="${per.nombre}" />
                            </div>
                            <div class="vencimiento-sub">${per.estado ? 'Período Activo' : 'Período Cerrado'}</div>
                        </div>
                        <div>
                            <span class="${per.estado ? 'vencimiento-fecha-red' : 'vencimiento-fecha-amber'}">
                                <c:out value="${per.fechaFin}" />
                            </span>
                        </div>
                    </div>
                </c:forEach>
                <c:if test="${empty periodos}">
                    <p class="text-muted small">No hay períodos académicos configurados.</p>
                </c:if>

            </div>
        </div>

    </div>

</div>

<script>
    (function () {
        function startCountUp() {
            var elements = document.querySelectorAll("[data-count-up]");
            if (!elements.length) return;

            var duration = 1200; // 1.2 segundos para animación fluida

            elements.forEach(function (el) {
                var target = parseFloat(el.getAttribute("data-count-up"));
                if (isNaN(target)) return;

                var type = el.getAttribute("data-type") || "int";
                var prefix = el.getAttribute("data-prefix") || "";
                var suffix = el.getAttribute("data-suffix") || "";
                var decimals = parseInt(el.getAttribute("data-decimals") || "0", 10);
                var startTime = performance.now();

                function formatValue(val, isFinal) {
                    if (isFinal) {
                        val = target;
                    }
                    if (type === "currency") {
                        return prefix + val.toLocaleString("en-US", {
                            minimumFractionDigits: decimals,
                            maximumFractionDigits: decimals
                        }) + suffix;
                    } else if (type === "percent") {
                        return prefix + Math.round(val).toString() + suffix;
                    } else {
                        return prefix + Math.round(val).toLocaleString("en-US") + suffix;
                    }
                }

                function step(currentTime) {
                    var elapsed = currentTime - startTime;
                    var progress = Math.min(elapsed / duration, 1);
                    // Curva cúbica suave (easeOutCubic)
                    var ease = 1 - Math.pow(1 - progress, 3);
                    var current = target * ease;

                    el.textContent = formatValue(current, progress === 1);

                    if (progress < 1) {
                        requestAnimationFrame(step);
                    }
                }

                requestAnimationFrame(step);
            });
        }

        if (document.readyState === "loading") {
            document.addEventListener("DOMContentLoaded", startCountUp);
        } else {
            startCountUp();
        }
    })();
</script>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>
