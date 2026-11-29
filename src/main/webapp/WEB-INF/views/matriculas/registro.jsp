<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

            <%@ include file="/WEB-INF/views/layout/head.jspf" %>
                <c:set var="activo" value="matriculas" />
                <%@ include file="/WEB-INF/views/layout/menu.jspf" %>

                    <style>
                        /* ══════════════════════════════════════════════════════════
   SISTEMA DE MATRÍCULA INSTITUCIONAL — CETPRO MERCEDES
   Paleta: #8B1419 / #C0141B · Fondo #F4F5F8 · Poppins · Bootstrap 5
══════════════════════════════════════════════════════════ */
                        .mat-wrap {
                            padding: 24px 30px 60px 30px;
                            background: #F4F5F8;
                            min-height: calc(100vh - 70px);
                            font-family: 'Poppins', sans-serif;
                            color: #1E293B;
                        }

                        @media (max-width: 768px) {
                            .mat-wrap {
                                padding: 15px 12px 40px 12px;
                            }
                        }

                        .mat-header {
                            display: flex;
                            justify-content: space-between;
                            align-items: flex-end;
                            margin-bottom: 22px;
                            flex-wrap: wrap;
                            gap: 12px;
                        }

                        .mat-title {
                            font-size: 1.85rem;
                            font-weight: 800;
                            color: #0F172A;
                            letter-spacing: -0.3px;
                            margin: 0;
                        }

                        .mat-badge-inst {
                            background: #FFFFFF;
                            border: 1.5px solid #F0DCDC;
                            border-radius: 50px;
                            padding: 8px 20px;
                            font-weight: 700;
                            font-size: 0.82rem;
                            color: #8B1419;
                            box-shadow: 0 2px 8px rgba(139, 20, 25, 0.06);
                            display: inline-flex;
                            align-items: center;
                            gap: 7px;
                        }

                        /* ── Tarjetas Selectoras del Tipo de Matrícula ── */
                        .modalidad-hero-card {
                            background: #FFFFFF;
                            border: 1px solid #E2E8F0;
                            border-radius: 20px;
                            padding: 22px 26px;
                            margin-bottom: 22px;
                            box-shadow: 0 4px 18px rgba(0, 0, 0, 0.025);
                        }

                        .tipo-selector-grid {
                            display: grid;
                            grid-template-columns: 1fr 1fr;
                            gap: 18px;
                            margin-top: 14px;
                        }

                        @media (max-width: 768px) {
                            .tipo-selector-grid {
                                grid-template-columns: 1fr;
                            }
                        }

                        .tipo-card-opt {
                            border: 2px solid #E2E8F0;
                            border-radius: 16px;
                            padding: 18px 20px;
                            background: #FFFFFF;
                            cursor: pointer;
                            transition: all 0.25s ease;
                            display: flex;
                            align-items: center;
                            gap: 16px;
                        }

                        .tipo-card-opt:hover {
                            border-color: #C0141B;
                            transform: translateY(-2px);
                            box-shadow: 0 6px 18px rgba(139, 20, 25, 0.08);
                        }

                        .tipo-card-opt.active {
                            border-color: #8B1419;
                            background: #FFFBFB;
                            box-shadow: 0 6px 20px rgba(139, 20, 25, 0.12);
                        }

                        .tipo-opt-icon {
                            width: 52px;
                            height: 52px;
                            border-radius: 14px;
                            background: #FEF2F2;
                            color: #8B1419;
                            display: flex;
                            align-items: center;
                            justify-content: center;
                            font-size: 1.45rem;
                            flex-shrink: 0;
                            transition: all 0.2s ease;
                        }

                        .tipo-card-opt.active .tipo-opt-icon {
                            background: #8B1419;
                            color: #FFFFFF;
                        }

                        .tipo-opt-title {
                            font-size: 1.05rem;
                            font-weight: 700;
                            color: #0F172A;
                            margin-bottom: 2px;
                        }

                        .tipo-opt-sub {
                            font-size: 0.78rem;
                            color: #64748B;
                            line-height: 1.35;
                            margin: 0;
                        }

                        /* ── Stepper Visual de 5 Pasos ── */
                        .stepper-box {
                            background: #FFFFFF;
                            border: 1px solid #E8EDF4;
                            border-radius: 20px;
                            padding: 18px 24px;
                            margin-bottom: 24px;
                            box-shadow: 0 4px 18px rgba(15, 23, 42, 0.03);
                        }

                        .stepper-nav {
                            display: flex;
                            justify-content: space-between;
                            position: relative;
                        }

                        .stepper-line {
                            position: absolute;
                            top: 22px;
                            left: 8%;
                            right: 8%;
                            height: 3px;
                            background: #E2E8F0;
                            z-index: 1;
                        }

                        .stepper-line-progress {
                            height: 100%;
                            background: #8B1419;
                            transition: width 0.35s ease;
                            width: 0%;
                        }

                        .step-node {
                            position: relative;
                            z-index: 2;
                            display: flex;
                            flex-direction: column;
                            align-items: center;
                            cursor: pointer;
                            background: none;
                            border: none;
                            outline: none;
                            flex: 1;
                        }

                        .step-circle {
                            width: 44px;
                            height: 44px;
                            border-radius: 50%;
                            background: #FFFFFF;
                            border: 3px solid #CBD5E1;
                            display: flex;
                            align-items: center;
                            justify-content: center;
                            font-weight: 700;
                            font-size: 0.92rem;
                            color: #64748B;
                            margin-bottom: 6px;
                            transition: all 0.25s ease;
                        }

                        .step-node.active .step-circle {
                            background: #8B1419;
                            border-color: #8B1419;
                            color: #FFFFFF;
                            transform: scale(1.1);
                            box-shadow: 0 4px 14px rgba(139, 20, 25, 0.35);
                        }

                        .step-node.completed .step-circle {
                            background: #16A34A;
                            border-color: #16A34A;
                            color: #FFFFFF;
                        }

                        .step-txt {
                            font-size: 0.74rem;
                            font-weight: 600;
                            color: #64748B;
                            text-align: center;
                            line-height: 1.2;
                        }

                        .step-node.active .step-txt {
                            color: #8B1419;
                            font-weight: 700;
                        }

                        /* ── Tarjetas de Contenido del Wizard ── */
                        .form-step-card {
                            background: #FFFFFF;
                            border-radius: 20px;
                            border: 1px solid #E2E8F0;
                            padding: 28px 32px;
                            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.025);
                            margin-bottom: 24px;
                        }

                        .step-pane {
                            display: none;
                        }

                        .step-pane.active {
                            display: block;
                            animation: fadeInStep 0.35s ease forwards;
                        }

                        @keyframes fadeInStep {
                            from {
                                opacity: 0;
                                transform: translateY(8px);
                            }

                            to {
                                opacity: 1;
                                transform: translateY(0);
                            }
                        }

                        .sec-title-icon {
                            display: flex;
                            align-items: center;
                            gap: 12px;
                            border-bottom: 1.5px solid #F1F5F9;
                            padding-bottom: 14px;
                            margin-bottom: 22px;
                        }

                        .sec-title-icon i {
                            font-size: 1.35rem;
                            color: #8B1419;
                        }

                        .sec-title-icon h3 {
                            font-size: 1.25rem;
                            font-weight: 700;
                            color: #0F172A;
                            margin: 0;
                        }

                        .sec-title-icon p {
                            font-size: 0.78rem;
                            color: #64748B;
                            margin: 0;
                        }

                        .form-label-custom {
                            font-size: 0.8rem;
                            font-weight: 700;
                            color: #475569;
                            margin-bottom: 5px;
                            text-transform: uppercase;
                            letter-spacing: 0.4px;
                            display: block;
                        }

                        .form-ctrl-custom {
                            border: 1.5px solid #E2E8F0;
                            border-radius: 12px;
                            padding: 10px 14px;
                            font-size: 0.88rem;
                            font-family: 'Poppins', sans-serif;
                            color: #1E293B;
                            width: 100%;
                            outline: none;
                            transition: all 0.2s ease;
                        }

                        .form-ctrl-custom:focus {
                            border-color: #8B1419;
                            box-shadow: 0 0 0 3px rgba(139, 20, 25, 0.1);
                        }

                        /* Área de Carga Drag & Drop */
                        .dropzone-box {
                            border: 2px dashed #CBD5E1;
                            border-radius: 16px;
                            padding: 24px 20px;
                            text-align: center;
                            background: #F8FAFC;
                            cursor: pointer;
                            transition: all 0.25s ease;
                        }

                        .dropzone-box:hover {
                            border-color: #8B1419;
                            background: #FFF5F5;
                        }

                        .dropzone-icon {
                            font-size: 2.2rem;
                            color: #8B1419;
                            margin-bottom: 10px;
                        }

                        .badge-doc-status {
                            font-size: 0.72rem;
                            font-weight: 700;
                            padding: 4px 10px;
                            border-radius: 50px;
                            text-transform: uppercase;
                        }

                        .status-presentado {
                            background: #E0E7FF;
                            color: #3730A3;
                        }

                        .status-aprobado {
                            background: #DCFCE7;
                            color: #166534;
                        }

                        .status-pendiente {
                            background: #FEF3C7;
                            color: #92400E;
                        }

                        .status-observado {
                            background: #FEE2E2;
                            color: #991B1B;
                        }

                        /* Resumen lateral */
                        .summary-side-card {
                            background: #FFFFFF;
                            border: 1px solid #E2E8F0;
                            border-radius: 20px;
                            padding: 22px;
                            box-shadow: 0 4px 18px rgba(0, 0, 0, 0.03);
                            position: sticky;
                            top: 20px;
                        }

                        .summary-header {
                            border-bottom: 1.5px solid #F1F5F9;
                            padding-bottom: 12px;
                            margin-bottom: 14px;
                        }

                        .summary-avatar {
                            width: 60px;
                            height: 60px;
                            border-radius: 50%;
                            object-fit: cover;
                            border: 3px solid #8B1419;
                        }

                        .summary-item {
                            display: flex;
                            justify-content: space-between;
                            margin-bottom: 10px;
                            font-size: 0.82rem;
                        }

                        .summary-item label {
                            color: #64748B;
                            font-weight: 500;
                        }

                        .summary-item span {
                            font-weight: 700;
                            color: #0F172A;
                            text-align: right;
                        }

                        .total-pay-box {
                            background: #FEF2F2;
                            border: 1.5px solid #FECACA;
                            border-radius: 12px;
                            padding: 12px 16px;
                            display: flex;
                            justify-content: space-between;
                            align-items: center;
                            margin-top: 15px;
                        }
                    </style>

                    <div class="mat-wrap">

                        <%-- ── ENCABEZADO DE PÁGINA ── --%>
                            <div class="mat-header">
                                <div>
                                    <div class="d-flex align-items-center gap-2 mb-1"
                                        style="font-size:0.8rem;color:#64748B;">
                                        <a href="${ctx}/dashboard"
                                            style="color:#8B1419;text-decoration:none;font-weight:600;">Inicio</a>
                                        <span>&bull;</span>
                                        <a href="${ctx}/matricula"
                                            style="color:#8B1419;text-decoration:none;font-weight:600;">Matrículas</a>
                                        <span>&bull;</span>
                                        <span>Registro Oficial</span>
                                    </div>
                                    <h1 class="mat-title">
                                        <i class="fa-solid fa-graduation-cap me-2" style="color:#8B1419;"></i>
                                        Sistema de Matrícula Institucional
                                    </h1>
                                    <p style="font-size:0.85rem;color:#64748B;margin:2px 0 0 0;">
                                        Proceso oficial de admisión, primera matrícula y ratificación académica &bull;
                                        CETPRO Nuestra Señora de las Mercedes
                                    </p>
                                </div>
                                <div>
                                    <span class="mat-badge-inst">
                                        <i class="fa-solid fa-shield-halved"></i>
                                        Gestión Académica &bull; 2025
                                    </span>
                                </div>
                            </div>

                            <%-- ── SELECTOR PRINCIPAL DEL TIPO DE MATRÍCULA ── --%>
                                <div class="modalidad-hero-card">
                                    <h4 style="font-weight:800;font-size:1.15rem;margin:0;color:#0F172A;">
                                        1. Selecciona la Modalidad de Matrícula
                                    </h4>
                                    <p style="font-size:0.8rem;color:#64748B;margin:3px 0 0 0;">
                                        Elige si el proceso corresponde a un nuevo ingresante o a un estudiante regular
                                        que continúa sus estudios.
                                    </p>

                                    <div class="tipo-selector-grid">
                                        <%-- Opción A: Primera Matrícula --%>
                                            <div class="tipo-card-opt active" id="cardTipoNuevo"
                                                onclick="seleccionarModalidad('Primer Ingreso')">
                                                <div class="tipo-opt-icon">
                                                    <i class="fa-solid fa-user-plus"></i>
                                                </div>
                                                <div>
                                                    <div class="tipo-opt-title">A. Primera Matrícula</div>
                                                    <p class="tipo-opt-sub">Para estudiantes nuevos que nunca han sido
                                                        registrados en el CETPRO. Registro desde cero y expediente
                                                        inicial.</p>
                                                </div>
                                            </div>

                                            <%-- Opción B: Ratificación de Matrícula --%>
                                                <div class="tipo-card-opt" id="cardTipoRatifica"
                                                    onclick="seleccionarModalidad('Ratificacion')">
                                                    <div class="tipo-opt-icon">
                                                        <i class="fa-solid fa-arrows-rotate"></i>
                                                    </div>
                                                    <div>
                                                        <div class="tipo-opt-title">B. Ratificación de Matrícula</div>
                                                        <p class="tipo-opt-sub">Para estudiantes regulares con historial
                                                            en el CETPRO. Continuidad de periodo o módulo y control de
                                                            asignaturas.</p>
                                                    </div>
                                                </div>
                                    </div>
                                </div>

                                <%-- ── STEPPER VISUAL (5 PASOS) ── --%>
                                    <div class="stepper-box">
                                        <div class="stepper-nav">
                                            <div class="stepper-line">
                                                <div class="stepper-line-progress" id="stepProgressLine"></div>
                                            </div>

                                            <button type="button" class="step-node active" id="node1"
                                                onclick="irAlPaso(1)">
                                                <div class="step-circle" id="circle1">1</div>
                                                <span class="step-txt" id="txtStep1">Datos<br>Personales</span>
                                            </button>
                                            <button type="button" class="step-node" id="node2" onclick="irAlPaso(2)">
                                                <div class="step-circle" id="circle2">2</div>
                                                <span class="step-txt" id="txtStep2">Información<br>Académica</span>
                                            </button>
                                            <button type="button" class="step-node" id="node3" onclick="irAlPaso(3)">
                                                <div class="step-circle" id="circle3">3</div>
                                                <span class="step-txt" id="txtStep3">Documentos<br>&amp;
                                                    Requisitos</span>
                                            </button>
                                            <button type="button" class="step-node" id="node4" onclick="irAlPaso(4)">
                                                <div class="step-circle" id="circle4">4</div>
                                                <span class="step-txt" id="txtStep4">Información<br>Económica</span>
                                            </button>
                                            <button type="button" class="step-node" id="node5" onclick="irAlPaso(5)">
                                                <div class="step-circle" id="circle5">5</div>
                                                <span class="step-txt" id="txtStep5">Revisión<br>&amp;
                                                    Confirmación</span>
                                            </button>
                                        </div>
                                    </div>

                                    <%-- ── FORMULARIO PRINCIPAL MULTIPART ── --%>
                                        <form method="POST" action="${ctx}/matricula" id="formMatricula"
                                            enctype="multipart/form-data" novalidate>
                                            <input type="hidden" name="accion" value="guardar">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                                            <input type="hidden" name="tipoMatricula" id="hiddenTipoMatricula"
                                                value="Primer Ingreso">
                                            <input type="hidden" name="idEstudianteExistente"
                                                id="hiddenIdEstudianteExistente" value="">
                                            <input type="hidden" name="cursosJalados" id="hiddenCursosJalados"
                                                value="0">
                                            <input type="hidden" name="avatar" id="hiddenAvatar" value="sofia.svg">
                                            <input type="hidden" name="fotoCarnet" id="hiddenFotoCarnet"
                                                value="sofia.svg">
                                            <input type="hidden" name="cursosSeleccionados"
                                                id="hiddenCursosSeleccionados" value="">
                                            <input type="hidden" name="estadoMatricula" id="hiddenEstadoMatricula"
                                                value="Matriculada">

                                            <div class="row g-4">

                                                <%-- ══ COLUMNA IZQUIERDA: CONTENIDO DEL PASO ACTIVO ══ --%>
                                                    <div class="col-12 col-xl-8">

                                                        <%-- ══════════════════════════════════════════════ PASO 1:
                                                            DATOS PERSONALES / BÚSQUEDA RATIFICACIÓN
                                                            ══════════════════════════════════════════════ --%>
                                                            <div class="form-step-card step-pane active" id="paneStep1">

                                                                <%-- Vista para RATIFICACIÓN: Buscador de Estudiante
                                                                    --%>
                                                                    <div id="seccionBuscarEstudiante"
                                                                        style="display:none;" class="mb-4">
                                                                        <div class="sec-title-icon">
                                                                            <i class="fa-solid fa-magnifying-glass"></i>
                                                                            <div>
                                                                                <h3>Buscar Estudiante Regular para
                                                                                    Ratificación</h3>
                                                                                <p>Ingresa DNI, Código de estudiante o
                                                                                    Apellidos y Nombres para recuperar
                                                                                    su historial sin duplicar
                                                                                    información.</p>
                                                                            </div>
                                                                        </div>

                                                                        <div class="input-group mb-3">
                                                                            <input type="text"
                                                                                id="inputBuscarEstudiante"
                                                                                class="form-ctrl-custom"
                                                                                placeholder="Ej. 73456789 o Sofía Rodríguez..."
                                                                                style="border-top-right-radius:0;border-bottom-right-radius:0;">
                                                                            <button type="button" class="btn text-white"
                                                                                style="background:#8B1419;font-weight:700;padding:10px 22px;"
                                                                                onclick="buscarEstudianteAjax()">
                                                                                <i class="fa-solid fa-search me-1"></i>
                                                                                Buscar
                                                                            </button>
                                                                        </div>

                                                                        <%-- Contenedor de Resultados Ajax --%>
                                                                            <div id="resultadosBusqueda" class="mb-3"
                                                                                style="display:none;"></div>

                                                                            <%-- Tarjeta de Estudiante Seleccionado --%>
                                                                                <div id="cardEstudianteSeleccionado"
                                                                                    style="display:none;background:#F8FAFC;border:2px solid #8B1419;border-radius:16px;padding:18px 22px;"
                                                                                    class="mb-4">
                                                                                    <div
                                                                                        class="d-flex align-items-center gap-3">
                                                                                        <img src="${ctx}/assets/images/users/sofia.svg"
                                                                                            id="ratAvatarImg"
                                                                                            alt="Avatar"
                                                                                            style="width:65px;height:65px;border-radius:50%;object-fit:cover;border:2px solid #8B1419;">
                                                                                        <div>
                                                                                            <h5 class="fw-bold mb-1"
                                                                                                id="ratNombreCompleto">
                                                                                                Sofía Rodríguez Pérez
                                                                                            </h5>
                                                                                            <span
                                                                                                class="badge bg-danger"
                                                                                                id="ratDni">DNI:
                                                                                                73456789</span>
                                                                                            <span
                                                                                                class="badge bg-secondary"
                                                                                                id="ratProgAnt">Prog:
                                                                                                Téc. Desarrollo de
                                                                                                Software</span>
                                                                                            <span
                                                                                                class="badge bg-success"
                                                                                                id="ratCondicion">✅
                                                                                                Regular / Invicto</span>
                                                                                        </div>
                                                                                    </div>
                                                                                </div>
                                                                    </div>

                                                                    <%-- Vista para PRIMERA MATRÍCULA: Formulario
                                                                        Completo de Datos Personales --%>
                                                                        <div id="seccionDatosNuevos">
                                                                            <div class="sec-title-icon">
                                                                                <i class="fa-solid fa-address-card"></i>
                                                                                <div>
                                                                                    <h3>Paso 1: Datos Personales del
                                                                                        Nuevo Estudiante</h3>
                                                                                    <p>Ingresa los datos personales
                                                                                        oficiales para la apertura de su
                                                                                        expediente académico.</p>
                                                                                </div>
                                                                            </div>

                                                                            <div class="row g-3 mb-3">
                                                                                <div class="col-12 col-md-4">
                                                                                    <label class="form-label-custom">DNI
                                                                                        / Documento <span
                                                                                            class="text-danger">*</span></label>
                                                                                    <div class="input-group">
                                                                                        <input type="text" id="inputDni"
                                                                                            name="documento"
                                                                                            class="form-ctrl-custom"
                                                                                            placeholder="8 dígitos (Ej: 73456789)"
                                                                                            maxlength="12" required
                                                                                            onkeypress="if(event.key==='Enter'){event.preventDefault();consultarDniApi(this.value);}"
                                                                                            onblur="if(this.value && this.value.length >= 8 && !document.getElementById('inputNombres').value){consultarDniApi(this.value);}">
                                                                                        <button type="button"
                                                                                            id="btnConsultarDni"
                                                                                            class="btn text-white"
                                                                                            style="background:#8B1419;font-weight:600;font-size:0.82rem;padding:0 14px;border-top-right-radius:10px;border-bottom-right-radius:10px;"
                                                                                            onclick="consultarDniApi(document.getElementById('inputDni').value)"
                                                                                            title="Consultar datos por DNI en RENIEC y Base de Datos">
                                                                                            <i
                                                                                                class="fa-solid fa-magnifying-glass me-1"></i>
                                                                                            Consultar DNI
                                                                                        </button>
                                                                                    </div>
                                                                                    <div id="dniFeedback" class="mt-1"
                                                                                        style="font-size:0.76rem;min-height:18px;">
                                                                                    </div>
                                                                                </div>
                                                                                <div class="col-12 col-md-8">
                                                                                    <label
                                                                                        class="form-label-custom">Nombres
                                                                                        <span
                                                                                            class="text-danger">*</span></label>
                                                                                    <input type="text" id="inputNombres"
                                                                                        name="nombres"
                                                                                        class="form-ctrl-custom"
                                                                                        placeholder="Ej: Sofía Elena"
                                                                                        required
                                                                                        oninput="actualizarResumen()">
                                                                                </div>
                                                                                <div class="col-12 col-md-6">
                                                                                    <label
                                                                                        class="form-label-custom">Apellido
                                                                                        Paterno <span
                                                                                            class="text-danger">*</span></label>
                                                                                    <input type="text" id="inputPaterno"
                                                                                        name="apellidoPaterno"
                                                                                        class="form-ctrl-custom"
                                                                                        placeholder="Ej: Rodríguez"
                                                                                        required
                                                                                        oninput="actualizarResumen()">
                                                                                </div>
                                                                                <div class="col-12 col-md-6">
                                                                                    <label
                                                                                        class="form-label-custom">Apellido
                                                                                        Materno <span
                                                                                            class="text-danger">*</span></label>
                                                                                    <input type="text" id="inputMaterno"
                                                                                        name="apellidoMaterno"
                                                                                        class="form-ctrl-custom"
                                                                                        placeholder="Ej: Pérez" required
                                                                                        oninput="actualizarResumen()">
                                                                                </div>
                                                                            </div>

                                                                            <div class="row g-3 mb-3">
                                                                                <div class="col-12 col-md-4">
                                                                                    <label
                                                                                        class="form-label-custom">Fecha
                                                                                        de Nacimiento <span
                                                                                            class="text-danger">*</span></label>
                                                                                    <input type="date"
                                                                                        id="inputFechaNac"
                                                                                        name="fechaNacimiento"
                                                                                        class="form-ctrl-custom"
                                                                                        value="2004-05-12" required
                                                                                        onchange="calcularEdadAuto(this.value)">
                                                                                </div>
                                                                                <div class="col-12 col-md-4">
                                                                                    <label
                                                                                        class="form-label-custom">Edad
                                                                                        Calculada</label>
                                                                                    <input type="number" id="inputEdad"
                                                                                        name="edad"
                                                                                        class="form-ctrl-custom"
                                                                                        value="20" readonly
                                                                                        style="background:#F8FAFC;">
                                                                                </div>
                                                                                <div class="col-12 col-md-4">
                                                                                    <label
                                                                                        class="form-label-custom">Sexo</label>
                                                                                    <select id="selSexo" name="sexo"
                                                                                        class="form-ctrl-custom">
                                                                                        <option value="Femenino">
                                                                                            Femenino</option>
                                                                                        <option value="Masculino">
                                                                                            Masculino</option>
                                                                                    </select>
                                                                                </div>
                                                                            </div>

                                                                            <div class="row g-3 mb-3">
                                                                                <div class="col-12 col-md-6">
                                                                                    <label
                                                                                        class="form-label-custom">Dirección
                                                                                        Domiciliaria</label>
                                                                                    <input type="text"
                                                                                        id="inputDireccion"
                                                                                        name="direccion"
                                                                                        class="form-ctrl-custom"
                                                                                        placeholder="Av. / Jr. / Calle y N°"
                                                                                        value="Av. Ferrocarril 450">
                                                                                </div>
                                                                                <div class="col-12 col-md-2">
                                                                                    <label
                                                                                        class="form-label-custom">Distrito</label>
                                                                                    <input type="text"
                                                                                        id="inputDistrito"
                                                                                        name="distrito"
                                                                                        class="form-ctrl-custom"
                                                                                        value="Huancán">
                                                                                </div>
                                                                                <div class="col-12 col-md-2">
                                                                                    <label
                                                                                        class="form-label-custom">Provincia</label>
                                                                                    <input type="text"
                                                                                        id="inputProvincia"
                                                                                        name="provincia"
                                                                                        class="form-ctrl-custom"
                                                                                        value="Huancayo">
                                                                                </div>
                                                                                <div class="col-12 col-md-2">
                                                                                    <label
                                                                                        class="form-label-custom">Departamento</label>
                                                                                    <input type="text" id="inputDpto"
                                                                                        name="departamento"
                                                                                        class="form-ctrl-custom"
                                                                                        value="Junín">
                                                                                </div>
                                                                            </div>

                                                                            <div class="row g-3 mb-4">
                                                                                <div class="col-12 col-md-6">
                                                                                    <label
                                                                                        class="form-label-custom">Teléfono
                                                                                        / Celular <span
                                                                                            class="text-danger">*</span></label>
                                                                                    <input type="tel" id="inputTel"
                                                                                        name="telefono"
                                                                                        class="form-ctrl-custom"
                                                                                        placeholder="987 654 321"
                                                                                        required>
                                                                                </div>
                                                                                <div class="col-12 col-md-6">
                                                                                    <label
                                                                                        class="form-label-custom">Correo
                                                                                        Electrónico</label>
                                                                                    <input type="email" id="inputMail"
                                                                                        name="email"
                                                                                        class="form-ctrl-custom"
                                                                                        placeholder="estudiante@cetpronsm.edu.pe">
                                                                                </div>
                                                                            </div>

                                                                            <%-- Sección Apoderado --%>
                                                                                <div
                                                                                    class="border rounded-4 p-3 bg-light mb-2">
                                                                                    <div
                                                                                        class="d-flex align-items-center justify-content-between mb-2">
                                                                                        <h6 class="fw-bold mb-0"
                                                                                            style="font-size:0.86rem;color:#0F172A;">
                                                                                            <i class="fa-solid fa-users me-1"
                                                                                                style="color:#8B1419;"></i>
                                                                                            Datos del Apoderado (Menores
                                                                                            de Edad o Contacto)
                                                                                        </h6>
                                                                                        <span class="badge bg-secondary"
                                                                                            style="font-size:0.68rem;">Opcional
                                                                                            / Requerido si &lt;
                                                                                            18</span>
                                                                                    </div>
                                                                                    <div class="row g-2">
                                                                                        <div class="col-12 col-md-6">
                                                                                            <input type="text"
                                                                                                name="apoderadoNombres"
                                                                                                class="form-ctrl-custom"
                                                                                                placeholder="Nombres del Padre / Madre / Apoderado">
                                                                                        </div>
                                                                                        <div class="col-12 col-md-3">
                                                                                            <select
                                                                                                name="apoderadoParentesco"
                                                                                                class="form-ctrl-custom">
                                                                                                <option value="Madre">
                                                                                                    Madre</option>
                                                                                                <option value="Padre">
                                                                                                    Padre</option>
                                                                                                <option value="Tutor">
                                                                                                    Tutor Legal</option>
                                                                                            </select>
                                                                                        </div>
                                                                                        <div class="col-12 col-md-3">
                                                                                            <input type="tel"
                                                                                                name="apoderadoTelefono"
                                                                                                class="form-ctrl-custom"
                                                                                                placeholder="Celular apoderado">
                                                                                        </div>
                                                                                    </div>
                                                                                </div>
                                                                        </div>

                                                                        <div class="d-flex justify-content-end mt-4">
                                                                            <button type="button" class="btn text-white"
                                                                                style="background:#8B1419;font-weight:700;border-radius:12px;padding:10px 26px;"
                                                                                onclick="irAlPaso(2)">
                                                                                Siguiente: Información Académica <i
                                                                                    class="fa-solid fa-arrow-right ms-1"></i>
                                                                            </button>
                                                                        </div>
                                                            </div>

                                                            <%-- ══════════════════════════════════════════════ PASO 2:
                                                                INFORMACIÓN ACADÉMICA / CONTINUIDAD
                                                                ══════════════════════════════════════════════ --%>
                                                                <div class="form-step-card step-pane" id="paneStep2">
                                                                    <div class="sec-title-icon">
                                                                        <i class="fa-solid fa-book-open-reader"></i>
                                                                        <div>
                                                                            <h3 id="tituloPaso2">Paso 2: Información
                                                                                Académica</h3>
                                                                            <p id="subPaso2">Selecciona el programa,
                                                                                ciclo formativo, periodo lectivo y
                                                                                módulos a cursar.</p>
                                                                        </div>
                                                                    </div>

                                                                    <%-- Banner Informativo para Ratificación de Matrícula --%>
                                                                    <div id="bannerContinuidadRatificacion" style="display:none;background:#F0FDF4;border:2px solid #16A34A;border-radius:16px;padding:16px 20px;" class="mb-4">
                                                                        <div class="d-flex align-items-center justify-content-between flex-wrap gap-2 mb-2">
                                                                            <h6 class="fw-bold mb-0 text-success"><i class="fa-solid fa-arrows-rotate me-1"></i> Expediente de Continuidad del Estudiante</h6>
                                                                            <span class="badge bg-success" id="ratBadgeEstado">Ratificación Activa</span>
                                                                        </div>
                                                                        <div class="row g-2" style="font-size:0.84rem;">
                                                                            <div class="col-12 col-md-4">
                                                                                <span class="text-muted d-block" style="font-size:0.75rem;">Estudiante Regular:</span>
                                                                                <strong id="ratContNombre">Selecciona estudiante en Paso 1</strong>
                                                                            </div>
                                                                            <div class="col-12 col-md-4">
                                                                                <span class="text-muted d-block" style="font-size:0.75rem;">Programa Registrado:</span>
                                                                                <strong id="ratContPrograma">Programa general</strong>
                                                                            </div>
                                                                            <div class="col-12 col-md-4">
                                                                                <span class="text-muted d-block" style="font-size:0.75rem;">Condición para Promoción:</span>
                                                                                <span class="badge bg-success" id="ratContCondicion">✅ Apto para siguiente periodo</span>
                                                                            </div>
                                                                        </div>
                                                                    </div>

                                                                    <div class="row g-3 mb-4">
                                                                        <div class="col-12 col-md-8">
                                                                            <label class="form-label-custom">Programa de
                                                                                Estudios <span
                                                                                    class="text-danger">*</span></label>
                                                                            <select id="selPrograma" name="programa"
                                                                                class="form-ctrl-custom" required
                                                                                onchange="actualizarResumen(); filtrarCursosPorPrograma(this.value)">
                                                                                <c:forEach items="${listaProgramas}"
                                                                                    var="p">
                                                                                    <option value="${p.nombre}">
                                                                                        ${p.nombre}</option>
                                                                                </c:forEach>
                                                                                <c:if test="${empty listaProgramas}">
                                                                                    <option
                                                                                        value="Téc. Desarrollo de Software">
                                                                                        Téc. Desarrollo de Software
                                                                                    </option>
                                                                                    <option
                                                                                        value="Téc. Electrónica Industrial">
                                                                                        Téc. Electrónica Industrial
                                                                                    </option>
                                                                                    <option value="Téc. Diseño Gráfico">
                                                                                        Téc. Diseño Gráfico</option>
                                                                                    <option
                                                                                        value="Téc. Enfermería Básica">
                                                                                        Téc. Enfermería Básica</option>
                                                                                    <option value="Téc. Contabilidad">
                                                                                        Téc. Contabilidad</option>
                                                                                    <option
                                                                                        value="Téc. Mecánica Automotriz">
                                                                                        Téc. Mecánica Automotriz
                                                                                    </option>
                                                                                </c:if>
                                                                            </select>
                                                                        </div>

                                                                        <div class="col-12 col-md-4">
                                                                            <label class="form-label-custom">Ciclo
                                                                                Formativo</label>
                                                                            <select id="selCiclo" name="ciclo"
                                                                                class="form-ctrl-custom">
                                                                                <option value="Técnico">Técnico
                                                                                    (Modular)</option>
                                                                                <option value="Auxiliar Técnico">
                                                                                    Auxiliar Técnico</option>
                                                                            </select>
                                                                        </div>

                                                                        <div class="col-12 col-md-4">
                                                                            <label class="form-label-custom">Periodo
                                                                                Académico <span
                                                                                    class="text-danger">*</span></label>
                                                                            <select id="selPeriodo" name="periodo"
                                                                                class="form-ctrl-custom" required
                                                                                onchange="actualizarResumen()">
                                                                                <c:forEach items="${listaPeriodos}"
                                                                                    var="per">
                                                                                    <option value="${per.codigo}">
                                                                                        ${per.nombre} (${per.codigo})
                                                                                    </option>
                                                                                </c:forEach>
                                                                                <c:if test="${empty listaPeriodos}">
                                                                                    <option value="2025-Q1">Periodo 2025
                                                                                        - Q1</option>
                                                                                    <option value="2025-Q2">Periodo 2025
                                                                                        - Q2</option>
                                                                                    <option value="2026-I">Periodo 2026
                                                                                        - I</option>
                                                                                </c:if>
                                                                            </select>
                                                                        </div>

                                                                        <div class="col-12 col-md-4">
                                                                            <label
                                                                                class="form-label-custom">Turno</label>
                                                                            <select id="selTurno" name="turno"
                                                                                class="form-ctrl-custom">
                                                                                <option value="Mañana">Mañana (08:00 AM
                                                                                    - 12:30 PM)</option>
                                                                                <option value="Tarde">Tarde (02:00 PM -
                                                                                    06:30 PM)</option>
                                                                                <option value="Noche">Noche (06:30 PM -
                                                                                    10:00 PM)</option>
                                                                            </select>
                                                                        </div>

                                                                        <div class="col-12 col-md-4">
                                                                            <label
                                                                                class="form-label-custom">Modalidad</label>
                                                                            <select id="selModalidad" name="modalidad"
                                                                                class="form-ctrl-custom">
                                                                                <option value="Presencial">Presencial
                                                                                </option>
                                                                                <option value="Semipresencial">
                                                                                    Semipresencial</option>
                                                                            </select>
                                                                        </div>
                                                                    </div>

                                                                    <%-- Docente Responsable --%>
                                                                        <div class="mb-4">
                                                                            <label class="form-label-custom">Docente
                                                                                Responsable del Módulo</label>
                                                                            <select id="selDocente" name="docente"
                                                                                class="form-ctrl-custom">
                                                                                <option value="">— Asignación según
                                                                                    horario o módulo —</option>
                                                                                <c:forEach items="${listaDocentes}"
                                                                                    var="d">
                                                                                    <option value="${d.idDocente}">
                                                                                        ${d.nombre} ${d.apellido} &bull;
                                                                                        ${d.especialidad}</option>
                                                                                </c:forEach>
                                                                                <c:if test="${empty listaDocentes}">
                                                                                    <option value="1">Ing. Roberto
                                                                                        Sánchez Dávila &bull; Desarrollo
                                                                                        de Software</option>
                                                                                    <option value="2">Lic. Patricia
                                                                                        Vargas Gómez &bull; Diseño
                                                                                        Gráfico</option>
                                                                                </c:if>
                                                                            </select>
                                                                        </div>

                                                                        <%-- Módulos Formativos y Asignación de
                                                                            Profesores --%>
                                                                            <div class="mb-4">
                                                                                <div
                                                                                    class="d-flex justify-content-between align-items-center mb-2">
                                                                                    <div>
                                                                                        <label
                                                                                            class="form-label-custom mb-0">Módulos
                                                                                            Formativos y Asignación de
                                                                                            Profesores <span
                                                                                                class="text-danger">*</span></label>
                                                                                        <p
                                                                                            style="font-size:0.75rem;color:#64748B;margin:0;">
                                                                                            Selecciona los cursos a
                                                                                            matricular y asigna el
                                                                                            profesor que enseñará cada
                                                                                            módulo.</p>
                                                                                    </div>
                                                                                    <span
                                                                                        class="badge bg-light text-dark border"
                                                                                        id="badgeTotalCreditos"
                                                                                        style="font-size:0.75rem;font-weight:700;">
                                                                                        <i class="fa-solid fa-calculator me-1"
                                                                                            style="color:#8B1419;"></i>
                                                                                        <span id="txtResumenCursos">0
                                                                                            cursos &bull; 0
                                                                                            créditos</span>
                                                                                    </span>
                                                                                </div>

                                                                                <div
                                                                                    class="table-responsive border rounded-4 bg-white p-2">
                                                                                    <table
                                                                                        class="table table-hover align-middle mb-0"
                                                                                        id="tablaCursosMatricula">
                                                                                        <thead
                                                                                            style="background:#F8FAFC;font-size:0.75rem;text-transform:uppercase;color:#475569;">
                                                                                            <tr>
                                                                                                <th
                                                                                                    style="width:40px;text-align:center;">
                                                                                                    <input
                                                                                                        type="checkbox"
                                                                                                        id="chkTodosCursos"
                                                                                                        class="form-check-input"
                                                                                                        checked
                                                                                                        onchange="toggleTodosCursos(this)">
                                                                                                </th>
                                                                                                <th>Código & Asignatura
                                                                                                    / Módulo</th>
                                                                                                <th
                                                                                                    style="width:110px;">
                                                                                                    Créditos / Horas
                                                                                                </th>
                                                                                                <th
                                                                                                    style="min-width:240px;">
                                                                                                    Profesor / Docente
                                                                                                    Responsable</th>
                                                                                                <th
                                                                                                    style="width:140px;">
                                                                                                    Condición</th>
                                                                                            </tr>
                                                                                        </thead>
                                                                                        <tbody id="gridCursosContainer">
                                                                                            <c:forEach
                                                                                                items="${listaCursos}"
                                                                                                var="cur">
                                                                                                <tr class="curso-row-item"
                                                                                                    data-programa="${cur.nombrePrograma}"
                                                                                                    data-creditos="${cur.creditos}"
                                                                                                    data-horas="${cur.horasSemanales}">
                                                                                                    <td
                                                                                                        style="text-align:center;">
                                                                                                        <input
                                                                                                            type="checkbox"
                                                                                                            name="cursoId"
                                                                                                            class="form-check-input chk-curso"
                                                                                                            checked
                                                                                                            value="${cur.idCurso}"
                                                                                                            data-codigo="${cur.codigo}"
                                                                                                            data-nombre="${cur.nombre}"
                                                                                                            data-creditos="${cur.creditos}"
                                                                                                            data-horas="${cur.horasSemanales}"
                                                                                                            onchange="actualizarCursosSeleccionados()">
                                                                                                    </td>
                                                                                                    <td>
                                                                                                        <div class="fw-bold"
                                                                                                            style="font-size:0.86rem;color:#0F172A;">
                                                                                                            ${cur.nombre}
                                                                                                        </div>
                                                                                                        <div
                                                                                                            style="font-size:0.74rem;color:#64748B;">
                                                                                                            <span
                                                                                                                class="badge bg-secondary-subtle text-secondary me-1">${cur.codigo}</span>
                                                                                                            <span>${cur.semestre}
                                                                                                                &bull;
                                                                                                                ${cur.nombrePrograma}</span>
                                                                                                        </div>
                                                                                                    </td>
                                                                                                    <td>
                                                                                                        <span
                                                                                                            class="badge bg-light text-dark border"
                                                                                                            style="font-size:0.75rem;">${cur.creditos}
                                                                                                            Créd.</span>
                                                                                                        <div
                                                                                                            style="font-size:0.7rem;color:#64748B;">
                                                                                                            ${cur.horasSemanales}
                                                                                                            hrs/sem
                                                                                                        </div>
                                                                                                    </td>
                                                                                                    <td>
                                                                                                        <div
                                                                                                            class="d-flex align-items-center gap-1">
                                                                                                            <i class="fa-solid fa-chalkboard-user text-muted"
                                                                                                                style="font-size:0.8rem;"></i>
                                                                                                            <select
                                                                                                                name="docenteCurso_${cur.idCurso}"
                                                                                                                class="form-select form-select-sm sel-docente-curso"
                                                                                                                style="font-size:0.78rem;border-radius:8px;">
                                                                                                                <option
                                                                                                                    value="0">
                                                                                                                    —
                                                                                                                    Por
                                                                                                                    asignar
                                                                                                                    —
                                                                                                                </option>
                                                                                                                <c:forEach
                                                                                                                    items="${listaDocentes}"
                                                                                                                    var="d">
                                                                                                                    <option
                                                                                                                        value="${d.idDocente}"
                                                                                                                        ${cur.idDocente==d.idDocente
                                                                                                                        ? 'selected'
                                                                                                                        : ''
                                                                                                                        }>
                                                                                                                        ${d.nombre}
                                                                                                                        ${d.apellido}
                                                                                                                        (${d.especialidad})
                                                                                                                    </option>
                                                                                                                </c:forEach>
                                                                                                            </select>
                                                                                                        </div>
                                                                                                    </td>
                                                                                                    <td>
                                                                                                        <select
                                                                                                            name="tipoCursado_${cur.idCurso}"
                                                                                                            class="form-select form-select-sm"
                                                                                                            style="font-size:0.78rem;border-radius:8px;">
                                                                                                            <option
                                                                                                                value="Regular"
                                                                                                                selected>
                                                                                                                Regular
                                                                                                            </option>
                                                                                                            <option
                                                                                                                value="Recuperacion">
                                                                                                                Recuperación
                                                                                                            </option>
                                                                                                            <option
                                                                                                                value="Subsanacion">
                                                                                                                Subsanación
                                                                                                            </option>
                                                                                                        </select>
                                                                                                    </td>
                                                                                                </tr>
                                                                                            </c:forEach>
                                                                                            <tr id="filaSinCursosPrograma" style="display:none;">
                                                                                                <td colspan="4" class="text-center text-muted py-4">
                                                                                                    <i class="fa-solid fa-circle-info me-1"></i>
                                                                                                    No hay cursos registrados para el programa de estudios seleccionado.
                                                                                                </td>
                                                                                            </tr>
                                                                                            <c:if
                                                                                                test="${empty listaCursos}">
                                                                                                <tr class="curso-row-item"
                                                                                                    data-programa="Téc. Desarrollo de Software"
                                                                                                    data-creditos="4"
                                                                                                    data-horas="6">
                                                                                                    <td
                                                                                                        style="text-align:center;">
                                                                                                        <input
                                                                                                            type="checkbox"
                                                                                                            name="cursoId"
                                                                                                            class="form-check-input chk-curso"
                                                                                                            checked
                                                                                                            value="1"
                                                                                                            data-codigo="SOFT-101"
                                                                                                            data-nombre="Desarrollo de Aplicaciones Web I"
                                                                                                            data-creditos="4"
                                                                                                            data-horas="6"
                                                                                                            onchange="actualizarCursosSeleccionados()">
                                                                                                    </td>
                                                                                                    <td>
                                                                                                        <div class="fw-bold"
                                                                                                            style="font-size:0.86rem;color:#0F172A;">
                                                                                                            Desarrollo
                                                                                                            de
                                                                                                            Aplicaciones
                                                                                                            Web I</div>
                                                                                                        <div
                                                                                                            style="font-size:0.74rem;color:#64748B;">
                                                                                                            SOFT-101
                                                                                                            &bull; I
                                                                                                            Semestre
                                                                                                        </div>
                                                                                                    </td>
                                                                                                    <td><span
                                                                                                            class="badge bg-light text-dark border">4
                                                                                                            Créd.</span>
                                                                                                    </td>
                                                                                                    <td>
                                                                                                        <select
                                                                                                            name="docenteCurso_1"
                                                                                                            class="form-select form-select-sm">
                                                                                                            <option
                                                                                                                value="1"
                                                                                                                selected>
                                                                                                                Ing.
                                                                                                                Roberto
                                                                                                                Sánchez
                                                                                                                Dávila
                                                                                                                (Software)
                                                                                                            </option>
                                                                                                            <option
                                                                                                                value="2">
                                                                                                                Lic.
                                                                                                                Patricia
                                                                                                                Vargas
                                                                                                                Gómez
                                                                                                                (Diseño)
                                                                                                            </option>
                                                                                                        </select>
                                                                                                    </td>
                                                                                                    <td>
                                                                                                        <select
                                                                                                            name="tipoCursado_1"
                                                                                                            class="form-select form-select-sm">
                                                                                                            <option
                                                                                                                value="Regular"
                                                                                                                selected>
                                                                                                                Regular
                                                                                                            </option>
                                                                                                            <option
                                                                                                                value="Recuperacion">
                                                                                                                Recuperación
                                                                                                            </option>
                                                                                                        </select>
                                                                                                    </td>
                                                                                                </tr>
                                                                                            </c:if>
                                                                                        </tbody>
                                                                                    </table>
                                                                                </div>
                                                                            </div>

                                                                            <div
                                                                                class="d-flex justify-content-between mt-4">
                                                                                <button type="button"
                                                                                    class="btn btn-outline-secondary"
                                                                                    style="border-radius:12px;font-weight:600;"
                                                                                    onclick="irAlPaso(1)">
                                                                                    <i
                                                                                        class="fa-solid fa-arrow-left me-1"></i>
                                                                                    Anterior
                                                                                </button>
                                                                                <button type="button"
                                                                                    class="btn text-white"
                                                                                    style="background:#8B1419;font-weight:700;border-radius:12px;padding:10px 26px;"
                                                                                    onclick="irAlPaso(3)">
                                                                                    Siguiente: Documentos <i
                                                                                        class="fa-solid fa-arrow-right ms-1"></i>
                                                                                </button>
                                                                            </div>
                                                                </div>

                                                                <%-- ══════════════════════════════════════════════ PASO
                                                                    3: DOCUMENTOS Y REQUISITOS (UPLOAD REAL)
                                                                    ══════════════════════════════════════════════ --%>
                                                                    <div class="form-step-card step-pane"
                                                                        id="paneStep3">
                                                                        <div class="sec-title-icon">
                                                                            <i class="fa-solid fa-folder-open"></i>
                                                                            <div>
                                                                                <h3 id="tituloPaso3">Paso 3: Documentación y Requisitos
                                                                                </h3>
                                                                                <p id="subPaso3">Adjunta los expedientes en formato
                                                                                    PDF, JPG o PNG (máx 10 MB por
                                                                                    archivo). Los requisitos se validan
                                                                                    de acuerdo a las disposiciones
                                                                                    institucionales.</p>
                                                                            </div>
                                                                        </div>

                                                                        <%-- SECCIÓN DE DOCUMENTOS PARA PRIMERA MATRÍCULA --%>
                                                                        <div id="seccionDocsNuevo">
                                                                            <div class="alert alert-info py-2 px-3 mb-4 d-flex align-items-center gap-2"
                                                                                style="border-radius:12px;font-size:0.82rem;">
                                                                                <i
                                                                                    class="fa-solid fa-circle-info fs-5 text-primary"></i>
                                                                                <span><strong>Nota Institucional:</strong>
                                                                                    No se exige certificado de secundaria
                                                                                    como requisito universal para ciclos
                                                                                    auxiliares técnicos. Solo se solicitan
                                                                                    los documentos pertinentes a cada
                                                                                    ciclo.</span>
                                                                            </div>

                                                                        <div class="d-flex flex-column gap-3 mb-4">

                                                                            <%-- Requisito 1: Copia DNI --%>
                                                                                <div
                                                                                    class="border rounded-4 p-3 bg-light">
                                                                                    <div
                                                                                        class="d-flex justify-content-between align-items-center mb-2">
                                                                                        <div>
                                                                                            <span class="fw-bold"
                                                                                                style="font-size:0.88rem;">1.
                                                                                                Copia de DNI / Documento
                                                                                                de Identidad</span>
                                                                                            <span
                                                                                                class="text-danger fw-bold ms-1">*</span>
                                                                                            <div
                                                                                                style="font-size:0.75rem;color:#64748B;">
                                                                                                Copia nítida por ambas
                                                                                                caras del documento
                                                                                                vigente</div>
                                                                                        </div>
                                                                                        <span
                                                                                            class="badge-doc-status status-pendiente"
                                                                                            id="badge_DNI">Pendiente</span>
                                                                                    </div>
                                                                                    <input type="file" name="doc_DNI"
                                                                                        class="form-control"
                                                                                        accept=".pdf,.jpg,.jpeg,.png"
                                                                                        onchange="marcarDocSubido('DNI', this)">
                                                                                </div>

                                                                                <%-- Requisito 2: Ficha de Matrícula
                                                                                    --%>
                                                                                    <div
                                                                                        class="border rounded-4 p-3 bg-light">
                                                                                        <div
                                                                                            class="d-flex justify-content-between align-items-center mb-2">
                                                                                            <div>
                                                                                                <span class="fw-bold"
                                                                                                    style="font-size:0.88rem;">2.
                                                                                                    Ficha de Matrícula
                                                                                                    Firmada</span>
                                                                                                <span
                                                                                                    class="text-danger fw-bold ms-1">*</span>
                                                                                                <div
                                                                                                    style="font-size:0.75rem;color:#64748B;">
                                                                                                    Ficha con firma
                                                                                                    manuscrita o digital
                                                                                                    del estudiante</div>
                                                                                            </div>
                                                                                            <span
                                                                                                class="badge-doc-status status-pendiente"
                                                                                                id="badge_FICHA">Pendiente</span>
                                                                                        </div>
                                                                                        <input type="file"
                                                                                            name="doc_FICHA"
                                                                                            class="form-control"
                                                                                            accept=".pdf,.jpg,.jpeg,.png"
                                                                                            onchange="marcarDocSubido('FICHA', this)">
                                                                                    </div>

                                                                                    <%-- Requisito 3: Fotografía Carné
                                                                                        --%>
                                                                                        <div
                                                                                            class="border rounded-4 p-3 bg-light">
                                                                                            <div
                                                                                                class="d-flex justify-content-between align-items-center mb-2">
                                                                                                <div>
                                                                                                    <span
                                                                                                        class="fw-bold"
                                                                                                        style="font-size:0.88rem;">3.
                                                                                                        Fotografía para
                                                                                                        Registro
                                                                                                        Académico</span>
                                                                                                    <span
                                                                                                        class="text-danger fw-bold ms-1">*</span>
                                                                                                    <div
                                                                                                        style="font-size:0.75rem;color:#64748B;">
                                                                                                        Foto formal
                                                                                                        tamaño carné a
                                                                                                        color con fondo
                                                                                                        blanco</div>
                                                                                                </div>
                                                                                                <span
                                                                                                    class="badge-doc-status status-pendiente"
                                                                                                    id="badge_FOTO">Pendiente</span>
                                                                                            </div>
                                                                                            <input type="file"
                                                                                                name="doc_FOTO"
                                                                                                class="form-control"
                                                                                                accept=".jpg,.jpeg,.png"
                                                                                                onchange="marcarDocSubido('FOTO', this)">
                                                                                        </div>

                                                                                        <%-- Requisito 4: Certificado de
                                                                                            Primaria (Opcional según
                                                                                            ciclo) --%>
                                                                                            <div
                                                                                                class="border rounded-4 p-3 bg-light">
                                                                                                <div
                                                                                                    class="d-flex justify-content-between align-items-center mb-2">
                                                                                                    <div>
                                                                                                        <span
                                                                                                            class="fw-bold"
                                                                                                            style="font-size:0.88rem;">4.
                                                                                                            Certificado
                                                                                                            de Estudios
                                                                                                            Primarios</span>
                                                                                                        <span
                                                                                                            class="badge bg-secondary ms-1"
                                                                                                            style="font-size:0.65rem;">Ciclo
                                                                                                            Técnico</span>
                                                                                                        <div
                                                                                                            style="font-size:0.75rem;color:#64748B;">
                                                                                                            Certificado
                                                                                                            o constancia
                                                                                                            oficial de
                                                                                                            haber
                                                                                                            culminado la
                                                                                                            educación
                                                                                                            primaria
                                                                                                        </div>
                                                                                                    </div>
                                                                                                    <span
                                                                                                        class="badge-doc-status status-pendiente"
                                                                                                        id="badge_PRIM">Pendiente</span>
                                                                                                </div>
                                                                                                <input type="file"
                                                                                                    name="doc_PRIM"
                                                                                                    class="form-control"
                                                                                                    accept=".pdf,.jpg,.jpeg,.png"
                                                                                                    onchange="marcarDocSubido('PRIM', this)">
                                                                                            </div>

                                                                                            <%-- Requisito 5: Documento
                                                                                                Apoderado --%>
                                                                                                <div
                                                                                                    class="border rounded-4 p-3 bg-light">
                                                                                                    <div
                                                                                                        class="d-flex justify-content-between align-items-center mb-2">
                                                                                                        <div>
                                                                                                            <span
                                                                                                                class="fw-bold"
                                                                                                                style="font-size:0.88rem;">5.
                                                                                                                Documentación
                                                                                                                del
                                                                                                                Apoderado
                                                                                                                (si
                                                                                                                aplica)</span>
                                                                                                            <span
                                                                                                                class="badge bg-secondary ms-1"
                                                                                                                style="font-size:0.65rem;">Menores</span>
                                                                                                            <div
                                                                                                                style="font-size:0.75rem;color:#64748B;">
                                                                                                                Copia de
                                                                                                                DNI del
                                                                                                                apoderado
                                                                                                                legal en
                                                                                                                caso de
                                                                                                                postulantes
                                                                                                                menores
                                                                                                                de edad
                                                                                                            </div>
                                                                                                        </div>
                                                                                                        <span
                                                                                                            class="badge-doc-status status-pendiente"
                                                                                                            id="badge_APOD">Pendiente</span>
                                                                                                    </div>
                                                                                                    <input type="file"
                                                                                                        name="doc_APOD"
                                                                                                        class="form-control"
                                                                                                        accept=".pdf,.jpg,.jpeg,.png"
                                                                                                        onchange="marcarDocSubido('APOD', this)">
                                                                                                </div>
                                                                            </div>
                                                                        </div>

                                                                        <%-- SECCIÓN DE DOCUMENTOS PARA RATIFICACIÓN DE MATRÍCULA --%>
                                                                        <div id="seccionDocsRatificacion" style="display:none;" class="d-flex flex-column gap-3 mb-4">
                                                                            <div class="alert alert-success py-3 px-3 d-flex align-items-center gap-3 rounded-4 mb-2">
                                                                                <i class="fa-solid fa-circle-check fs-2 text-success"></i>
                                                                                <div>
                                                                                    <div class="fw-bold" style="font-size:0.9rem;">Expediente Base Registrado en Archivo</div>
                                                                                    <div style="font-size:0.78rem;color:#166534;">Los documentos fundacionales del estudiante regular ya se encuentran archivados y validados institucionalmente. No es necesario volver a solicitarlos.</div>
                                                                                </div>
                                                                            </div>

                                                                            <div class="p-3 bg-white border rounded-4 mb-2">
                                                                                <h6 class="fw-bold mb-2" style="font-size:0.86rem;color:#0F172A;"><i class="fa-solid fa-folder-closed text-primary me-1"></i> Documentos Registrados Previamente</h6>
                                                                                <div class="list-group list-group-flush" style="font-size:0.82rem;">
                                                                                    <div class="list-group-item d-flex justify-content-between align-items-center px-0 py-2">
                                                                                        <div><i class="fa-solid fa-id-card text-muted me-2"></i> Copia de DNI / Documento de Identidad</div>
                                                                                        <span class="badge bg-success-subtle text-success fw-bold"><i class="fa-solid fa-check me-1"></i> Validado en Archivo</span>
                                                                                    </div>
                                                                                    <div class="list-group-item d-flex justify-content-between align-items-center px-0 py-2">
                                                                                        <div><i class="fa-solid fa-certificate text-muted me-2"></i> Certificado de Estudios de Ingreso</div>
                                                                                        <span class="badge bg-success-subtle text-success fw-bold"><i class="fa-solid fa-check me-1"></i> Archivado</span>
                                                                                    </div>
                                                                                    <div class="list-group-item d-flex justify-content-between align-items-center px-0 py-2">
                                                                                        <div><i class="fa-solid fa-image text-muted me-2"></i> Fotografía Digital para Carné</div>
                                                                                        <span class="badge bg-success-subtle text-success fw-bold"><i class="fa-solid fa-check me-1"></i> En Sistema</span>
                                                                                    </div>
                                                                                </div>
                                                                            </div>

                                                                            <%-- Requisito de Ratificación: Ficha de Ratificación --%>
                                                                            <div class="border rounded-4 p-3 bg-light">
                                                                                <div class="d-flex justify-content-between align-items-center mb-2">
                                                                                    <div>
                                                                                        <span class="fw-bold" style="font-size:0.88rem;">1. Ficha de Ratificación y Compromiso de Matrícula</span>
                                                                                        <span class="text-danger fw-bold ms-1">*</span>
                                                                                        <div style="font-size:0.75rem;color:#64748B;">Documento de compromiso y ratificación firmado por el estudiante regular</div>
                                                                                    </div>
                                                                                    <span class="badge-doc-status status-pendiente" id="badge_FICHA_RAT">Pendiente</span>
                                                                                </div>
                                                                                <input type="file" name="doc_FICHA_RAT" class="form-control" accept=".pdf,.jpg,.jpeg,.png" onchange="marcarDocSubido('FICHA_RAT', this)">
                                                                            </div>

                                                                            <%-- Requisito Opcional: Actualización de datos --%>
                                                                            <div class="border rounded-4 p-3 bg-light">
                                                                                <div class="d-flex justify-content-between align-items-center mb-2">
                                                                                    <div>
                                                                                        <span class="fw-bold" style="font-size:0.88rem;">2. Actualización de Datos o Declaración Jurada</span>
                                                                                        <span class="badge bg-secondary ms-1" style="font-size:0.68rem;">Opcional</span>
                                                                                        <div style="font-size:0.75rem;color:#64748B;">Solo en caso de haber variado dirección domiciliaria o teléfono de contacto</div>
                                                                                    </div>
                                                                                    <span class="badge-doc-status status-pendiente" id="badge_ACT_DOC">Opcional</span>
                                                                                </div>
                                                                                <input type="file" name="doc_ACT_DOC" class="form-control" accept=".pdf,.jpg,.jpeg,.png" onchange="marcarDocSubido('ACT_DOC', this)">
                                                                            </div>
                                                                        </div>

                                                                        <div
                                                                            class="d-flex justify-content-between mt-4">
                                                                            <button type="button"
                                                                                class="btn btn-outline-secondary"
                                                                                style="border-radius:12px;font-weight:600;"
                                                                                onclick="irAlPaso(2)">
                                                                                <i
                                                                                    class="fa-solid fa-arrow-left me-1"></i>
                                                                                Anterior
                                                                            </button>
                                                                            <button type="button" class="btn text-white"
                                                                                style="background:#8B1419;font-weight:700;border-radius:12px;padding:10px 26px;"
                                                                                onclick="irAlPaso(4)">
                                                                                Siguiente: Información Económica <i
                                                                                    class="fa-solid fa-arrow-right ms-1"></i>
                                                                            </button>
                                                                        </div>
                                                                    </div>

                                                                    <%-- ══════════════════════════════════════════════
                                                                        PASO 4: INFORMACIÓN ECONÓMICA Y PAGO
                                                                        ══════════════════════════════════════════════
                                                                        --%>
                                                                        <div class="form-step-card step-pane"
                                                                            id="paneStep4">
                                                                            <div class="sec-title-icon">
                                                                                <i class="fa-solid fa-credit-card"></i>
                                                                                <div>
                                                                                    <h3 id="tituloPaso4">Paso 4: Información Económica
                                                                                    </h3>
                                                                                    <p id="subPaso4">Verifica los aranceles
                                                                                        institucionales, descuentos y
                                                                                        registro del comprobante de
                                                                                        pago.</p>
                                                                                </div>
                                                                            </div>

                                                                            <div class="row g-3 mb-4">
                                                                                <div class="col-12 col-md-6">
                                                                                    <label
                                                                                        class="form-label-custom">Concepto
                                                                                        de Pago</label>
                                                                                    <input type="text"
                                                                                        id="inputConceptoPago"
                                                                                        name="conceptoPago"
                                                                                        class="form-ctrl-custom"
                                                                                        value="Matrícula Institucional Regular 2025"
                                                                                        readonly
                                                                                        style="background:#F8FAFC;">
                                                                                </div>
                                                                                <div class="col-12 col-md-3">
                                                                                    <label
                                                                                        class="form-label-custom">Monto
                                                                                        de Inscripción</label>
                                                                                    <input type="text"
                                                                                        id="inputMontoBase" name="monto"
                                                                                        class="form-ctrl-custom"
                                                                                        value="300.00"
                                                                                        onchange="calcularTotalEconomico()">
                                                                                </div>
                                                                                <div class="col-12 col-md-3">
                                                                                    <label
                                                                                        class="form-label-custom">Descuento
                                                                                        / Beca</label>
                                                                                    <input type="text"
                                                                                        id="inputDescuento"
                                                                                        name="descuento"
                                                                                        class="form-ctrl-custom"
                                                                                        value="0.00"
                                                                                        onchange="calcularTotalEconomico()">
                                                                                </div>
                                                                            </div>

                                                                            <div class="row g-3 mb-4">
                                                                                <div class="col-12 col-md-4">
                                                                                    <label
                                                                                        class="form-label-custom">Método
                                                                                        de Pago <span
                                                                                            class="text-danger">*</span></label>
                                                                                    <select id="selMedioPago"
                                                                                        name="medioPago"
                                                                                        class="form-ctrl-custom"
                                                                                        required>
                                                                                        <option
                                                                                            value="Efectivo en Caja">
                                                                                            Efectivo en Caja</option>
                                                                                        <option value="Yape / Plin">Yape
                                                                                            / Plin Institucional
                                                                                            (960762185)</option>
                                                                                        <option
                                                                                            value="Transferencia BCP">
                                                                                            Transferencia BCP</option>
                                                                                        <option
                                                                                            value="Depósito Banco de la Nación">
                                                                                            Depósito Banco de la Nación
                                                                                            (00-381-123456)</option>
                                                                                    </select>
                                                                                </div>
                                                                                <div class="col-12 col-md-4">
                                                                                    <label
                                                                                        class="form-label-custom">Fecha
                                                                                        de Pago</label>
                                                                                    <input type="date" name="fechaPago"
                                                                                        class="form-ctrl-custom"
                                                                                        value="2025-02-15">
                                                                                </div>
                                                                                <div class="col-12 col-md-4">
                                                                                    <label class="form-label-custom">N°
                                                                                        Comprobante / Operación <span
                                                                                            class="text-danger">*</span></label>
                                                                                    <input type="text" id="inputCodOp"
                                                                                        name="codigoOperacion"
                                                                                        class="form-ctrl-custom"
                                                                                        placeholder="Ej. OP-981240"
                                                                                        value="OP-2025-001" required>
                                                                                </div>
                                                                            </div>

                                                                            <div class="row g-3 mb-4">
                                                                                <div class="col-12 col-md-6">
                                                                                    <label
                                                                                        class="form-label-custom">Estado
                                                                                        del Pago</label>
                                                                                    <select name="estadoPago"
                                                                                        class="form-ctrl-custom">
                                                                                        <option value="Pagado">Pagado
                                                                                            (Comprobante verificado)
                                                                                        </option>
                                                                                        <option value="Pendiente">
                                                                                            Pendiente de regularización
                                                                                        </option>
                                                                                        <option value="Exonerado">
                                                                                            Exonerado por Beca
                                                                                            Institucional</option>
                                                                                    </select>
                                                                                </div>
                                                                                <div class="col-12 col-md-6">
                                                                                    <label
                                                                                        class="form-label-custom">Total
                                                                                        Neto a Cancelar</label>
                                                                                    <div class="total-pay-box"
                                                                                        style="margin-top:0;">
                                                                                        <span class="fw-bold"
                                                                                            style="font-size:0.92rem;color:#991B1B;">Total
                                                                                            Liquidado</span>
                                                                                        <span
                                                                                            class="fw-bold fs-5 text-danger"
                                                                                            id="txtTotalNeto">S/
                                                                                            300.00</span>
                                                                                    </div>
                                                                                </div>
                                                                            </div>

                                                                            <div
                                                                                class="d-flex justify-content-between mt-4">
                                                                                <button type="button"
                                                                                    class="btn btn-outline-secondary"
                                                                                    style="border-radius:12px;font-weight:600;"
                                                                                    onclick="irAlPaso(3)">
                                                                                    <i
                                                                                        class="fa-solid fa-arrow-left me-1"></i>
                                                                                    Anterior
                                                                                </button>
                                                                                <button type="button"
                                                                                    class="btn text-white"
                                                                                    style="background:#8B1419;font-weight:700;border-radius:12px;padding:10px 26px;"
                                                                                    onclick="irAlPaso(5)">
                                                                                    Siguiente: Revisión Final <i
                                                                                        class="fa-solid fa-arrow-right ms-1"></i>
                                                                                </button>
                                                                            </div>
                                                                        </div>

                                                                        <%-- ══════════════════════════════════════════════
                                                                            PASO 5: REVISIÓN Y CONFIRMACIÓN
                                                                            ══════════════════════════════════════════════
                                                                            --%>
                                                                            <div class="form-step-card step-pane"
                                                                                id="paneStep5">
                                                                                <div class="sec-title-icon">
                                                                                    <i
                                                                                        class="fa-solid fa-clipboard-check"></i>
                                                                                    <div>
                                                                                        <h3 id="tituloPaso5">Paso 5: Revisión del
                                                                                            Expediente y Confirmación
                                                                                        </h3>
                                                                                        <p id="subPaso5">Comprueba que toda la
                                                                                            información académica,
                                                                                            documentaria y económica sea
                                                                                            verídica antes de emitir la
                                                                                            matrícula.</p>
                                                                                    </div>
                                                                                </div>

                                                                                <div
                                                                                    class="p-3 border rounded-4 bg-light mb-4">
                                                                                    <h5 class="fw-bold text-dark mb-3">
                                                                                        Resumen Consolidado de
                                                                                        Inscripción</h5>
                                                                                    <div class="row g-3">
                                                                                        <div class="col-md-6">
                                                                                            <div class="summary-item">
                                                                                                <label>Estudiante:</label>
                                                                                                <span
                                                                                                    id="revNombre">Sofía
                                                                                                    Rodríguez
                                                                                                    Pérez</span>
                                                                                            </div>
                                                                                            <div class="summary-item">
                                                                                                <label>Documento:</label>
                                                                                                <span id="revDni">DNI
                                                                                                    73456789</span>
                                                                                            </div>
                                                                                            <div class="summary-item">
                                                                                                <label>Modalidad:</label>
                                                                                                <span
                                                                                                    id="revModalidad">Primer
                                                                                                    Ingreso</span>
                                                                                            </div>
                                                                                        </div>
                                                                                        <div class="col-md-6">
                                                                                            <div class="summary-item">
                                                                                                <label>Programa:</label>
                                                                                                <span
                                                                                                    id="revPrograma">Téc.
                                                                                                    Desarrollo de
                                                                                                    Software</span>
                                                                                            </div>
                                                                                            <div class="summary-item">
                                                                                                <label>Periodo:</label>
                                                                                                <span
                                                                                                    id="revPeriodo">2025-Q1</span>
                                                                                            </div>
                                                                                            <div class="summary-item">
                                                                                                <label>Total
                                                                                                    Pago:</label> <span
                                                                                                    class="text-success fw-bold"
                                                                                                    id="revMonto">S/
                                                                                                    300.00
                                                                                                    (Pagado)</span>
                                                                                            </div>
                                                                                        </div>
                                                                                    </div>
                                                                                </div>

                                                                                <div class="mb-4">
                                                                                    <label
                                                                                        class="form-label-custom">Observaciones
                                                                                        Finales de Secretaría</label>
                                                                                    <textarea name="observacion"
                                                                                        class="form-ctrl-custom"
                                                                                        rows="2"
                                                                                        placeholder="Observaciones o notas adicionales del expediente..."></textarea>
                                                                                </div>

                                                                                <div
                                                                                    class="alert alert-success py-3 px-3 d-flex align-items-center gap-3 rounded-4 mb-4">
                                                                                    <i
                                                                                        class="fa-solid fa-circle-check fs-2 text-success"></i>
                                                                                    <div>
                                                                                        <div class="fw-bold"
                                                                                            style="font-size:0.9rem;">
                                                                                            Expediente Listo para
                                                                                            Confirmación</div>
                                                                                        <div
                                                                                            style="font-size:0.78rem;color:#166534;">
                                                                                            Al hacer clic en "Confirmar
                                                                                            y Registrar Matrícula", se
                                                                                            generará automáticamente la
                                                                                            constancia oficial
                                                                                            imprimible en PDF.</div>
                                                                                    </div>
                                                                                </div>

                                                                                <div
                                                                                    class="d-flex justify-content-between align-items-center flex-wrap gap-2 mt-4">
                                                                                    <button type="button"
                                                                                        class="btn btn-outline-secondary"
                                                                                        style="border-radius:12px;font-weight:600;"
                                                                                        onclick="irAlPaso(4)">
                                                                                        <i
                                                                                            class="fa-solid fa-arrow-left me-1"></i>
                                                                                        Anterior
                                                                                    </button>

                                                                                    <div class="d-flex gap-2">
                                                                                        <button type="submit"
                                                                                            onclick="document.getElementById('hiddenEstadoMatricula').value='Borrador'"
                                                                                            class="btn btn-outline-dark"
                                                                                            style="border-radius:12px;font-weight:600;">
                                                                                            <i
                                                                                                class="fa-solid fa-floppy-disk me-1"></i>
                                                                                            Guardar como Borrador
                                                                                        </button>
                                                                                        <button type="submit"
                                                                                            onclick="document.getElementById('hiddenEstadoMatricula').value='En revisión'"
                                                                                            class="btn btn-outline-primary"
                                                                                            style="border-radius:12px;font-weight:600;">
                                                                                            <i
                                                                                                class="fa-solid fa-paper-plane me-1"></i>
                                                                                            Enviar a Revisión
                                                                                        </button>
                                                                                        <button type="submit"
                                                                                            onclick="document.getElementById('hiddenEstadoMatricula').value='Matriculada'"
                                                                                            class="btn text-white"
                                                                                            style="background:#8B1419;border-radius:12px;font-weight:700;padding:10px 26px;">
                                                                                            <i
                                                                                                class="fa-solid fa-check-circle me-1"></i>
                                                                                            <span id="txtBtnConfirmarMatricula">Confirmar Matrícula</span>
                                                                                        </button>
                                                                                    </div>
                                                                                </div>
                                                                            </div>

                                                    </div>

                                                    <%-- ══ COLUMNA DERECHA: RESUMEN LATERAL EN VIVO ══ --%>
                                                        <div class="col-12 col-xl-4">
                                                            <div class="summary-side-card">
                                                                <div
                                                                    class="summary-header d-flex align-items-center gap-3">
                                                                    <img src="${ctx}/assets/images/users/sofia.svg"
                                                                        id="sideAvatarImg" alt="Foto Alumno"
                                                                        class="summary-avatar">
                                                                    <div>
                                                                        <h6 class="fw-bold mb-0" id="sideNombre">Sofía
                                                                            Rodríguez</h6>
                                                                        <span class="badge bg-danger" id="sideTipoBadge"
                                                                            style="font-size:0.68rem;">Primer
                                                                            Ingreso</span>
                                                                    </div>
                                                                </div>

                                                                <div class="summary-item">
                                                                    <label>DNI:</label>
                                                                    <span id="sideDni">73456789</span>
                                                                </div>
                                                                <div class="summary-item">
                                                                    <label>Programa:</label>
                                                                    <span id="sidePrograma">Téc. Software</span>
                                                                </div>
                                                                <div class="summary-item">
                                                                    <label>Periodo:</label>
                                                                    <span id="sidePeriodo">2025-Q1</span>
                                                                </div>
                                                                <div class="summary-item">
                                                                    <label>Ciclo / Turno:</label>
                                                                    <span id="sideTurno">Técnico &bull; Mañana</span>
                                                                </div>
                                                                <div class="summary-item">
                                                                    <label>Documentos:</label>
                                                                    <span id="sideDocCount"
                                                                        class="text-success fw-bold">Validados</span>
                                                                </div>

                                                                <div class="total-pay-box">
                                                                    <span class="fw-bold"
                                                                        style="font-size:0.86rem;color:#991B1B;">Total a
                                                                        Pagar</span>
                                                                    <span class="fw-bold fs-5 text-danger"
                                                                        id="sideTotal">S/ 300.00</span>
                                                                </div>

                                                                <div class="mt-3 p-2 bg-light rounded-3 text-center"
                                                                    style="font-size:0.72rem;color:#64748B;">
                                                                    <i class="fa-solid fa-lock me-1"></i> Proceso
                                                                    validado con SQL Server y auditoría institucional.
                                                                </div>
                                                            </div>
                                                        </div>

                                            </div>
                                        </form>

                    </div>

                    <script>
                        var pasoActual = 1;
                        var tipoMatriculaActiva = 'Primer Ingreso';

                        function marcarError(elementId) {
                            var el = document.getElementById(elementId);
                            if (el) {
                                el.classList.add("is-invalid");
                                el.style.border = "2px solid #DC2626";
                                el.style.backgroundColor = "#FEF2F2";
                                el.focus();
                            }
                        }

                        function limpiarErroresVisuales() {
                            var invalidos = document.querySelectorAll(".is-invalid");
                            invalidos.forEach(function (el) {
                                el.classList.remove("is-invalid");
                                el.style.border = "";
                                el.style.backgroundColor = "";
                            });
                        }

                        function mostrarAlertaValidacion(titulo, mensaje) {
                            if (typeof Swal !== 'undefined') {
                                Swal.fire({
                                    icon: 'warning',
                                    title: titulo,
                                    text: mensaje,
                                    confirmButtonText: 'Completar campo',
                                    confirmButtonColor: '#8B1419'
                                });
                            } else {
                                alert(titulo + ": " + mensaje);
                            }
                        }

                        function validarPasoActual(paso) {
                            limpiarErroresVisuales();

                            if (paso === 1) {
                                if (tipoMatriculaActiva === 'Primer Ingreso') {
                                    var dni = (document.getElementById("inputDni").value || "").trim();
                                    var nom = (document.getElementById("inputNombres").value || "").trim();
                                    var pat = (document.getElementById("inputPaterno").value || "").trim();
                                    var mat = (document.getElementById("inputMaterno").value || "").trim();
                                    var fnac = (document.getElementById("inputFechaNac").value || "").trim();
                                    var tel = (document.getElementById("inputTel").value || "").trim();

                                    if (!dni || dni.length < 8) {
                                        marcarError("inputDni");
                                        mostrarAlertaValidacion("DNI Obligatorio", "Debe ingresar un número de DNI o documento válido de al menos 8 dígitos en el Paso 1.");
                                        return false;
                                    }
                                    if (!nom) {
                                        marcarError("inputNombres");
                                        mostrarAlertaValidacion("Nombres Obligatorios", "Debe ingresar los nombres del estudiante en el Paso 1.");
                                        return false;
                                    }
                                    if (!pat) {
                                        marcarError("inputPaterno");
                                        mostrarAlertaValidacion("Apellido Paterno Obligatorio", "Debe ingresar el apellido paterno del estudiante en el Paso 1.");
                                        return false;
                                    }
                                    if (!mat) {
                                        marcarError("inputMaterno");
                                        mostrarAlertaValidacion("Apellido Materno Obligatorio", "Debe ingresar el apellido materno del estudiante en el Paso 1.");
                                        return false;
                                    }
                                    if (!fnac) {
                                        marcarError("inputFechaNac");
                                        mostrarAlertaValidacion("Fecha de Nacimiento Obligatoria", "Debe ingresar la fecha de nacimiento en el Paso 1.");
                                        return false;
                                    }
                                    if (!tel) {
                                        marcarError("inputTel");
                                        mostrarAlertaValidacion("Teléfono Obligatorio", "Debe ingresar el número de teléfono o celular de contacto en el Paso 1.");
                                        return false;
                                    }
                                } else {
                                    // Ratificación
                                    var idEst = (document.getElementById("hiddenIdEstudianteExistente").value || "").trim();
                                    if (!idEst || idEst === "0" || idEst === "") {
                                        marcarError("inputBuscarEstudiante");
                                        mostrarAlertaValidacion("Estudiante No Seleccionado", "Para continuar con la Ratificación de Matrícula, debe buscar y hacer clic en 'Seleccionar' sobre el estudiante regular.");
                                        return false;
                                    }
                                }
                            } else if (paso === 2) {
                                var prog = document.getElementById("selPrograma").value;
                                if (!prog) {
                                    marcarError("selPrograma");
                                    mostrarAlertaValidacion("Programa Obligatorio", "Debe seleccionar el programa de estudios en el Paso 2.");
                                    return false;
                                }
                                var per = document.getElementById("selPeriodo").value;
                                if (!per) {
                                    marcarError("selPeriodo");
                                    mostrarAlertaValidacion("Periodo Obligatorio", "Debe seleccionar el periodo académico a matricular en el Paso 2.");
                                    return false;
                                }
                                var cursosSeleccionados = document.querySelectorAll(".chk-curso:checked");
                                if (cursosSeleccionados.length === 0) {
                                    mostrarAlertaValidacion("Módulos Obligatorios", "Debe seleccionar al menos un curso o módulo formativo en la tabla para la matrícula.");
                                    return false;
                                }
                            } else if (paso === 4) {
                                var medio = document.getElementById("selMedioPago").value;
                                if (!medio) {
                                    marcarError("selMedioPago");
                                    mostrarAlertaValidacion("Método de Pago Obligatorio", "Debe seleccionar el método de pago registrado en el Paso 4.");
                                    return false;
                                }
                                var monto = parseFloat(document.getElementById("inputMontoBase").value);
                                if (isNaN(monto) || monto < 0) {
                                    marcarError("inputMontoBase");
                                    mostrarAlertaValidacion("Monto Inválido", "Ingrese un monto de matrícula válido en el Paso 4.");
                                    return false;
                                }
                            }
                            return true;
                        }

                        function seleccionarModalidad(tipo) {
                            tipoMatriculaActiva = tipo;
                            document.getElementById("hiddenTipoMatricula").value = tipo;

                            var cardNuevo = document.getElementById("cardTipoNuevo");
                            var cardRatifica = document.getElementById("cardTipoRatifica");
                            var secBuscar = document.getElementById("seccionBuscarEstudiante");
                            var secNuevos = document.getElementById("seccionDatosNuevos");
                            var bannerCont = document.getElementById("bannerContinuidadRatificacion");
                            var docsNuevo = document.getElementById("seccionDocsNuevo");
                            var docsRatifica = document.getElementById("seccionDocsRatificacion");
                            var badgeSide = document.getElementById("sideTipoBadge");

                            if (tipo === 'Ratificacion') {
                                cardNuevo.classList.remove("active");
                                cardRatifica.classList.add("active");
                                secBuscar.style.display = "block";
                                secNuevos.style.display = "none";
                                if (bannerCont) bannerCont.style.display = "block";
                                if (docsNuevo) docsNuevo.style.display = "none";
                                if (docsRatifica) docsRatifica.style.display = "flex";

                                badgeSide.textContent = "Ratificación";
                                badgeSide.className = "badge bg-primary";

                                // Textos del Stepper
                                document.getElementById("txtStep1").innerHTML = "Buscar<br>Estudiante";
                                document.getElementById("txtStep2").innerHTML = "Continuidad<br>Académica";
                                document.getElementById("txtStep3").innerHTML = "Documentos<br>Ratificación";
                                document.getElementById("txtStep4").innerHTML = "Pago<br>Ratificación";
                                document.getElementById("txtStep5").innerHTML = "Confirmar<br>Ratificación";

                                // Títulos de pasos
                                document.getElementById("tituloPaso2").textContent = "Paso 2: Información de Continuidad Académica";
                                document.getElementById("subPaso2").textContent = "Registra la continuidad del estudiante hacia el siguiente periodo y módulos a cursar.";

                                document.getElementById("tituloPaso3").textContent = "Paso 3: Documentación de Ratificación";
                                document.getElementById("subPaso3").textContent = "El expediente base está validado en archivo. Solo presenta el compromiso de ratificación.";

                                document.getElementById("tituloPaso4").textContent = "Paso 4: Pago de Ratificación";
                                document.getElementById("subPaso4").textContent = "Comprueba el arancel institucional de ratificación regular y registra el comprobante.";

                                document.getElementById("tituloPaso5").textContent = "Paso 5: Revisión de Ratificación y Confirmación";
                                document.getElementById("subPaso5").textContent = "Comprueba el historial de continuidad y confirma la ratificación para generar la constancia oficial.";

                                if (document.getElementById("inputConceptoPago")) {
                                    document.getElementById("inputConceptoPago").value = "Ratificación de Matrícula Regular 2025";
                                }
                                if (document.getElementById("inputMontoBase")) {
                                    document.getElementById("inputMontoBase").value = "150.00";
                                }
                                if (document.getElementById("txtBtnConfirmarMatricula")) {
                                    document.getElementById("txtBtnConfirmarMatricula").textContent = "Confirmar Ratificación de Matrícula";
                                }
                            } else {
                                cardNuevo.classList.add("active");
                                cardRatifica.classList.remove("active");
                                secBuscar.style.display = "none";
                                secNuevos.style.display = "block";
                                if (bannerCont) bannerCont.style.display = "none";
                                if (docsNuevo) docsNuevo.style.display = "block";
                                if (docsRatifica) docsRatifica.style.display = "none";

                                badgeSide.textContent = "Primer Ingreso";
                                badgeSide.className = "badge bg-danger";

                                // Textos del Stepper
                                document.getElementById("txtStep1").innerHTML = "Datos<br>Personales";
                                document.getElementById("txtStep2").innerHTML = "Información<br>Académica";
                                document.getElementById("txtStep3").innerHTML = "Documentos<br>&amp; Requisitos";
                                document.getElementById("txtStep4").innerHTML = "Información<br>Económica";
                                document.getElementById("txtStep5").innerHTML = "Revisión<br>&amp; Confirmación";

                                // Títulos de pasos
                                document.getElementById("tituloPaso2").textContent = "Paso 2: Información Académica";
                                document.getElementById("subPaso2").textContent = "Selecciona el programa, ciclo formativo, periodo lectivo y módulos a cursar.";

                                document.getElementById("tituloPaso3").textContent = "Paso 3: Documentación y Requisitos";
                                document.getElementById("subPaso3").textContent = "Adjunta los expedientes en formato PDF, JPG o PNG (máx 10 MB por archivo).";

                                document.getElementById("tituloPaso4").textContent = "Paso 4: Información Económica";
                                document.getElementById("subPaso4").textContent = "Verifica los aranceles institucionales, descuentos y registro del comprobante de pago.";

                                document.getElementById("tituloPaso5").textContent = "Paso 5: Revisión del Expediente y Confirmación";
                                document.getElementById("subPaso5").textContent = "Comprueba que toda la información académica, documentaria y económica sea verídica antes de emitir la matrícula.";

                                if (document.getElementById("inputConceptoPago")) {
                                    document.getElementById("inputConceptoPago").value = "Matrícula Institucional Regular 2025";
                                }
                                if (document.getElementById("inputMontoBase")) {
                                    document.getElementById("inputMontoBase").value = "300.00";
                                }
                                if (document.getElementById("txtBtnConfirmarMatricula")) {
                                    document.getElementById("txtBtnConfirmarMatricula").textContent = "Confirmar Matrícula";
                                }
                            }
                            calcularTotalEconomico();
                            actualizarResumen();
                        }

                        function irAlPaso(n) {
                            if (n < 1 || n > 5) return;
                            if (n === pasoActual) return;

                            // Validación estricta paso a paso al intentar avanzar
                            if (n > pasoActual) {
                                for (var p = pasoActual; p < n; p++) {
                                    if (!validarPasoActual(p)) {
                                        return false;
                                    }
                                }
                            }

                            pasoActual = n;

                            for (var i = 1; i <= 5; i++) {
                                var pane = document.getElementById("paneStep" + i);
                                var node = document.getElementById("node" + i);
                                if (pane) pane.classList.remove("active");
                                if (node) {
                                    node.classList.remove("active");
                                    if (i < n) node.classList.add("completed");
                                    else node.classList.remove("completed");
                                }
                            }

                            var activePane = document.getElementById("paneStep" + n);
                            var activeNode = document.getElementById("node" + n);
                            if (activePane) activePane.classList.add("active");
                            if (activeNode) activeNode.classList.add("active");

                            var progressPct = (n - 1) * 25;
                            document.getElementById("stepProgressLine").style.width = progressPct + "%";
                            actualizarResumen();
                            window.scrollTo({ top: 120, behavior: 'smooth' });
                        }

                        function calcularEdadAuto(fechaNacStr) {
                            if (!fechaNacStr) return;
                            var nac = new Date(fechaNacStr);
                            var hoy = new Date();
                            var edad = hoy.getFullYear() - nac.getFullYear();
                            var m = hoy.getMonth() - nac.getMonth();
                            if (m < 0 || (m === 0 && hoy.getDate() < nac.getDate())) {
                                edad--;
                            }
                            if (edad >= 0) {
                                document.getElementById("inputEdad").value = edad;
                            }
                        }

                        function consultarDniApi(dni) {
                            if (!dni || dni.trim().length < 8) {
                                if (typeof Swal !== 'undefined') {
                                    Swal.fire({
                                        icon: 'warning',
                                        title: 'DNI Requerido',
                                        text: 'Por favor ingresa un número de DNI válido de 8 dígitos para consultar.'
                                    });
                                } else {
                                    alert('Por favor ingresa un número de DNI válido de 8 dígitos.');
                                }
                                return;
                            }
                            dni = dni.trim();
                            var feedback = document.getElementById("dniFeedback");
                            var btn = document.getElementById("btnConsultarDni");
                            var originalBtnHtml = btn ? btn.innerHTML : '';
                            if (btn) {
                                btn.disabled = true;
                                btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin me-1"></i> Consultando...';
                            }
                            if (feedback) {
                                feedback.innerHTML = '<span class="text-primary"><i class="fa-solid fa-spinner fa-spin me-1"></i> Consultando RENIEC / Base de Datos institucional...</span>';
                            }

                            fetch("${ctx}/matricula?accion=consultar_dni&dni=" + encodeURIComponent(dni))
                                .then(function (res) { return res.json(); })
                                .then(function (data) {
                                    if (btn) { btn.disabled = false; btn.innerHTML = originalBtnHtml; }
                                    if (data && data.success) {
                                        if (data.nombres) document.getElementById("inputNombres").value = data.nombres;
                                        if (data.apellidoPaterno) document.getElementById("inputPaterno").value = data.apellidoPaterno;
                                        if (data.apellidoMaterno) document.getElementById("inputMaterno").value = data.apellidoMaterno;
                                        if (data.fechaNacimiento) {
                                            document.getElementById("inputFechaNac").value = data.fechaNacimiento;
                                            calcularEdadAuto(data.fechaNacimiento);
                                        } else if (data.edad) {
                                            document.getElementById("inputEdad").value = data.edad;
                                        }
                                        if (data.sexo) {
                                            var selSexo = document.getElementById("selSexo");
                                            if (selSexo) selSexo.value = data.sexo;
                                        }
                                        if (data.telefono) document.getElementById("inputTel").value = data.telefono;
                                        if (data.email) document.getElementById("inputMail").value = data.email;
                                        if (data.direccion) document.getElementById("inputDireccion").value = data.direccion;
                                        if (data.distrito) document.getElementById("inputDistrito").value = data.distrito;
                                        if (data.provincia) document.getElementById("inputProvincia").value = data.provincia;
                                        if (data.departamento) document.getElementById("inputDpto").value = data.departamento;
                                        if (data.apoderadoNombres && document.querySelector("input[name='apoderadoNombres']")) {
                                            document.querySelector("input[name='apoderadoNombres']").value = data.apoderadoNombres;
                                        }
                                        if (data.apoderadoTelefono && document.querySelector("input[name='apoderadoTelefono']")) {
                                            document.querySelector("input[name='apoderadoTelefono']").value = data.apoderadoTelefono;
                                        }

                                        actualizarResumen();

                                        var origenTxt = (data.origen === 'RENIEC') ? 'RENIEC Oficial' : 'Base de Datos Institucional';
                                        var badgeColor = (data.origen === 'RENIEC') ? 'text-success' : 'text-primary';
                                        if (feedback) {
                                            feedback.innerHTML = '<span class="' + badgeColor + ' fw-bold"><i class="fa-solid fa-circle-check"></i> ' +
                                                (data.nombreCompleto || (data.nombres + ' ' + data.apellidoPaterno)) + ' &bull; Encontrado en ' + origenTxt + '</span>';
                                        }

                                        if (typeof Swal !== 'undefined') {
                                            Swal.fire({
                                                icon: 'success',
                                                title: 'Datos Recuperados (' + origenTxt + ')',
                                                text: (data.nombreCompleto || (data.nombres + ' ' + data.apellidoPaterno)),
                                                timer: 2000,
                                                showConfirmButton: false
                                            });
                                        }
                                    } else {
                                        if (feedback) {
                                            feedback.innerHTML = '<span class="text-warning fw-bold"><i class="fa-solid fa-triangle-exclamation"></i> ' +
                                                (data.mensaje || 'DNI no encontrado. Ingrese los datos manualmente.') + '</span>';
                                        }
                                        if (typeof Swal !== 'undefined') {
                                            Swal.fire({
                                                icon: 'info',
                                                title: 'DNI No Encontrado en RENIEC',
                                                text: (data.mensaje || 'No se obtuvieron datos automáticos para este DNI. Puede ingresar los nombres y apellidos manualmente.'),
                                                confirmButtonText: 'Ingresar datos manualmente',
                                                confirmButtonColor: '#8B1419'
                                            }).then(function () {
                                                var inp = document.getElementById("inputNombres");
                                                if (inp) inp.focus();
                                            });
                                        }
                                    }
                                })
                                .catch(function () {
                                    if (btn) { btn.disabled = false; btn.innerHTML = originalBtnHtml; }
                                    if (feedback) {
                                        feedback.innerHTML = '<span class="text-secondary"><i class="fa-solid fa-info-circle"></i> Ingrese los datos manualmente.</span>';
                                    }
                                });
                        }

                        function validarDniUnico(dni) {
                            if (!dni || dni.length < 8) return;
                            var feedback = document.getElementById("dniFeedback");
                            feedback.innerHTML = '<span class="text-secondary"><i class="fa-solid fa-spinner fa-spin"></i> Validando...</span>';

                            fetch("${ctx}/matricula?accion=validar_dni&dni=" + encodeURIComponent(dni))
                                .then(function (res) { return res.json(); })
                                .then(function (data) {
                                    if (data.existe) {
                                        feedback.innerHTML = '<span class="text-danger fw-bold"><i class="fa-solid fa-triangle-exclamation"></i> Ya registrado: ' + data.nombre + '. Puedes usar "Ratificación" o consultar sus datos.</span>';
                                    } else {
                                        feedback.innerHTML = '<span class="text-success fw-bold"><i class="fa-solid fa-circle-check"></i> DNI disponible para primera matrícula.</span>';
                                    }
                                })
                                .catch(function () {
                                    feedback.innerHTML = '';
                                });
                        }

                        function buscarEstudianteAjax() {
                            var term = document.getElementById("inputBuscarEstudiante").value.trim();
                            if (!term) return;

                            var cont = document.getElementById("resultadosBusqueda");
                            cont.style.display = "block";
                            cont.innerHTML = '<div class="p-3 text-center text-muted"><i class="fa-solid fa-spinner fa-spin me-2"></i> Buscando estudiantes...</div>';

                            fetch("${ctx}/matricula?accion=buscar_estudiante&termino=" + encodeURIComponent(term))
                                .then(function (res) { return res.json(); })
                                .then(function (lista) {
                                    if (!lista || lista.length === 0) {
                                        cont.innerHTML = '<div class="alert alert-warning py-2 px-3 small">No se encontró ningún estudiante con ese criterio.</div>';
                                        return;
                                    }
                                    var html = '<div class="list-group rounded-3 shadow-sm">';
                                    lista.forEach(function (e) {
                                        html += '<button type="button" class="list-group-item list-group-item-action d-flex justify-content-between align-items-center" onclick=\'seleccionarEstudianteEncontrado(' + JSON.stringify(e) + ')\'>' +
                                            '<div><strong>' + e.nombreCompleto + '</strong> &bull; DNI: ' + e.dni + '<div class="small text-muted">' + (e.programaAnterior || 'Sin programa anterior') + '</div></div>' +
                                            '<span class="badge bg-danger rounded-pill">Seleccionar</span>' +
                                            '</button>';
                                    });
                                    html += '</div>';
                                    cont.innerHTML = html;
                                })
                                .catch(function (err) {
                                    cont.innerHTML = '<div class="alert alert-danger py-2 px-3 small">Error en la búsqueda.</div>';
                                });
                        }

                        function seleccionarEstudianteEncontrado(e) {
                            document.getElementById("resultadosBusqueda").style.display = "none";
                            document.getElementById("cardEstudianteSeleccionado").style.display = "block";

                            document.getElementById("hiddenIdEstudianteExistente").value = e.idEstudiante;
                            document.getElementById("hiddenCursosJalados").value = e.cursosJalados;

                            document.getElementById("ratNombreCompleto").textContent = e.nombreCompleto;
                            document.getElementById("ratDni").textContent = "DNI: " + e.dni;
                            document.getElementById("ratProgAnt").textContent = "Programa Ant: " + (e.programaAnterior || "General");

                            if (document.getElementById("ratContNombre")) {
                                document.getElementById("ratContNombre").textContent = e.nombreCompleto;
                            }
                            if (document.getElementById("ratContPrograma")) {
                                document.getElementById("ratContPrograma").textContent = e.programaAnterior || "General";
                            }

                            if (e.cursosJalados > 0) {
                                document.getElementById("ratCondicion").textContent = "⚠️ " + e.cursosJalados + " curso(s) jalados (Requiere recuperación)";
                                document.getElementById("ratCondicion").className = "badge bg-warning text-dark";
                                if (document.getElementById("ratContCondicion")) {
                                    document.getElementById("ratContCondicion").textContent = "⚠️ " + e.cursosJalados + " curso(s) pendientes de recuperación";
                                    document.getElementById("ratContCondicion").className = "badge bg-warning text-dark";
                                }
                            } else {
                                document.getElementById("ratCondicion").textContent = "✅ Estudiante Invicto (0 jalados)";
                                document.getElementById("ratCondicion").className = "badge bg-success";
                                if (document.getElementById("ratContCondicion")) {
                                    document.getElementById("ratContCondicion").textContent = "✅ Estudiante Invicto / Apto para promoción";
                                    document.getElementById("ratContCondicion").className = "badge bg-success";
                                }
                            }

                            // Auto-seleccionar programa anterior en Paso 2
                            if (e.programaAnterior) {
                                var selProg = document.getElementById("selPrograma");
                                if (selProg) {
                                    for (var i = 0; i < selProg.options.length; i++) {
                                        if (selProg.options[i].value.toLowerCase().includes(e.programaAnterior.toLowerCase()) ||
                                            e.programaAnterior.toLowerCase().includes(selProg.options[i].value.toLowerCase())) {
                                            selProg.selectedIndex = i;
                                            filtrarCursosPorPrograma(selProg.value);
                                            break;
                                        }
                                    }
                                }
                            }

                            // Reflejar en el resumen lateral
                            document.getElementById("sideNombre").textContent = e.nombreCompleto;
                            document.getElementById("sideDni").textContent = e.dni;
                            actualizarResumen();

                            // Limpiar cualquier error en buscador
                            var busq = document.getElementById("inputBuscarEstudiante");
                            if (busq) {
                                busq.classList.remove("is-invalid");
                                busq.style.border = "";
                                busq.style.backgroundColor = "";
                            }
                        }

                        function marcarDocSubido(tipo, input) {
                            var badge = document.getElementById("badge_" + tipo);
                            if (!badge) return;
                            if (input.files && input.files.length > 0) {
                                badge.textContent = "Presentado";
                                badge.className = "badge-doc-status status-aprobado";
                            } else {
                                badge.textContent = "Pendiente";
                                badge.className = "badge-doc-status status-pendiente";
                            }
                        }

                        function calcularTotalEconomico() {
                            var base = parseFloat(document.getElementById("inputMontoBase").value) || 300.0;
                            var desc = parseFloat(document.getElementById("inputDescuento").value) || 0.0;
                            var total = Math.max(0, base - desc);
                            var txt = "S/ " + total.toFixed(2);

                            document.getElementById("txtTotalNeto").textContent = txt;
                            document.getElementById("sideTotal").textContent = txt;
                            document.getElementById("revMonto").textContent = txt;
                        }

                        function toggleTodosCursos(master) {
                            var chks = document.querySelectorAll(".curso-row-item:not([style*='display: none']) .chk-curso");
                            chks.forEach(function (c) {
                                c.checked = master.checked;
                            });
                            actualizarCursosSeleccionados();
                        }

                        function actualizarCursosSeleccionados() {
                            var chks = document.querySelectorAll(".curso-row-item:not([style*='display: none']) .chk-curso:checked");
                            var arr = [];
                            var totalCreditos = 0;
                            var totalHoras = 0;
                            chks.forEach(function (c) {
                                arr.push(c.value);
                                totalCreditos += parseInt(c.getAttribute("data-creditos") || 4);
                                totalHoras += parseInt(c.getAttribute("data-horas") || 6);
                            });
                            document.getElementById("hiddenCursosSeleccionados").value = arr.join(",");
                            var txt = chks.length + " curso(s) &bull; " + totalCreditos + " créditos &bull; " + totalHoras + " hrs";
                            var badge = document.getElementById("txtResumenCursos");
                            if (badge) badge.innerHTML = txt;
                        }

                        function filtrarCursosPorPrograma(prog) {
                            var items = document.querySelectorAll(".curso-row-item");
                            var progNorm = (prog || "").trim().toLowerCase();
                            var visibles = 0;
                            items.forEach(function (item) {
                                var p = (item.getAttribute("data-programa") || "").trim().toLowerCase();
                                var chk = item.querySelector(".chk-curso");
                                var coincide = progNorm && p && (p === progNorm || p.includes(progNorm) || progNorm.includes(p));
                                if (!progNorm || coincide) {
                                    item.style.display = "";
                                    if (chk) chk.checked = true;
                                    visibles++;
                                } else {
                                    item.style.display = "none";
                                    if (chk) chk.checked = false;
                                }
                            });
                            var filaVacia = document.getElementById("filaSinCursosPrograma");
                            if (filaVacia) filaVacia.style.display = (visibles === 0) ? "" : "none";
                            var master = document.getElementById("chkMasterCursos");
                            if (master) master.checked = (visibles > 0);
                            actualizarCursosSeleccionados();
                        }

                        function actualizarResumen() {
                            var nombre = "";
                            if (tipoMatriculaActiva === 'Ratificacion') {
                                nombre = document.getElementById("ratNombreCompleto").textContent;
                            } else {
                                var n = document.getElementById("inputNombres").value;
                                var p = document.getElementById("inputPaterno").value;
                                var m = document.getElementById("inputMaterno").value;
                                nombre = (n + " " + p + " " + m).trim() || "Estudiante Nuevo";
                                document.getElementById("sideDni").textContent = document.getElementById("inputDni").value || "—";
                            }

                            document.getElementById("sideNombre").textContent = nombre;
                            document.getElementById("revNombre").textContent = nombre;

                            var prog = document.getElementById("selPrograma").value;
                            var per = document.getElementById("selPeriodo").value;
                            var turno = document.getElementById("selTurno").value;

                            document.getElementById("sidePrograma").textContent = prog;
                            document.getElementById("revPrograma").textContent = prog;
                            document.getElementById("sidePeriodo").textContent = per;
                            document.getElementById("revPeriodo").textContent = per;
                            document.getElementById("sideTurno").textContent = turno;
                        }

                        document.addEventListener("DOMContentLoaded", function () {
                            var selProgInit = document.getElementById("selPrograma");
                            if (selProgInit) {
                                filtrarCursosPorPrograma(selProgInit.value);
                            } else {
                                actualizarCursosSeleccionados();
                            }
                            calcularTotalEconomico();
                            actualizarResumen();

                            // Limpiar estilos de error al escribir o cambiar valores
                            document.addEventListener("input", function (e) {
                                if (e.target && e.target.classList.contains("is-invalid")) {
                                    e.target.classList.remove("is-invalid");
                                    e.target.style.border = "";
                                    e.target.style.backgroundColor = "";
                                }
                            });
                            document.addEventListener("change", function (e) {
                                if (e.target && e.target.classList.contains("is-invalid")) {
                                    e.target.classList.remove("is-invalid");
                                    e.target.style.border = "";
                                    e.target.style.backgroundColor = "";
                                }
                            });

                            var formMat = document.getElementById("formMatricula");
                            if (formMat) {
                                formMat.addEventListener("submit", function (e) {
                                    if (tipoMatriculaActiva === 'Primer Ingreso') {
                                        var dni = (document.getElementById("inputDni").value || "").trim();
                                        var nom = (document.getElementById("inputNombres").value || "").trim();
                                        var pat = (document.getElementById("inputPaterno").value || "").trim();
                                        if (!dni || dni.length < 8) {
                                            e.preventDefault();
                                            irAlPaso(1);
                                            document.getElementById("inputDni").focus();
                                            if (typeof Swal !== 'undefined') {
                                                Swal.fire({ icon: 'warning', title: 'DNI Incompleto', text: 'Por favor ingresa un DNI válido de 8 dígitos en el Paso 1.' });
                                            } else {
                                                alert('Por favor ingresa un DNI válido de 8 dígitos en el Paso 1.');
                                            }
                                            return false;
                                        }
                                        if (!nom || !pat) {
                                            e.preventDefault();
                                            irAlPaso(1);
                                            document.getElementById("inputNombres").focus();
                                            if (typeof Swal !== 'undefined') {
                                                Swal.fire({ icon: 'warning', title: 'Datos Incompletos', text: 'Por favor completa los nombres y apellidos del estudiante en el Paso 1.' });
                                            } else {
                                                alert('Por favor completa los nombres y apellidos del estudiante en el Paso 1.');
                                            }
                                            return false;
                                        }
                                    } else {
                                        var idEst = document.getElementById("hiddenIdEstudianteExistente").value;
                                        if (!idEst || idEst === "0") {
                                            e.preventDefault();
                                            irAlPaso(1);
                                            document.getElementById("inputBuscarEstudiante").focus();
                                            if (typeof Swal !== 'undefined') {
                                                Swal.fire({ icon: 'warning', title: 'Estudiante Requerido', text: 'Para Ratificación debes buscar y seleccionar al estudiante en el Paso 1.' });
                                            } else {
                                                alert('Debes buscar y seleccionar al estudiante en el Paso 1.');
                                            }
                                            return false;
                                        }
                                    }
                                    actualizarCursosSeleccionados();
                                    return true;
                                });
                            }
                        });
                    </script>

                    <%@ include file="/WEB-INF/views/layout/scripts.jspf" %>