<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

            <%@ include file="/WEB-INF/views/layout/head.jspf" %>
                <c:set var="activo" value="matriculas" />
                <%@ include file="/WEB-INF/views/layout/menu.jspf" %>

                    <style>
                        @media print {

                            .sidebar-mercedes,
                            .btn-no-print,
                            .topbar-mercedes,
                            footer {
                                display: none !important;
                            }

                            .main-wrapper-mercedes {
                                margin-left: 0 !important;
                                width: 100% !important;
                                background: #FFFFFF !important;
                                padding: 0 !important;
                            }

                            .constancia-sheet {
                                border: none !important;
                                box-shadow: none !important;
                                width: 100% !important;
                                max-width: 100% !important;
                                padding: 20px !important;
                            }
                        }

                        .constancia-container {
                            padding: 30px 20px;
                            background: #F4F5F8;
                            min-height: calc(100vh - 70px);
                            font-family: 'Poppins', sans-serif;
                        }

                        .constancia-sheet {
                            max-width: 860px;
                            margin: 0 auto;
                            background: #FFFFFF;
                            border-radius: 20px;
                            border: 1px solid #E2E8F0;
                            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.06);
                            padding: 45px 55px;
                            position: relative;
                            color: #1E293B;
                        }

                        .constancia-header {
                            border-bottom: 2.5px solid #8B1419;
                            padding-bottom: 22px;
                            margin-bottom: 25px;
                        }

                        .logo-cetpro-doc {
                            width: 75px;
                            height: 75px;
                            object-fit: contain;
                        }

                        .constancia-title {
                            font-size: 1.55rem;
                            font-weight: 800;
                            color: #8B1419;
                            letter-spacing: -0.3px;
                            margin-bottom: 3px;
                            text-transform: uppercase;
                        }

                        .constancia-sub {
                            font-size: 0.82rem;
                            color: #64748B;
                            margin: 0;
                        }

                        .constancia-code-box {
                            background: #FEF2F2;
                            border: 1.5px solid #FECACA;
                            border-radius: 12px;
                            padding: 10px 18px;
                            text-align: right;
                        }

                        .code-title {
                            font-size: 0.72rem;
                            font-weight: 700;
                            color: #991B1B;
                            text-transform: uppercase;
                        }

                        .code-number {
                            font-size: 1.15rem;
                            font-weight: 800;
                            color: #8B1419;
                            font-family: monospace;
                        }

                        .seccion-doc-title {
                            font-size: 0.86rem;
                            font-weight: 700;
                            color: #8B1419;
                            text-transform: uppercase;
                            letter-spacing: 0.6px;
                            margin-bottom: 12px;
                            display: flex;
                            align-items: center;
                            gap: 8px;
                            border-left: 3px solid #8B1419;
                            padding-left: 10px;
                        }

                        .doc-info-grid {
                            display: grid;
                            grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
                            gap: 14px 20px;
                            background: #F8FAFC;
                            border: 1px solid #E2E8F0;
                            border-radius: 14px;
                            padding: 18px 22px;
                            margin-bottom: 24px;
                        }

                        .doc-info-item label {
                            display: block;
                            font-size: 0.72rem;
                            font-weight: 600;
                            color: #64748B;
                            text-transform: uppercase;
                            margin-bottom: 2px;
                        }

                        .doc-info-item span {
                            font-size: 0.92rem;
                            font-weight: 700;
                            color: #0F172A;
                        }

                        .table-doc-cursos {
                            width: 100%;
                            border-collapse: collapse;
                            margin-bottom: 24px;
                        }

                        .table-doc-cursos th {
                            background: #8B1419;
                            color: #FFFFFF;
                            font-size: 0.76rem;
                            font-weight: 700;
                            text-transform: uppercase;
                            padding: 10px 14px;
                            letter-spacing: 0.5px;
                        }

                        .table-doc-cursos td {
                            padding: 10px 14px;
                            border-bottom: 1px solid #E2E8F0;
                            font-size: 0.85rem;
                        }

                        .firmas-row {
                            margin-top: 50px;
                            display: flex;
                            justify-content: space-between;
                            gap: 30px;
                            text-align: center;
                        }

                        .linea-firma {
                            width: 200px;
                            border-top: 1.5px dashed #64748B;
                            margin: 0 auto 6px auto;
                        }

                        .cargo-firma {
                            font-size: 0.78rem;
                            font-weight: 700;
                            color: #334155;
                            margin: 0;
                        }

                        .sub-firma {
                            font-size: 0.7rem;
                            color: #64748B;
                            margin: 0;
                        }
                    </style>

                    <div class="constancia-container">

                        <div class="d-flex justify-content-between align-items-center mb-4 btn-no-print"
                            style="max-width:860px;margin:0 auto 20px auto;">
                            <a href="${ctx}/matricula" class="btn btn-outline-secondary"
                                style="border-radius:12px;font-weight:600;">
                                <i class="fa-solid fa-arrow-left me-1"></i> Volver a Matrículas
                            </a>
                            <div class="d-flex gap-2">
                                <button type="button" onclick="window.print()" class="btn text-white"
                                    style="background:#8B1419;border-radius:12px;font-weight:700;padding:8px 22px;">
                                    <i class="fa-solid fa-print me-1"></i> Imprimir Constancia (PDF)
                                </button>
                            </div>
                        </div>

                        <div class="constancia-sheet">

                            <%-- Encabezado Oficial --%>
                                <div class="constancia-header d-flex justify-content-between align-items-center">
                                    <div class="d-flex align-items-center gap-3">
                                        <img src="${ctx}/assets/images/logo/logo_cetpro.png" alt="CETPRO Logo"
                                            class="logo-cetpro-doc">
                                        <div>
                                            <h2 class="constancia-title">CETPRO Nuestra Señora de las Mercedes</h2>
                                            <p class="constancia-sub">Resolución Directoral N° 0452-DREJ &bull; Código
                                                Modular: 0524181</p>
                                            <p class="constancia-sub">Plaza Principal de Huancán, Mariscal Castilla S/N
                                                &bull; Huancayo, Junín</p>
                                        </div>
                                    </div>
                                    <div class="constancia-code-box">
                                        <div class="code-title">Certificado Oficial</div>
                                        <div class="code-number">
                                            <c:choose>
                                                <c:when
                                                    test="${matricula != null && not empty matricula.codigoSolicitud}">
                                                    <c:out value="${matricula.codigoSolicitud}" />
                                                </c:when>
                                                <c:otherwise>
                                                    MAT-2025-
                                                    <c:out value="${idMatricula != null ? idMatricula : '0042'}" />
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>

                                <div class="text-center mb-4">
                                    <h3
                                        style="font-weight:800;font-size:1.35rem;letter-spacing:-0.2px;color:#8B1419;margin-bottom:4px;text-transform:uppercase;">
                                        <i class="fa-solid fa-award me-2"></i> Certificado de Matrícula Académica
                                    </h3>
                                    <p style="font-size:0.82rem;color:#64748B;margin:0;">
                                        Se certifica que el/la estudiante se encuentra debidamente inscrito(a) en los
                                        módulos formativos y asignaturas detalladas a continuación, conforme a los
                                        planes de estudio autorizados por el Ministerio de Educación.
                                    </p>
                                </div>

                                <%-- I. Datos del Estudiante --%>
                                    <div class="seccion-doc-title">
                                        <i class="fa-solid fa-user-graduate"></i> I. Información del Estudiante
                                    </div>
                                    <div class="doc-info-grid">
                                        <div class="doc-info-item">
                                            <label>Apellidos y Nombres</label>
                                            <span>
                                                <c:out
                                                    value="${matricula != null ? matricula.nombreEstudiante : (param.nombre != null ? param.nombre : 'Estudiante Registrado')}" />
                                            </span>
                                        </div>
                                        <div class="doc-info-item">
                                            <label>Documento de Identidad</label>
                                            <span>DNI
                                                <c:out
                                                    value="${matricula != null ? matricula.documentoEstudiante : (param.dni != null ? param.dni : '73456789')}" />
                                            </span>
                                        </div>
                                        <div class="doc-info-item">
                                            <label>Condición de Matrícula</label>
                                            <span class="badge bg-success-subtle text-success fs-6">
                                                <c:out
                                                    value="${matricula != null ? matricula.estadoSolicitud : (param.tipo != null ? param.tipo : 'Primer Ingreso / Regular')}" />
                                            </span>
                                        </div>
                                        <div class="doc-info-item">
                                            <label>Sede Institucional</label>
                                            <span>Sede Central Huancán</span>
                                        </div>
                                    </div>

                                    <%-- II. Datos Académicos --%>
                                        <div class="seccion-doc-title">
                                            <i class="fa-solid fa-book-bookmark"></i> II. Programa y Periodo Académico
                                        </div>
                                        <div class="doc-info-grid">
                                            <div class="doc-info-item">
                                                <label>Programa de Estudios</label>
                                                <span>
                                                    <c:out
                                                        value="${matricula != null ? matricula.nombrePrograma : (param.programa != null ? param.programa : 'Téc. Desarrollo de Software')}" />
                                                </span>
                                            </div>
                                            <div class="doc-info-item">
                                                <label>Ciclo Formativo</label>
                                                <span>Técnico / Auxiliar Técnico</span>
                                            </div>
                                            <div class="doc-info-item">
                                                <label>Periodo Académico</label>
                                                <span>
                                                    <c:out
                                                        value="${matricula != null ? matricula.nombrePeriodo : (param.periodo != null ? param.periodo : '2025-Q1')}" />
                                                    (Lectivo 2025)
                                                </span>
                                            </div>
                                            <div class="doc-info-item">
                                                <label>Turno y Modalidad</label>
                                                <span>
                                                    <c:out
                                                        value="${matricula != null && matricula.turno != null ? matricula.turno : 'Mañana'}" />
                                                    &bull;
                                                    <c:out
                                                        value="${matricula != null && matricula.horario != null ? matricula.horario : 'Presencial'}" />
                                                </span>
                                            </div>
                                        </div>

                                        <%-- III. Cursos / Módulos Inscritos con Profesores Asignados --%>
                                            <div class="seccion-doc-title">
                                                <i class="fa-solid fa-list-check"></i> III. Asignaturas / Módulos y
                                                Profesores Asignados
                                            </div>
                                            <table class="table-doc-cursos">
                                                <thead>
                                                    <tr>
                                                        <th style="width:40px;text-align:center;">N°</th>
                                                        <th style="width:110px;">Código</th>
                                                        <th>Asignatura / Módulo Formativo</th>
                                                        <th>Profesor(a) a Cargo</th>
                                                        <th style="width:80px;text-align:center;">Créditos</th>
                                                        <th style="width:90px;text-align:center;">Horas Sem.</th>
                                                        <th style="width:110px;text-align:center;">Condición</th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:set var="totalCred" value="0" />
                                                    <c:set var="totalHrs" value="0" />
                                                    <c:forEach items="${cursosMatriculados}" var="cm" varStatus="st">
                                                        <c:set var="totalCred" value="${totalCred + cm.creditos}" />
                                                        <c:set var="totalHrs" value="${totalHrs + cm.horasSemanales}" />
                                                        <tr>
                                                            <td style="text-align:center;font-weight:700;">${st.count}
                                                            </td>
                                                            <td><span
                                                                    class="badge bg-secondary-subtle text-dark">${cm.codigoCurso}</span>
                                                            </td>
                                                            <td>
                                                                <div class="fw-bold" style="color:#0F172A;">
                                                                    ${cm.nombreCurso}</div>
                                                                <div style="font-size:0.72rem;color:#64748B;">
                                                                    ${cm.semestre}</div>
                                                            </td>
                                                            <td>
                                                                <div class="fw-bold" style="color:#8B1419;">
                                                                    <i
                                                                        class="fa-solid fa-chalkboard-user me-1"></i>${cm.nombreDocente}
                                                                </div>
                                                                <c:if test="${not empty cm.especialidadDocente}">
                                                                    <div style="font-size:0.72rem;color:#64748B;">Esp:
                                                                        ${cm.especialidadDocente}</div>
                                                                </c:if>
                                                            </td>
                                                            <td style="text-align:center;"><span
                                                                    class="badge bg-light text-dark border">${cm.creditos}</span>
                                                            </td>
                                                            <td style="text-align:center;">${cm.horasSemanales} hrs</td>
                                                            <td style="text-align:center;"><span
                                                                    class="badge bg-success">${cm.tipoCursado}</span>
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                    <c:if test="${empty cursosMatriculados}">
                                                        <tr>
                                                            <td colspan="7" style="text-align:center;padding:18px;color:#64748B;">
                                                                <i class="fa-solid fa-circle-info me-1"></i>
                                                                No hay unidades didácticas o cursos específicos registrados en esta matrícula.
                                                            </td>
                                                        </tr>
                                                        <c:set var="totalCred" value="0" />
                                                        <c:set var="totalHrs" value="0" />
                                                    </c:if>
                                                </tbody>
                                                <tfoot>
                                                    <tr
                                                        style="background:#F8FAFC;font-weight:800;border-top:2px solid #CBD5E1;">
                                                        <td colspan="4"
                                                            style="text-align:right;padding:12px;font-size:0.86rem;color:#1E293B;">
                                                            TOTAL CARGA ACADÉMICA MATRICULADA:
                                                        </td>
                                                        <td style="text-align:center;font-size:0.92rem;color:#8B1419;">
                                                            ${totalCred} Créd.
                                                        </td>
                                                        <td style="text-align:center;font-size:0.92rem;color:#8B1419;">
                                                            ${totalHrs} hrs
                                                        </td>
                                                        <td style="text-align:center;">
                                                            <span class="badge bg-primary">Conforme</span>
                                                        </td>
                                                    </tr>
                                                </tfoot>
                                            </table>

                                            <%-- IV. Estado Económico y Validación --%>
                                                <div class="seccion-doc-title">
                                                    <i class="fa-solid fa-shield-check"></i> IV. Estado Documentario y
                                                    de Pago
                                                </div>
                                                <div class="doc-info-grid" style="margin-bottom:0;">
                                                    <div class="doc-info-item">
                                                        <label>Concepto de Inscripción</label>
                                                        <span>Matrícula Institucional y Módulos Formativos</span>
                                                    </div>
                                                    <div class="doc-info-item">
                                                        <label>Total Cancelado</label>
                                                        <span class="text-success fw-bold">
                                                            <c:out
                                                                value="${matricula != null && matricula.montoPago != null ? (fn:startsWith(matricula.montoPago, 'S/') ? matricula.montoPago : 'S/ '.concat(matricula.montoPago)) : 'S/ 300.00'}" />
                                                            (Pagado)
                                                        </span>
                                                    </div>
                                                    <div class="doc-info-item">
                                                        <label>Medio de Pago / Operación</label>
                                                        <span>
                                                            <c:out
                                                                value="${matricula != null ? matricula.medioPago : 'Efectivo en Caja'}" />
                                                            &bull;
                                                            <c:out
                                                                value="${matricula != null ? matricula.codigoOperacion : 'OP-REGULAR'}" />
                                                        </span>
                                                    </div>
                                                    <div class="doc-info-item">
                                                        <label>Estado Final</label>
                                                        <span class="text-success fw-bold"><i
                                                                class="fa-solid fa-check-circle me-1"></i> MATRÍCULA
                                                            ACTIVA</span>
                                                    </div>
                                                </div>
                                                <span class="text-success fw-bold">MATRÍCULA ACTIVA</span>
                        </div>
                    </div>

                    <%-- Firmas Oficiales --%>
                        <div class="firmas-row">
                            <div>
                                <div class="linea-firma"></div>
                                <p class="cargo-firma">Secretaría Académica</p>
                                <p class="sub-firma">CETPRO N. S. de las Mercedes</p>
                            </div>
                            <div class="text-center">
                                <i class="fa-solid fa-certificate text-danger fs-1 mb-1"
                                    style="color:#8B1419 !important;"></i>
                                <p style="font-size:0.68rem;color:#64748B;margin:0;">Sello Institucional de Validación
                                </p>
                            </div>
                            <div>
                                <div class="linea-firma"></div>
                                <p class="cargo-firma">Dirección General</p>
                                <p class="sub-firma">CETPRO N. S. de las Mercedes</p>
                            </div>
                        </div>

                        <div class="mt-4 pt-3 border-top text-center" style="font-size:0.7rem;color:#94A3B8;">
                            Documento emitido electrónicamente el <%=
                                java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd 'de'
                                MMMM 'de' yyyy", new java.util.Locale("es","ES"))) %> a través del Sistema Integrado de
                                Matrícula del CETPRO "Nuestra Señora de las Mercedes".
                        </div>

                        </div>

                        </div>

                        <%@ include file="/WEB-INF/views/layout/scripts.jspf" %>