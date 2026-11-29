<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<c:set var="activo" value="reportes" />
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<div class="reportes-page-container">

    <!-- ─── ENCABEZADO INSTITUCIONAL ─── -->
    <div class="reportes-header">
        <div>
            <h1 class="reportes-title">Reportes y Estadísticas</h1>
            <p class="reportes-subtitle">Análisis de matrículas y rendimiento institucional - 'Nuestra Señora de las Mercedes'</p>
        </div>
        <div class="reportes-actions-top">
            <!-- Selector de Año Académico dinámico -->
            <div class="dropdown">
                <button class="btn-ano-academico dropdown-toggle" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                    <i class="fa-regular fa-calendar text-danger"></i> Año: <c:out value="${anioAcademico}" />
                </button>
                <ul class="dropdown-menu shadow-sm border-0 rounded-3">
                    <li><a class="dropdown-item py-2" href="${ctx}/reportes">Todos los años</a></li>
                    <c:forEach var="a" items="${aniosDisponibles}">
                        <li><a class="dropdown-item py-2" href="${ctx}/reportes?anio=${a}">Año Académico: ${a}</a></li>
                    </c:forEach>
                </ul>
            </div>

            <!-- Selector de Período -->
            <div class="dropdown">
                <button class="btn-ano-academico dropdown-toggle" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                    <i class="fa-solid fa-clock text-primary"></i> Período
                </button>
                <ul class="dropdown-menu shadow-sm border-0 rounded-3">
                    <li><a class="dropdown-item py-2" href="${ctx}/reportes">Todos los períodos</a></li>
                    <c:forEach var="per" items="${periodosDisponibles}">
                        <li><a class="dropdown-item py-2" href="${ctx}/reportes?idPeriodo=${per.idPeriodo}"><c:out value="${per.codigo}" /> — <c:out value="${per.nombre}" /></a></li>
                    </c:forEach>
                </ul>
            </div>

            <a href="${ctx}/reportes?accion=exportar${anioAcademico != 'Todos' ? '&anio='.concat(anioAcademico) : ''}${idPeriodoSeleccionado > 0 ? '&idPeriodo='.concat(idPeriodoSeleccionado) : ''}"
               class="btn btn-outline-success" style="border-radius:10px;font-weight:600;">
                <i class="fa-solid fa-file-excel"></i> Exportar CSV
            </a>

            <!-- Botón Exportar PDF -->
            <button type="button" class="btn-exportar-pdf" onclick="window.print()">
                <i class="fa-solid fa-file-pdf"></i> Exportar PDF
            </button>
        </div>
    </div>

    <!-- Resumen Numérico Real -->
    <div class="row g-3 mb-4">
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm p-3" style="border-radius:12px;">
                <div class="small text-muted fw-semibold">Matrículas Filtradas</div>
                <div class="h4 fw-bold mb-0"><c:out value="${totalMatriculasReporte}" /></div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm p-3" style="border-radius:12px;">
                <div class="small text-muted fw-semibold">Primera Matrícula</div>
                <div class="h4 fw-bold text-primary mb-0"><c:out value="${primerasMatriculasReporte}" /></div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm p-3" style="border-radius:12px;">
                <div class="small text-muted fw-semibold">Ratificaciones</div>
                <div class="h4 fw-bold text-success mb-0"><c:out value="${ratificacionesReporte}" /></div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm p-3" style="border-radius:12px;">
                <div class="small text-muted fw-semibold">Ingresos Confirmados</div>
                <div class="h4 fw-bold text-danger mb-0"><c:out value="${totalIngresosReporte}" /></div>
            </div>
        </div>
    </div>

    <!-- ─── 3 TARJETAS DE GRÁFICOS ANALÍTICOS ─── -->
    <div class="row g-4 mb-4">
        
        <!-- Gráfico 1: Matrículas por Programa -->
        <div class="col-12 col-lg-4">
            <div class="analytics-chart-card">
                <div class="chart-card-header">
                    <h3 class="chart-card-title">Matrículas por Programa</h3>
                </div>
                <div class="bars-chart-wrapper">
                    <c:forEach var="b" items="${barras}">
                        <div class="bar-col-item">
                            <span class="bar-value-label"><c:out value="${b.valor}" /></span>
                            <div class="bar-pill-fill" style="height: ${b.porcentajeAltura}%;"></div>
                            <span class="bar-bottom-label"><c:out value="${b.etiqueta}" /></span>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>

        <!-- Gráfico 2: Tendencia de Inscripciones -->
        <div class="col-12 col-lg-4">
            <div class="analytics-chart-card">
                <div class="chart-card-header">
                    <h3 class="chart-card-title">Tendencia de Inscripciones</h3>
                    <span class="chart-card-sub">últimos 12 meses</span>
                </div>
                <div class="trend-chart-wrapper">
                    <div class="trend-svg-container">
                        <svg viewBox="0 0 320 120" preserveAspectRatio="none" style="width: 100%; height: 100%;">
                            <defs>
                                <linearGradient id="gradienteTendencia" x1="0%" y1="0%" x2="0%" y2="100%">
                                    <stop offset="0%" stop-color="#8B1419" stop-opacity="0.16" />
                                    <stop offset="100%" stop-color="#8B1419" stop-opacity="0.0" />
                                </linearGradient>
                            </defs>
                            <!-- Área suave sombreada -->
                            <path d="M 10,95 Q 40,88 70,82 T 130,76 T 190,52 T 250,30 L 310,14 L 310,110 L 10,110 Z" fill="url(#gradienteTendencia)" />
                            <!-- Línea de curva en rojo institucional -->
                            <path d="M 10,95 Q 40,88 70,82 T 130,76 T 190,52 T 250,30 L 310,14" fill="none" stroke="#8B1419" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round" />
                            <!-- Punto final destacado -->
                            <circle cx="310" cy="14" r="3.5" fill="#8B1419" />
                        </svg>
                    </div>
                    <div class="trend-xaxis-labels">
                        <span>Ene</span>
                        <span>Jun</span>
                        <span>Dic</span>
                    </div>
                </div>
            </div>
        </div>

        <!-- Gráfico 3: Distribución por Estado -->
        <div class="col-12 col-lg-4">
            <div class="analytics-chart-card">
                <div class="chart-card-header">
                    <h3 class="chart-card-title">Distribución por Estado</h3>
                </div>
                <div class="donut-chart-wrapper">
                    <div class="donut-visual-container">
                        <!-- SVG Donut Chart con cálculo exacto de circunferencias (radio 44 -> perímetro ~276.46) -->
                        <svg viewBox="0 0 100 100" style="width: 100%; height: 100%; transform: rotate(-90deg);">
                            <!-- Fondo base del anillo -->
                            <circle cx="50" cy="50" r="40" fill="transparent" stroke="#E2E8F0" stroke-width="13" />
                            <!-- Segmento Verde: Activo (68%) -> 171.5 -->
                            <circle cx="50" cy="50" r="40" fill="transparent" stroke="#16A34A" stroke-width="13"
                                    stroke-dasharray="171.5 251.3" stroke-dashoffset="0" />
                            <!-- Segmento Azul: Graduado (25%) -> 62.8 -->
                            <circle cx="50" cy="50" r="40" fill="transparent" stroke="#2563EB" stroke-width="13"
                                    stroke-dasharray="62.8 251.3" stroke-dashoffset="-171.5" />
                            <!-- Segmento Rojo: Inactivo (8%) -> 20.1 -->
                            <circle cx="50" cy="50" r="40" fill="transparent" stroke="#8B1419" stroke-width="13"
                                    stroke-dasharray="20.1 251.3" stroke-dashoffset="-234.3" />
                        </svg>
                        <div class="donut-center-text">
                            <span class="donut-center-total">Total</span>
                            <span class="donut-center-number"><c:out value="${totalEstudiantesEstado}" /></span>
                        </div>
                    </div>

                    <!-- Leyenda del gráfico -->
                    <div class="donut-legend-list">
                        <div class="donut-legend-item">
                            <span class="donut-legend-dot dot-legend-green"></span>
                            <span>Activo (${porcentajeActivo}%)</span>
                        </div>
                        <div class="donut-legend-item">
                            <span class="donut-legend-dot dot-legend-red"></span>
                            <span>Inactivo (${porcentajeInactivo}%)</span>
                        </div>
                        <div class="donut-legend-item">
                            <span class="donut-legend-dot dot-legend-blue"></span>
                            <span>Graduado (${porcentajeGraduado}%)</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>

    </div>

    <!-- ─── TABLA INFERIOR: RESUMEN POR PROGRAMA TÉCNICO ─── -->
    <div class="resumen-programas-card">
        <div class="resumen-card-header">
            <h2 class="resumen-title">Resumen por Programa Técnico</h2>
            <span class="badge-datos-consolidados">Datos consolidados</span>
        </div>

        <div class="table-responsive">
            <table class="table-resumen-custom">
                <thead>
                    <tr>
                        <th>Programa Técnico</th>
                        <th class="th-num">Matriculados</th>
                        <th class="th-num">Activos</th>
                        <th class="th-num">Graduados</th>
                        <th class="th-num">Tasa Retención</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="r" items="${resumenes}">
                        <tr>
                            <td>
                                <span class="resumen-prog-nombre"><c:out value="${r.programa}" /></span>
                            </td>
                            <td class="resumen-num-cell">
                                <c:out value="${r.matriculados}" />
                            </td>
                            <td class="resumen-num-cell">
                                <c:out value="${r.activos}" />
                            </td>
                            <td class="resumen-num-cell">
                                <c:out value="${r.graduados}" />
                            </td>
                            <td class="resumen-tasa-green">
                                <c:out value="${r.tasaRetencion}" />
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

</div>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>
