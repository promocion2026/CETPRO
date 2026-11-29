<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

            <%@ include file="/WEB-INF/views/layout/head.jspf" %>
                <c:set var="activo" value="matriculas" />
                <%@ include file="/WEB-INF/views/layout/menu.jspf" %>

                    <style>
                        /* ══════════════════════════════════════════════════
       LISTA DE MATRÍCULAS — CETPRO MERCEDES 2025
       Paleta: Rojo #8B1419/#C0141B, Fondo #F4F5F8
       Tipografía: Poppins, Bootstrap 5, FontAwesome 6
    ══════════════════════════════════════════════════ */

                        .lista-mat-container {
                            padding: 24px 32px 60px 32px;
                            background-color: #F4F5F8;
                            min-height: calc(100vh - 70px);
                            font-family: 'Poppins', sans-serif;
                            color: #1E293B;
                        }

                        @media (max-width: 768px) {
                            .lista-mat-container {
                                padding: 14px 10px 40px 10px;
                            }
                        }

                        /* ── Encabezado ── */
                        .lm-page-header {
                            display: flex;
                            justify-content: space-between;
                            align-items: flex-end;
                            margin-bottom: 28px;
                            flex-wrap: wrap;
                            gap: 16px;
                        }

                        .lm-page-title {
                            font-size: 2rem;
                            font-weight: 800;
                            color: #0F172A;
                            letter-spacing: -0.4px;
                            margin-bottom: 4px;
                            line-height: 1.1;
                        }

                        .lm-page-subtitle {
                            font-size: 0.9rem;
                            color: #64748B;
                            font-weight: 400;
                            margin-bottom: 0;
                        }

                        .lm-badge-inst {
                            background: #FFFFFF;
                            border: 1.5px solid #F0DCDC;
                            border-radius: 50px;
                            padding: 9px 22px;
                            font-weight: 700;
                            font-size: 0.82rem;
                            color: #8B1419;
                            box-shadow: 0 2px 10px rgba(139, 20, 25, 0.07);
                            display: inline-flex;
                            align-items: center;
                            gap: 7px;
                            white-space: nowrap;
                        }

                        /* ── KPI Cards ── */
                        .kpi-grid {
                            display: grid;
                            grid-template-columns: repeat(4, 1fr);
                            gap: 16px;
                            margin-bottom: 28px;
                        }

                        @media (max-width: 1100px) {
                            .kpi-grid {
                                grid-template-columns: repeat(2, 1fr);
                            }
                        }

                        @media (max-width: 600px) {
                            .kpi-grid {
                                grid-template-columns: 1fr;
                            }
                        }

                        .kpi-card {
                            background: #FFFFFF;
                            border-radius: 20px;
                            padding: 22px 24px 18px 24px;
                            border: 1px solid #E8EDF4;
                            box-shadow: 0 4px 18px rgba(15, 23, 42, 0.03);
                            display: flex;
                            flex-direction: column;
                            gap: 10px;
                            transition: transform 0.2s ease, box-shadow 0.2s ease;
                            position: relative;
                            overflow: hidden;
                        }

                        .kpi-card::before {
                            content: '';
                            position: absolute;
                            top: 0;
                            left: 0;
                            right: 0;
                            height: 4px;
                            border-radius: 20px 20px 0 0;
                        }

                        .kpi-card.red::before {
                            background: linear-gradient(90deg, #8B1419, #C0141B);
                        }

                        .kpi-card.green::before {
                            background: linear-gradient(90deg, #16A34A, #22C55E);
                        }

                        .kpi-card.amber::before {
                            background: linear-gradient(90deg, #D97706, #F59E0B);
                        }

                        .kpi-card.dark::before {
                            background: linear-gradient(90deg, #1E293B, #475569);
                        }

                        .kpi-card:hover {
                            transform: translateY(-3px);
                            box-shadow: 0 10px 28px rgba(15, 23, 42, 0.07);
                        }

                        .kpi-top {
                            display: flex;
                            align-items: center;
                            justify-content: space-between;
                        }

                        .kpi-label {
                            font-size: 0.7rem;
                            font-weight: 700;
                            letter-spacing: 0.8px;
                            text-transform: uppercase;
                            color: #64748B;
                        }

                        .kpi-icon-box {
                            width: 36px;
                            height: 36px;
                            border-radius: 10px;
                            display: flex;
                            align-items: center;
                            justify-content: center;
                            font-size: 1rem;
                        }

                        .kpi-card.red .kpi-icon-box {
                            background: #FEE2E2;
                            color: #8B1419;
                        }

                        .kpi-card.green .kpi-icon-box {
                            background: #DCFCE7;
                            color: #16A34A;
                        }

                        .kpi-card.amber .kpi-icon-box {
                            background: #FEF3C7;
                            color: #D97706;
                        }

                        .kpi-card.dark .kpi-icon-box {
                            background: #F1F5F9;
                            color: #1E293B;
                        }

                        .kpi-value {
                            font-size: 2.1rem;
                            font-weight: 800;
                            color: #0F172A;
                            line-height: 1.1;
                        }

                        .kpi-trend {
                            font-size: 0.75rem;
                            font-weight: 600;
                            color: #64748B;
                            display: flex;
                            align-items: center;
                            gap: 4px;
                        }

                        .kpi-trend.up {
                            color: #16A34A;
                        }

                        /* ── Toolbar ── */
                        .lm-toolbar {
                            background: #FFFFFF;
                            border: 1px solid #E8EDF4;
                            border-radius: 18px;
                            padding: 16px 20px;
                            margin-bottom: 20px;
                            display: flex;
                            align-items: center;
                            gap: 12px;
                            flex-wrap: wrap;
                            box-shadow: 0 2px 12px rgba(15, 23, 42, 0.03);
                        }

                        .lm-search-wrap {
                            position: relative;
                            flex: 1;
                            min-width: 200px;
                        }

                        .lm-search-icon {
                            position: absolute;
                            left: 14px;
                            top: 50%;
                            transform: translateY(-50%);
                            color: #94A3B8;
                            font-size: 0.9rem;
                            pointer-events: none;
                        }

                        .lm-search-input {
                            width: 100%;
                            padding: 10px 14px 10px 38px;
                            border: 1.5px solid #E2E8F0;
                            border-radius: 50px;
                            font-size: 0.88rem;
                            font-family: 'Poppins', sans-serif;
                            color: #1E293B;
                            background: #F8FAFC;
                            outline: none;
                            transition: border-color 0.2s ease, box-shadow 0.2s ease;
                        }

                        .lm-search-input:focus {
                            border-color: #8B1419;
                            box-shadow: 0 0 0 3px rgba(139, 20, 25, 0.1);
                            background: #FFFFFF;
                        }

                        .lm-filter-select {
                            padding: 9px 14px;
                            border: 1.5px solid #E2E8F0;
                            border-radius: 50px;
                            font-size: 0.84rem;
                            font-family: 'Poppins', sans-serif;
                            color: #475569;
                            background: #F8FAFC;
                            outline: none;
                            cursor: pointer;
                            transition: border-color 0.2s ease;
                            min-width: 140px;
                        }

                        .lm-filter-select:focus {
                            border-color: #8B1419;
                            background: #FFFFFF;
                        }

                        .lm-btn-nueva {
                            background: linear-gradient(135deg, #8B1419, #C0141B);
                            color: #FFFFFF;
                            border: none;
                            border-radius: 50px;
                            padding: 11px 24px;
                            font-size: 0.88rem;
                            font-weight: 700;
                            font-family: 'Poppins', sans-serif;
                            cursor: pointer;
                            display: inline-flex;
                            align-items: center;
                            gap: 7px;
                            text-decoration: none;
                            transition: all 0.25s ease;
                            box-shadow: 0 4px 14px rgba(139, 20, 25, 0.3);
                            white-space: nowrap;
                        }

                        .lm-btn-nueva:hover {
                            background: linear-gradient(135deg, #741014, #A81117);
                            transform: translateY(-2px);
                            box-shadow: 0 6px 20px rgba(116, 16, 20, 0.4);
                            color: #FFFFFF;
                        }

                        /* ── Layout principal 2 columnas ── */
                        .lm-body-grid {
                            display: grid;
                            grid-template-columns: 1fr 360px;
                            gap: 20px;
                            align-items: start;
                        }

                        @media (max-width: 1200px) {
                            .lm-body-grid {
                                grid-template-columns: 1fr;
                            }
                        }

                        /* ── Card contenedor (tabla y panel) ── */
                        .lm-card {
                            background: #FFFFFF;
                            border: 1px solid #E8EDF4;
                            border-radius: 20px;
                            box-shadow: 0 4px 20px rgba(15, 23, 42, 0.035);
                            overflow: hidden;
                        }

                        .lm-card-header {
                            display: flex;
                            align-items: center;
                            justify-content: space-between;
                            padding: 20px 24px 16px 24px;
                            border-bottom: 1px solid #F1F5F9;
                            flex-wrap: wrap;
                            gap: 10px;
                        }

                        .lm-card-title {
                            font-size: 1.08rem;
                            font-weight: 700;
                            color: #0F172A;
                            display: flex;
                            align-items: center;
                            gap: 10px;
                            margin: 0;
                        }

                        .lm-card-title-icon {
                            width: 36px;
                            height: 36px;
                            background: #FEE2E2;
                            color: #8B1419;
                            border-radius: 10px;
                            display: flex;
                            align-items: center;
                            justify-content: center;
                            font-size: 0.95rem;
                        }

                        .lm-counter-badge {
                            background: #F1F5F9;
                            border: 1px solid #E2E8F0;
                            border-radius: 50px;
                            padding: 4px 14px;
                            font-size: 0.78rem;
                            font-weight: 600;
                            color: #64748B;
                        }

                        /* ── Tabla de Matrículas ── */
                        .lm-table-wrap {
                            overflow-x: auto;
                        }

                        .lm-table {
                            width: 100%;
                            border-collapse: collapse;
                            font-size: 0.875rem;
                        }

                        .lm-table thead tr {
                            background: #F8FAFC;
                        }

                        .lm-table th {
                            padding: 13px 18px;
                            font-size: 0.7rem;
                            font-weight: 700;
                            color: #64748B;
                            letter-spacing: 0.7px;
                            text-transform: uppercase;
                            border-bottom: 1px solid #F1F5F9;
                            white-space: nowrap;
                        }

                        .lm-table td {
                            padding: 14px 18px;
                            border-bottom: 1px solid #F8FAFC;
                            vertical-align: middle;
                            color: #1E293B;
                        }

                        .lm-table tbody tr {
                            transition: background 0.15s ease;
                        }

                        .lm-table tbody tr:hover {
                            background: #FAFBFF;
                        }

                        .lm-table tbody tr:last-child td {
                            border-bottom: none;
                        }

                        /* Estudiante cell */
                        .est-cell {
                            display: flex;
                            align-items: center;
                            gap: 12px;
                        }

                        .est-avatar {
                            width: 40px;
                            height: 40px;
                            border-radius: 50%;
                            object-fit: cover;
                            border: 2px solid #F1F5F9;
                            flex-shrink: 0;
                        }

                        .est-name {
                            font-weight: 600;
                            color: #0F172A;
                            font-size: 0.88rem;
                            line-height: 1.2;
                        }

                        .est-code {
                            font-size: 0.72rem;
                            color: #94A3B8;
                            font-weight: 500;
                        }

                        /* Programa */
                        .prog-tag {
                            display: inline-flex;
                            align-items: center;
                            gap: 5px;
                            background: #EFF6FF;
                            color: #1D4ED8;
                            border: 1px solid #DBEAFE;
                            border-radius: 8px;
                            padding: 4px 10px;
                            font-size: 0.75rem;
                            font-weight: 600;
                            max-width: 180px;
                            white-space: nowrap;
                            overflow: hidden;
                            text-overflow: ellipsis;
                        }

                        /* Periodo */
                        .periodo-pill {
                            background: #F1F5F9;
                            color: #475569;
                            border-radius: 50px;
                            padding: 4px 12px;
                            font-size: 0.75rem;
                            font-weight: 700;
                            display: inline-block;
                            white-space: nowrap;
                        }

                        /* Monto */
                        .monto-cell {
                            font-weight: 700;
                            color: #0F172A;
                            font-size: 0.9rem;
                        }

                        /* Estado badges */
                        .est-badge {
                            display: inline-flex;
                            align-items: center;
                            gap: 6px;
                            border-radius: 50px;
                            padding: 5px 13px;
                            font-size: 0.75rem;
                            font-weight: 700;
                            white-space: nowrap;
                        }

                        .est-badge .dot {
                            width: 7px;
                            height: 7px;
                            border-radius: 50%;
                            flex-shrink: 0;
                        }

                        .est-badge.completada {
                            background: #DCFCE7;
                            color: #15803D;
                        }

                        .est-badge.completada .dot {
                            background: #16A34A;
                        }

                        .est-badge.pendiente {
                            background: #FEF3C7;
                            color: #B45309;
                        }

                        .est-badge.pendiente .dot {
                            background: #F59E0B;
                        }

                        .est-badge.en-proceso {
                            background: #EFF6FF;
                            color: #1D4ED8;
                        }

                        .est-badge.en-proceso .dot {
                            background: #3B82F6;
                        }

                        .est-badge.cancelada {
                            background: #FEF2F2;
                            color: #C0141B;
                        }

                        .est-badge.cancelada .dot {
                            background: #EF4444;
                        }

                        /* Botón acción */
                        .btn-ver-detalle {
                            display: inline-flex;
                            align-items: center;
                            gap: 5px;
                            background: none;
                            border: 1.5px solid #E2E8F0;
                            border-radius: 50px;
                            padding: 6px 14px;
                            font-size: 0.78rem;
                            font-weight: 600;
                            color: #475569;
                            cursor: pointer;
                            transition: all 0.2s ease;
                            font-family: 'Poppins', sans-serif;
                        }

                        .btn-ver-detalle:hover {
                            background: #FEE2E2;
                            border-color: #8B1419;
                            color: #8B1419;
                        }

                        /* Fila vacía */
                        .empty-row td {
                            padding: 48px 24px;
                            text-align: center;
                            color: #94A3B8;
                        }

                        .empty-icon {
                            font-size: 2.5rem;
                            display: block;
                            margin-bottom: 12px;
                            opacity: 0.4;
                        }

                        /* ── Panel Lateral Derecho ── */
                        .lm-panel-right {
                            display: flex;
                            flex-direction: column;
                            gap: 16px;
                        }

                        /* Vencimientos */
                        .venc-item {
                            display: flex;
                            align-items: center;
                            justify-content: space-between;
                            padding: 14px 20px;
                            border-radius: 14px;
                            border: 1px solid #E8EDF4;
                            background: #FAFBFF;
                            gap: 12px;
                            transition: background 0.15s ease;
                        }

                        .venc-item:hover {
                            background: #F1F5F9;
                        }

                        .venc-item.alerta-venc {
                            border-color: #FCA5A5;
                            background: #FFF5F5;
                        }

                        .venc-item.urgente-venc {
                            border-color: #FCD34D;
                            background: #FFFBEB;
                        }

                        .venc-title {
                            font-size: 0.88rem;
                            font-weight: 700;
                            color: #0F172A;
                            margin-bottom: 2px;
                        }

                        .venc-title.rojo {
                            color: #C0141B;
                        }

                        .venc-sub {
                            font-size: 0.75rem;
                            color: #64748B;
                        }

                        .venc-fecha-pill {
                            font-size: 0.72rem;
                            font-weight: 700;
                            border-radius: 50px;
                            padding: 4px 12px;
                            white-space: nowrap;
                            flex-shrink: 0;
                        }

                        .venc-fecha-pill.rojo {
                            background: #FEE2E2;
                            color: #C0141B;
                        }

                        .venc-fecha-pill.verde {
                            background: #DCFCE7;
                            color: #15803D;
                        }

                        .venc-fecha-pill.gris {
                            background: #F1F5F9;
                            color: #64748B;
                        }

                        /* Accesos Rápidos */
                        .acceso-btn {
                            display: flex;
                            align-items: center;
                            gap: 12px;
                            padding: 13px 16px;
                            background: #F8FAFC;
                            border: 1.5px solid #E2E8F0;
                            border-radius: 14px;
                            text-decoration: none;
                            color: #1E293B;
                            transition: all 0.2s ease;
                            font-size: 0.87rem;
                            font-weight: 600;
                        }

                        .acceso-btn:hover {
                            background: #FEE2E2;
                            border-color: #8B1419;
                            color: #8B1419;
                        }

                        .acceso-icon {
                            width: 36px;
                            height: 36px;
                            border-radius: 10px;
                            display: flex;
                            align-items: center;
                            justify-content: center;
                            font-size: 0.95rem;
                            flex-shrink: 0;
                            background: #FFFFFF;
                            border: 1px solid #E2E8F0;
                            color: #8B1419;
                        }

                        /* ── MODAL DETALLE MODERNO ── */
                        .modal-det .modal-content {
                            border: none;
                            border-radius: 24px;
                            box-shadow: 0 20px 60px rgba(15, 23, 42, 0.18);
                            overflow: hidden;
                        }

                        .modal-det .modal-header {
                            background: linear-gradient(135deg, #1E2333 0%, #141721 60%, #8B1419 100%);
                            color: #FFFFFF;
                            border: none;
                            padding: 22px 28px;
                            position: relative;
                        }

                        .modal-det .modal-title {
                            font-size: 1.1rem;
                            font-weight: 700;
                            display: flex;
                            align-items: center;
                            gap: 10px;
                        }

                        .modal-det .btn-close {
                            filter: invert(1);
                            opacity: 0.7;
                        }

                        .modal-det .modal-body {
                            padding: 28px;
                        }

                        .modal-student-header {
                            display: flex;
                            align-items: center;
                            gap: 16px;
                            margin-bottom: 24px;
                            padding-bottom: 20px;
                            border-bottom: 1px solid #F1F5F9;
                        }

                        .modal-avatar {
                            width: 68px;
                            height: 68px;
                            border-radius: 50%;
                            object-fit: cover;
                            border: 3px solid #FEE2E2;
                            box-shadow: 0 4px 14px rgba(139, 20, 25, 0.15);
                            flex-shrink: 0;
                        }

                        .modal-student-name {
                            font-size: 1.25rem;
                            font-weight: 800;
                            color: #0F172A;
                            margin-bottom: 2px;
                        }

                        .modal-student-sub {
                            font-size: 0.82rem;
                            color: #64748B;
                        }

                        .modal-info-grid {
                            display: grid;
                            grid-template-columns: 1fr 1fr;
                            gap: 16px;
                            margin-bottom: 20px;
                        }

                        @media (max-width: 480px) {
                            .modal-info-grid {
                                grid-template-columns: 1fr;
                            }
                        }

                        .modal-info-item {
                            background: #F8FAFC;
                            border: 1px solid #E8EDF4;
                            border-radius: 14px;
                            padding: 14px 16px;
                        }

                        .modal-info-label {
                            font-size: 0.7rem;
                            font-weight: 700;
                            color: #94A3B8;
                            text-transform: uppercase;
                            letter-spacing: 0.6px;
                            margin-bottom: 4px;
                        }

                        .modal-info-value {
                            font-size: 0.95rem;
                            font-weight: 700;
                            color: #0F172A;
                        }

                        .modal-info-value.red {
                            color: #8B1419;
                        }

                        .modal-footer-custom {
                            display: flex;
                            gap: 10px;
                            padding: 16px 28px;
                            border-top: 1px solid #F1F5F9;
                            justify-content: flex-end;
                            flex-wrap: wrap;
                        }

                        .btn-modal-cerrar {
                            background: #F1F5F9;
                            color: #475569;
                            border: none;
                            border-radius: 50px;
                            padding: 10px 24px;
                            font-size: 0.88rem;
                            font-weight: 600;
                            font-family: 'Poppins', sans-serif;
                            cursor: pointer;
                            transition: all 0.2s ease;
                        }

                        .btn-modal-cerrar:hover {
                            background: #E2E8F0;
                        }

                        .btn-modal-imprimir {
                            background: linear-gradient(135deg, #8B1419, #C0141B);
                            color: #FFFFFF;
                            border: none;
                            border-radius: 50px;
                            padding: 10px 24px;
                            font-size: 0.88rem;
                            font-weight: 600;
                            font-family: 'Poppins', sans-serif;
                            cursor: pointer;
                            transition: all 0.25s ease;
                            display: inline-flex;
                            align-items: center;
                            gap: 7px;
                            box-shadow: 0 4px 12px rgba(139, 20, 25, 0.3);
                        }

                        .btn-modal-imprimir:hover {
                            background: linear-gradient(135deg, #741014, #A81117);
                            transform: translateY(-1px);
                            color: #FFFFFF;
                        }

                        /* Flash mensaje exito */
                        .lm-flash-success {
                            background: #DCFCE7;
                            border: 1px solid #BBF7D0;
                            border-radius: 14px;
                            padding: 14px 20px;
                            display: flex;
                            align-items: center;
                            gap: 12px;
                            margin-bottom: 20px;
                            font-size: 0.88rem;
                            font-weight: 600;
                            color: #15803D;
                            animation: slideInDown 0.4s ease-out;
                        }

                        @keyframes slideInDown {
                            from {
                                opacity: 0;
                                transform: translateY(-12px);
                            }

                            to {
                                opacity: 1;
                                transform: translateY(0);
                            }
                        }
                    </style>

                    <div class="lista-mat-container">

                        <%-- Flash se muestra globalmente vía SweetAlert2 desde scripts.jspf --%>

                            <%-- ── ENCABEZADO ── --%>
                                <div class="lm-page-header">
                                    <div>
                                        <h1 class="lm-page-title">
                                            <i class="fa-solid fa-graduation-cap me-2"
                                                style="color:#8B1419;font-size:1.6rem;vertical-align:middle;"></i>
                                            Gestión de Matrículas
                                        </h1>
                                        <p class="lm-page-subtitle">Administración de inscripciones y control de
                                            programas técnicos — CETPRO Nuestra Señora de las Mercedes</p>
                                    </div>
                                    <div>
                                        <span class="lm-badge-inst">
                                            <i class="fa-solid fa-shield-halved"></i>
                                            Sistema Institucional &bull; 2025
                                        </span>
                                    </div>
                                </div>

                                <%-- ── KPI CARDS ── --%>
                                    <div class="kpi-grid">
                                        <div class="kpi-card red">
                                            <div class="kpi-top">
                                                <span class="kpi-label">Total Matrículas</span>
                                                <div class="kpi-icon-box"><i class="fa-solid fa-users-line"></i></div>
                                            </div>
                                            <div class="kpi-value">
                                                <c:out value="${totalMatriculas != null ? totalMatriculas : 0}" />
                                            </div>
                                            <div class="kpi-trend up"><i class="fa-solid fa-database"></i> Registradas en sistema</div>
                                        </div>

                                        <div class="kpi-card green">
                                            <div class="kpi-top">
                                                <span class="kpi-label">Activas / Completadas</span>
                                                <div class="kpi-icon-box"><i class="fa-solid fa-circle-check"></i></div>
                                            </div>
                                            <div class="kpi-value">
                                                <c:out value="${completadas != null ? completadas : 0}" />
                                            </div>
                                            <div class="kpi-trend up"><i class="fa-solid fa-circle-check"></i> Matrículas vigentes</div>
                                        </div>

                                        <div class="kpi-card amber">
                                            <div class="kpi-top">
                                                <span class="kpi-label">Pendientes</span>
                                                <div class="kpi-icon-box"><i class="fa-solid fa-clock"></i></div>
                                            </div>
                                            <div class="kpi-value">
                                                <c:out value="${pendientes != null ? pendientes : 0}" />
                                            </div>
                                            <div class="kpi-trend"><i class="fa-solid fa-triangle-exclamation"></i>
                                                Requieren atención</div>
                                        </div>

                                        <div class="kpi-card dark">
                                            <div class="kpi-top">
                                                <span class="kpi-label">Monto Recaudado</span>
                                                <div class="kpi-icon-box"><i class="fa-solid fa-sack-dollar"></i></div>
                                            </div>
                                            <div class="kpi-value">
                                                <c:out value="${montoTotal != null ? montoTotal : 'S/ 0.00'}" />
                                            </div>
                                            <div class="kpi-trend"><i class="fa-solid fa-receipt"></i> Pagos registrados</div>
                                        </div>
                                    </div>

                                    <%-- ── TOOLBAR ── --%>
                                        <div class="lm-toolbar">
                                            <div class="lm-search-wrap">
                                                <i class="fa-solid fa-magnifying-glass lm-search-icon"></i>
                                                <input type="text" id="filtroBuscar" class="lm-search-input"
                                                    placeholder="Buscar por nombre, DNI o programa..." value="${q}">
                                            </div>

                                            <select id="filtroPeriodo" class="lm-filter-select">
                                                <option value="">Todos los periodos</option>
                                                <c:forEach var="per" items="${listaPeriodosFiltro}">
                                                    <option value="${per.codigo}" ${periodoSeleccionado == per.codigo ? 'selected' : ''}>
                                                        <c:out value="${per.codigo}" /> (<c:out value="${per.nombre}" />)
                                                    </option>
                                                </c:forEach>
                                            </select>

                                            <select id="filtroPrograma" class="lm-filter-select">
                                                <option value="">Todos los programas</option>
                                                <c:forEach var="prog" items="${listaProgramasFiltro}">
                                                    <option value="${prog.nombre}" ${programaSeleccionado == prog.nombre ? 'selected' : ''}>
                                                        <c:out value="${prog.nombre}" />
                                                    </option>
                                                </c:forEach>
                                            </select>

                                            <select id="filtroEstado" class="lm-filter-select">
                                                <option value="">Todos los estados</option>
                                                <option value="Activa" ${estadoSeleccionado=='Activa'
                                                    ? 'selected' : '' }>Activa</option>
                                                <option value="Completada" ${estadoSeleccionado=='Completada'
                                                    ? 'selected' : '' }>Completada</option>
                                                <option value="Pendiente" ${estadoSeleccionado=='Pendiente' ? 'selected'
                                                    : '' }>Pendiente</option>
                                                <option value="En Proceso" ${estadoSeleccionado=='En Proceso'
                                                    ? 'selected' : '' }>En Proceso</option>
                                                <option value="Cancelada" ${estadoSeleccionado=='Cancelada' ? 'selected'
                                                    : '' }>Cancelada</option>
                                                <option value="Retirada" ${estadoSeleccionado=='Retirada' ? 'selected'
                                                    : '' }>Retirada</option>
                                            </select>

                                            <button type="button" id="btnLimpiarFiltros" class="btn btn-outline-secondary"
                                                style="border-radius:12px;font-size:0.84rem;font-weight:600;padding:10px 14px;"
                                                title="Limpiar búsqueda y filtros">
                                                <i class="fa-solid fa-rotate-left"></i> Limpiar
                                            </button>

                                            <a href="${ctx}/matricula?accion=nueva" class="lm-btn-nueva">
                                                <i class="fa-solid fa-plus"></i> Nueva Matrícula
                                            </a>
                                        </div>

                                        <%-- ── BODY: TABLA + PANEL ── --%>
                                            <div class="lm-body-grid">

                                                <%-- ── TABLA DE INSCRIPCIONES ── --%>
                                                    <div class="lm-card">
                                                        <div class="lm-card-header">
                                                            <h2 class="lm-card-title">
                                                                <div class="lm-card-title-icon"><i
                                                                        class="fa-solid fa-list-ul"></i></div>
                                                                Inscripciones Recientes
                                                            </h2>
                                                            <span class="lm-counter-badge" id="contadorRegistros">
                                                                <i class="fa-solid fa-database me-1"></i>
                                                                Mostrando ${totalRegistros != null ? totalRegistros :
                                                                fn:length(matriculas)} registros
                                                            </span>
                                                        </div>

                                                        <div class="lm-table-wrap">
                                                            <table class="lm-table" id="tablaMatriculas">
                                                                <thead>
                                                                    <tr>
                                                                        <th><i class="fa-solid fa-user me-1"></i>
                                                                            Estudiante</th>
                                                                        <th><i class="fa-solid fa-book me-1"></i>
                                                                            Programa Técnico</th>
                                                                        <th><i class="fa-solid fa-calendar me-1"></i>
                                                                            Periodo</th>
                                                                        <th><i class="fa-solid fa-clock me-1"></i> Fecha
                                                                        </th>
                                                                        <th><i class="fa-solid fa-sack-dollar me-1"></i>
                                                                            Monto</th>
                                                                        <th><i class="fa-solid fa-circle-dot me-1"></i>
                                                                            Estado</th>
                                                                        <th style="text-align:right;">Acción</th>
                                                                    </tr>
                                                                </thead>
                                                                <tbody>
                                                                    <c:forEach var="item" items="${matriculas}">
                                                                        <tr class="fila-matricula"
                                                                            data-id="${item.id}"
                                                                            data-dni="${fn:toLowerCase(item.dni)}"
                                                                            data-dni-raw="${fn:escapeXml(item.dni)}"
                                                                            data-estudiante="${fn:toLowerCase(item.estudiante)}"
                                                                            data-estudiante-raw="${fn:escapeXml(item.estudiante)}"
                                                                            data-programa="${fn:toLowerCase(item.programa)}"
                                                                            data-programa-raw="${fn:escapeXml(item.programa)}"
                                                                            data-periodo="${fn:escapeXml(item.periodo)}"
                                                                            data-fecha="${fn:escapeXml(item.fechaTexto)}"
                                                                            data-monto="${fn:escapeXml(item.monto)}"
                                                                            data-estado="${fn:escapeXml(item.estado)}"
                                                                            data-clase-estado="${fn:escapeXml(item.claseEstado)}"
                                                                            data-avatar="${fn:escapeXml(item.avatar)}">

                                                                            <%-- Estudiante --%>
                                                                                <td>
                                                                                    <div class="est-cell">
                                                                                        <img src="${ctx}/assets/images/users/${item.avatar}"
                                                                                            alt="${item.estudiante}"
                                                                                            class="est-avatar"
                                                                                            onerror="this.src='${ctx}/assets/images/users/admin_avatar.svg'">
                                                                                        <div>
                                                                                            <div class="est-name">
                                                                                                <c:out
                                                                                                    value="${item.estudiante}" />
                                                                                            </div>
                                                                                            <div class="est-code">
                                                                                                <c:choose>
                                                                                                    <c:when test="${not empty item.dni}">
                                                                                                        DNI: <c:out value="${item.dni}" />
                                                                                                    </c:when>
                                                                                                    <c:otherwise>
                                                                                                        MAT-<c:out value="${item.id}" />
                                                                                                    </c:otherwise>
                                                                                                </c:choose>
                                                                                            </div>
                                                                                        </div>
                                                                                    </div>
                                                                                </td>

                                                                                <%-- Programa --%>
                                                                                    <td>
                                                                                        <span class="prog-tag"
                                                                                            title="${item.programa}">
                                                                                            <i class="fa-solid fa-microchip"
                                                                                                style="font-size:0.65rem;"></i>
                                                                                            <c:out
                                                                                                value="${item.programa}" />
                                                                                        </span>
                                                                                    </td>

                                                                                    <%-- Periodo --%>
                                                                                        <td><span class="periodo-pill">
                                                                                                <c:out
                                                                                                    value="${item.periodo}" />
                                                                                            </span></td>

                                                                                        <%-- Fecha --%>
                                                                                            <td
                                                                                                style="color:#64748B;font-size:0.82rem;">
                                                                                                <c:out
                                                                                                    value="${item.fechaTexto}" />
                                                                                            </td>

                                                                                            <%-- Monto --%>
                                                                                                <td><span
                                                                                                        class="monto-cell">
                                                                                                        <c:out
                                                                                                            value="${item.monto}" />
                                                                                                    </span></td>

                                                                                                <%-- Estado --%>
                                                                                                    <td>
                                                                                                        <c:choose>
                                                                                                            <c:when
                                                                                                                test="${item.estado == 'Activa' || item.estado == 'Matriculada'}">
                                                                                                                <span
                                                                                                                    class="est-badge completada"><span
                                                                                                                        class="dot"></span><c:out
                                                                                                                        value="${item.estado}" /></span>
                                                                                                            </c:when>
                                                                                                            <c:when
                                                                                                                test="${item.estado == 'Completada'}">
                                                                                                                <span
                                                                                                                    class="est-badge completada"><span
                                                                                                                        class="dot"></span>Completada</span>
                                                                                                            </c:when>
                                                                                                            <c:when
                                                                                                                test="${item.estado == 'Pendiente'}">
                                                                                                                <span
                                                                                                                    class="est-badge pendiente"><span
                                                                                                                        class="dot"></span>Pendiente</span>
                                                                                                            </c:when>
                                                                                                            <c:when
                                                                                                                test="${item.estado == 'En Proceso'}">
                                                                                                                <span
                                                                                                                    class="est-badge en-proceso"><span
                                                                                                                        class="dot"></span>En
                                                                                                                    Proceso</span>
                                                                                                            </c:when>
                                                                                                            <c:otherwise>
                                                                                                                <span
                                                                                                                    class="est-badge cancelada"><span
                                                                                                                        class="dot"></span>
                                                                                                                    <c:out
                                                                                                                        value="${item.estado}" />
                                                                                                                </span>
                                                                                                            </c:otherwise>
                                                                                                        </c:choose>
                                                                                                    </td>

                                                                                                    <%-- Acción --%>
                                                                                                        <td
                                                                                                            style="text-align:right;white-space:nowrap;">
                                                                                                            <button
                                                                                                                type="button"
                                                                                                                class="btn-ver-detalle"
                                                                                                                onclick="mostrarDetalleDesdeFila(this)">
                                                                                                                <i
                                                                                                                    class="fa-solid fa-eye"></i>
                                                                                                                Ver
                                                                                                            </button>
                                                                                                            <a href="${ctx}/matricula?accion=constancia&id=${item.id}"
                                                                                                                class="btn btn-sm btn-outline-danger ms-1"
                                                                                                                style="border-radius:8px;font-size:0.75rem;font-weight:600;padding:5px 10px;"
                                                                                                                title="Ver Certificado Oficial de Matrícula">
                                                                                                                <i
                                                                                                                    class="fa-solid fa-award"></i>
                                                                                                                Certificado
                                                                                                            </a>
                                                                                                        </td>
                                                                        </tr>
                                                                    </c:forEach>

                                                                    <tr id="filaSinResultadosFiltro" class="empty-row" style="display:none;">
                                                                        <td colspan="7">
                                                                            <span class="empty-icon">🔍</span>
                                                                            No se encontraron matrículas que coincidan con los filtros seleccionados.
                                                                        </td>
                                                                    </tr>

                                                                    <c:if test="${empty matriculas}">
                                                                        <tr class="empty-row">
                                                                            <td colspan="7">
                                                                                <span class="empty-icon">📋</span>
                                                                                No se encontraron inscripciones
                                                                                registradas.
                                                                                <div class="mt-2">
                                                                                    <a href="${ctx}/matricula?accion=nueva"
                                                                                        class="lm-btn-nueva d-inline-flex"
                                                                                        style="font-size:0.82rem;padding:9px 20px;">
                                                                                        <i class="fa-solid fa-plus"></i>
                                                                                        Registrar primera matrícula
                                                                                    </a>
                                                                                </div>
                                                                            </td>
                                                                        </tr>
                                                                    </c:if>
                                                                </tbody>
                                                            </table>
                                                        </div>
                                                    </div>

                                                    <%-- ── PANEL DERECHO ── --%>
                                                        <div class="lm-panel-right">

                                                            <%-- Accesos Rápidos --%>
                                                                <div class="lm-card">
                                                                    <div class="lm-card-header">
                                                                        <h2 class="lm-card-title">
                                                                            <div class="lm-card-title-icon"><i
                                                                                    class="fa-solid fa-bolt"></i></div>
                                                                            Accesos Rápidos
                                                                        </h2>
                                                                    </div>
                                                                    <div
                                                                        style="padding:16px;display:flex;flex-direction:column;gap:10px;">
                                                                        <a href="${ctx}/matricula?accion=nueva"
                                                                            class="acceso-btn">
                                                                            <div class="acceso-icon"><i
                                                                                    class="fa-solid fa-user-plus"></i>
                                                                            </div>
                                                                            <div>
                                                                                <div
                                                                                    style="font-weight:700;font-size:0.88rem;">
                                                                                    Nueva Matrícula</div>
                                                                                <div
                                                                                    style="font-size:0.74rem;color:#64748B;">
                                                                                    Registrar nuevo estudiante</div>
                                                                            </div>
                                                                            <i class="fa-solid fa-chevron-right ms-auto"
                                                                                style="color:#CBD5E1;font-size:0.75rem;"></i>
                                                                        </a>
                                                                        <a href="${ctx}/docente" class="acceso-btn">
                                                                            <div class="acceso-icon"><i
                                                                                    class="fa-solid fa-chalkboard-user"></i>
                                                                            </div>
                                                                            <div>
                                                                                <div
                                                                                    style="font-weight:700;font-size:0.88rem;">
                                                                                    Gestión de Docentes</div>
                                                                                <div
                                                                                    style="font-size:0.74rem;color:#64748B;">
                                                                                    Asignar cursos a docentes</div>
                                                                            </div>
                                                                            <i class="fa-solid fa-chevron-right ms-auto"
                                                                                style="color:#CBD5E1;font-size:0.75rem;"></i>
                                                                        </a>
                                                                        <a href="${ctx}/reportes" class="acceso-btn">
                                                                            <div class="acceso-icon"><i
                                                                                    class="fa-solid fa-chart-pie"></i>
                                                                            </div>
                                                                            <div>
                                                                                <div
                                                                                    style="font-weight:700;font-size:0.88rem;">
                                                                                    Reportes e Indicadores</div>
                                                                                <div
                                                                                    style="font-size:0.74rem;color:#64748B;">
                                                                                    Estadísticas de matrícula</div>
                                                                            </div>
                                                                            <i class="fa-solid fa-chevron-right ms-auto"
                                                                                style="color:#CBD5E1;font-size:0.75rem;"></i>
                                                                        </a>
                                                                        <a href="#"
                                                                            onclick="window.print();return false;"
                                                                            class="acceso-btn">
                                                                            <div class="acceso-icon"><i
                                                                                    class="fa-solid fa-print"></i></div>
                                                                            <div>
                                                                                <div
                                                                                    style="font-weight:700;font-size:0.88rem;">
                                                                                    Imprimir Listado</div>
                                                                                <div
                                                                                    style="font-size:0.74rem;color:#64748B;">
                                                                                    Exportar vista actual</div>
                                                                            </div>
                                                                            <i class="fa-solid fa-chevron-right ms-auto"
                                                                                style="color:#CBD5E1;font-size:0.75rem;"></i>
                                                                        </a>
                                                                    </div>
                                                                </div>

                                                                <%-- Próximos Vencimientos --%>
                                                                    <div class="lm-card">
                                                                        <div class="lm-card-header">
                                                                            <h2 class="lm-card-title">
                                                                                <div class="lm-card-title-icon"><i
                                                                                        class="fa-solid fa-calendar-xmark"></i>
                                                                                </div>
                                                                                Próximos Vencimientos
                                                                            </h2>
                                                                        </div>
                                                                        <div
                                                                            style="padding:16px;display:flex;flex-direction:column;gap:10px;">
                                                                            <c:choose>
                                                                                <c:when
                                                                                    test="${not empty vencimientos}">
                                                                                    <c:forEach var="v"
                                                                                        items="${vencimientos}">
                                                                                        <div
                                                                                            class="venc-item ${v.alerta ? 'alerta-venc' : ''}">
                                                                                            <div>
                                                                                                <div
                                                                                                    class="venc-title ${v.alerta ? 'rojo' : ''}">
                                                                                                    <c:out
                                                                                                        value="${v.titulo}" />
                                                                                                </div>
                                                                                                <div class="venc-sub">
                                                                                                    <c:out
                                                                                                        value="${v.subtitulo}" />
                                                                                                </div>
                                                                                            </div>
                                                                                            <span
                                                                                                class="venc-fecha-pill ${v.alerta ? 'rojo' : 'verde'}">
                                                                                                <c:out
                                                                                                    value="${v.fecha}" />
                                                                                            </span>
                                                                                        </div>
                                                                                    </c:forEach>
                                                                                </c:when>
                                                                                <c:otherwise>
                                                                                    <%-- Datos de muestra si no hay
                                                                                        vencimientos del servidor --%>
                                                                                        <div
                                                                                            class="venc-item alerta-venc">
                                                                                            <div>
                                                                                                <div
                                                                                                    class="venc-title rojo">
                                                                                                    Cierre Matrícula Q1
                                                                                                </div>
                                                                                                <div class="venc-sub">
                                                                                                    Fecha límite de
                                                                                                    inscripción</div>
                                                                                            </div>
                                                                                            <span
                                                                                                class="venc-fecha-pill rojo">30
                                                                                                Abr</span>
                                                                                        </div>
                                                                                        <div
                                                                                            class="venc-item urgente-venc">
                                                                                            <div>
                                                                                                <div class="venc-title">
                                                                                                    Inicio de Clases Q2
                                                                                                </div>
                                                                                                <div class="venc-sub">
                                                                                                    Apertura nuevo
                                                                                                    periodo</div>
                                                                                            </div>
                                                                                            <span
                                                                                                class="venc-fecha-pill verde">05
                                                                                                May</span>
                                                                                        </div>
                                                                                        <div class="venc-item">
                                                                                            <div>
                                                                                                <div class="venc-title">
                                                                                                    Apertura Matrícula
                                                                                                    Q2</div>
                                                                                                <div class="venc-sub">
                                                                                                    Proceso de
                                                                                                    ratificaciones</div>
                                                                                            </div>
                                                                                            <span
                                                                                                class="venc-fecha-pill gris">02
                                                                                                May</span>
                                                                                        </div>
                                                                                        <div class="venc-item">
                                                                                            <div>
                                                                                                <div class="venc-title">
                                                                                                    Exámenes de
                                                                                                    Recuperación</div>
                                                                                                <div class="venc-sub">
                                                                                                    Cursos jalados
                                                                                                    periodo Q1</div>
                                                                                            </div>
                                                                                            <span
                                                                                                class="venc-fecha-pill gris">28
                                                                                                Abr</span>
                                                                                        </div>
                                                                                </c:otherwise>
                                                                            </c:choose>
                                                                        </div>
                                                                    </div>

                                                                    <%-- Mini estadística --%>
                                                                        <div class="lm-card">
                                                                            <div class="lm-card-header">
                                                                                <h2 class="lm-card-title">
                                                                                    <div class="lm-card-title-icon"><i
                                                                                            class="fa-solid fa-chart-bar"></i>
                                                                                    </div>
                                                                                    Distribución por Programa
                                                                                </h2>
                                                                            </div>
                                                                            <div style="padding:16px;">
                                                                                <div
                                                                                    style="display:flex;flex-direction:column;gap:12px;">
                                                                                    <div>
                                                                                        <div
                                                                                            style="display:flex;justify-content:space-between;font-size:0.78rem;font-weight:600;margin-bottom:5px;">
                                                                                            <span
                                                                                                style="color:#0F172A;">Computación
                                                                                                e Informática</span>
                                                                                            <span
                                                                                                style="color:#8B1419;">42%</span>
                                                                                        </div>
                                                                                        <div
                                                                                            style="background:#F1F5F9;border-radius:99px;height:7px;overflow:hidden;">
                                                                                            <div
                                                                                                style="width:42%;height:100%;background:linear-gradient(90deg,#8B1419,#C0141B);border-radius:99px;">
                                                                                            </div>
                                                                                        </div>
                                                                                    </div>
                                                                                    <div>
                                                                                        <div
                                                                                            style="display:flex;justify-content:space-between;font-size:0.78rem;font-weight:600;margin-bottom:5px;">
                                                                                            <span
                                                                                                style="color:#0F172A;">Electrónica
                                                                                                Industrial</span>
                                                                                            <span
                                                                                                style="color:#1D4ED8;">28%</span>
                                                                                        </div>
                                                                                        <div
                                                                                            style="background:#F1F5F9;border-radius:99px;height:7px;overflow:hidden;">
                                                                                            <div
                                                                                                style="width:28%;height:100%;background:linear-gradient(90deg,#1D4ED8,#3B82F6);border-radius:99px;">
                                                                                            </div>
                                                                                        </div>
                                                                                    </div>
                                                                                    <div>
                                                                                        <div
                                                                                            style="display:flex;justify-content:space-between;font-size:0.78rem;font-weight:600;margin-bottom:5px;">
                                                                                            <span
                                                                                                style="color:#0F172A;">Contabilidad</span>
                                                                                            <span
                                                                                                style="color:#D97706;">18%</span>
                                                                                        </div>
                                                                                        <div
                                                                                            style="background:#F1F5F9;border-radius:99px;height:7px;overflow:hidden;">
                                                                                            <div
                                                                                                style="width:18%;height:100%;background:linear-gradient(90deg,#D97706,#F59E0B);border-radius:99px;">
                                                                                            </div>
                                                                                        </div>
                                                                                    </div>
                                                                                    <div>
                                                                                        <div
                                                                                            style="display:flex;justify-content:space-between;font-size:0.78rem;font-weight:600;margin-bottom:5px;">
                                                                                            <span
                                                                                                style="color:#0F172A;">Gestión
                                                                                                Administrativa</span>
                                                                                            <span
                                                                                                style="color:#16A34A;">12%</span>
                                                                                        </div>
                                                                                        <div
                                                                                            style="background:#F1F5F9;border-radius:99px;height:7px;overflow:hidden;">
                                                                                            <div
                                                                                                style="width:12%;height:100%;background:linear-gradient(90deg,#16A34A,#22C55E);border-radius:99px;">
                                                                                            </div>
                                                                                        </div>
                                                                                    </div>
                                                                                </div>
                                                                            </div>
                                                                        </div>

                                                        </div><%-- fin panel derecho --%>
                                            </div><%-- fin body grid --%>

                    </div><%-- fin container --%>


                        <%-- ══ MODAL DETALLE DE MATRÍCULA MODERNO ══ --%>
                            <div class="modal fade modal-det" id="modalDetalleMatricula" tabindex="-1"
                                aria-hidden="true">
                                <div class="modal-dialog modal-dialog-centered modal-md">
                                    <div class="modal-content">

                                        <div class="modal-header">
                                            <span class="modal-title">
                                                <i class="fa-solid fa-id-card"></i> Detalle de Matrícula
                                            </span>
                                            <button type="button" class="btn-close" data-bs-dismiss="modal"
                                                aria-label="Cerrar"></button>
                                        </div>

                                        <div class="modal-body">
                                            <%-- Cabecera estudiante --%>
                                                <div class="modal-student-header">
                                                    <img id="detalleAvatar" src="${ctx}/assets/images/users/sofia.svg"
                                                        alt="Avatar" class="modal-avatar"
                                                        onerror="this.src='${ctx}/assets/images/users/admin_avatar.svg'">
                                                    <div style="flex:1;min-width:0;">
                                                        <div class="modal-student-name" id="detalleEstudiante">—</div>
                                                        <div class="modal-student-sub" id="detallePeriodoSub">Periodo: —
                                                        </div>
                                                    </div>
                                                    <div id="detalleEstadoBadge" class="est-badge completada">
                                                        <span class="dot"></span>
                                                        <span id="detalleEstadoTexto">—</span>
                                                    </div>
                                                </div>

                                                <%-- Grid de info --%>
                                                    <div class="modal-info-grid">
                                                        <div class="modal-info-item">
                                                            <div class="modal-info-label"><i
                                                                    class="fa-solid fa-book me-1"></i> Programa Técnico
                                                            </div>
                                                            <div class="modal-info-value" id="detallePrograma">—</div>
                                                        </div>
                                                        <div class="modal-info-item">
                                                            <div class="modal-info-label"><i
                                                                    class="fa-solid fa-sack-dollar me-1"></i> Monto de
                                                                Inscripción</div>
                                                            <div class="modal-info-value red" id="detalleMonto">S/
                                                                300.00</div>
                                                        </div>
                                                        <div class="modal-info-item">
                                                            <div class="modal-info-label"><i
                                                                    class="fa-solid fa-clock me-1"></i> Fecha y Hora
                                                            </div>
                                                            <div class="modal-info-value" id="detalleFecha"
                                                                style="font-size:0.83rem;font-weight:600;color:#475569;">
                                                                —</div>
                                                        </div>
                                                        <div class="modal-info-item">
                                                            <div class="modal-info-label"><i
                                                                    class="fa-solid fa-building-columns me-1"></i>
                                                                Institución</div>
                                                            <div class="modal-info-value" style="font-size:0.83rem;">
                                                                CETPRO Las Mercedes</div>
                                                        </div>
                                                        <div class="modal-info-item" style="grid-column:1/-1;">
                                                            <div class="modal-info-label"><i
                                                                    class="fa-solid fa-map-marker-alt me-1"></i> Sede
                                                            </div>
                                                            <div class="modal-info-value"
                                                                style="font-size:0.83rem;font-weight:600;color:#475569;">
                                                                Jr. Lima 123, Huancayo — Junín, Perú</div>
                                                        </div>
                                                    </div>

                                                    <%-- Nota MINEDU --%>
                                                        <div
                                                            style="background:#F0F9FF;border:1px solid #BAE6FD;border-radius:12px;padding:12px 16px;font-size:0.78rem;color:#0369A1;display:flex;gap:10px;align-items:flex-start;">
                                                            <i class="fa-solid fa-circle-info mt-1"></i>
                                                            <span>Matrícula registrada conforme a las normas del
                                                                <strong>MINEDU</strong> para Centros de Educación
                                                                Técnico-Productiva (CETPRO) — Resolución Ministerial
                                                                vigente.</span>
                                                        </div>
                                                    <%-- Cambio rápido de estado --%>
                                                        <form method="post" action="${ctx}/matricula" id="formCambiarEstado"
                                                            style="margin-top:16px;padding:12px 14px;background:#F8FAFC;border:1px solid #E2E8F0;border-radius:12px;display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
                                                            <input type="hidden" name="_csrf" value="${sessionScope.csrf}" />
                                                            <input type="hidden" name="accion" value="cambiar_estado" />
                                                            <input type="hidden" name="id" id="modalIdMatricula" value="" />
                                                            <label for="modalNuevoEstado" style="font-size:0.78rem;font-weight:700;color:#475569;margin:0;">
                                                                <i class="fa-solid fa-arrows-rotate me-1"></i> Cambiar estado:
                                                            </label>
                                                            <select name="nuevoEstado" id="modalNuevoEstado" class="form-select form-select-sm" style="width:auto;min-width:150px;">
                                                                <option value="Activa">Activa</option>
                                                                <option value="Completada">Completada</option>
                                                                <option value="Pendiente">Pendiente</option>
                                                                <option value="En Proceso">En Proceso</option>
                                                                <option value="Cancelada">Cancelada</option>
                                                                <option value="Retirada">Retirada</option>
                                                            </select>
                                                            <button type="submit" class="btn btn-sm btn-primary ms-auto" style="border-radius:8px;font-weight:600;">
                                                                <i class="fa-solid fa-floppy-disk me-1"></i> Guardar Estado
                                                            </button>
                                                        </form>
                                        </div>

                                        <div class="modal-footer-custom">
                                            <button type="button" class="btn-modal-cerrar" data-bs-dismiss="modal">
                                                <i class="fa-solid fa-xmark me-1"></i> Cerrar
                                            </button>
                                            <a id="btnModalCertificado" href="#" class="btn btn-outline-danger"
                                                style="border-radius:10px;font-weight:600;padding:8px 16px;">
                                                <i class="fa-solid fa-award me-1"></i> Ver Certificado
                                            </a>
                                            <button type="button" class="btn-modal-imprimir" onclick="window.print()">
                                                <i class="fa-solid fa-print"></i> Imprimir
                                            </button>
                                        </div>

                                    </div>
                                </div>
                            </div>


                            <script>
                                // ── FILTRADO EN TIEMPO REAL ──
                                document.addEventListener('DOMContentLoaded', function () {
                                    const inputBuscar = document.getElementById('filtroBuscar');
                                    const selPeriodo = document.getElementById('filtroPeriodo');
                                    const selPrograma = document.getElementById('filtroPrograma');
                                    const selEstado = document.getElementById('filtroEstado');
                                    const btnLimpiar = document.getElementById('btnLimpiarFiltros');
                                    const contadorEl = document.getElementById('contadorRegistros');
                                    const filaSinRes = document.getElementById('filaSinResultadosFiltro');
                                    const filas = document.querySelectorAll('.fila-matricula');

                                    function filtrar() {
                                        const q = (inputBuscar ? inputBuscar.value : '').toLowerCase().trim();
                                        const periodo = (selPeriodo ? selPeriodo.value : '').toLowerCase();
                                        const prog = (selPrograma ? selPrograma.value : '').toLowerCase();
                                        const estado = (selEstado ? selEstado.value : '').toLowerCase();
                                        let visible = 0;

                                        filas.forEach(function (fila) {
                                            const fEst = (fila.dataset.estudiante || '').toLowerCase();
                                            const fDni = (fila.dataset.dni || '').toLowerCase();
                                            const fProg = (fila.dataset.programa || '').toLowerCase();
                                            const fPer = (fila.dataset.periodo || '').toLowerCase();
                                            const fEst2 = (fila.dataset.estado || '').toLowerCase();

                                            const ok =
                                                (!q || fEst.includes(q) || fDni.includes(q) || fProg.includes(q)) &&
                                                (!periodo || fPer.includes(periodo)) &&
                                                (!prog || fProg.includes(prog)) &&
                                                (!estado || fEst2 === estado || fEst2.includes(estado));

                                            fila.style.display = ok ? '' : 'none';
                                            if (ok) visible++;
                                        });

                                        if (filaSinRes) {
                                            filaSinRes.style.display = (filas.length > 0 && visible === 0) ? '' : 'none';
                                        }

                                        if (contadorEl) {
                                            contadorEl.innerHTML = '<i class="fa-solid fa-database me-1"></i> Mostrando ' + visible + ' registros';
                                        }
                                    }

                                    if (inputBuscar) inputBuscar.addEventListener('input', filtrar);
                                    if (selPeriodo) selPeriodo.addEventListener('change', filtrar);
                                    if (selPrograma) selPrograma.addEventListener('change', filtrar);
                                    if (selEstado) selEstado.addEventListener('change', filtrar);
                                    if (btnLimpiar) {
                                        btnLimpiar.addEventListener('click', function () {
                                            if (inputBuscar) inputBuscar.value = '';
                                            if (selPeriodo) selPeriodo.value = '';
                                            if (selPrograma) selPrograma.value = '';
                                            if (selEstado) selEstado.value = '';
                                            filtrar();
                                        });
                                    }

                                    // Aplicar filtros iniciales si vienen desde URL
                                    filtrar();
                                });

                                // ── MODAL DETALLE ──
                                function mostrarDetalleDesdeFila(btn) {
                                    const fila = btn ? btn.closest('tr') : null;
                                    if (!fila) return;
                                    const id = fila.dataset.id || '';
                                    const dni = fila.dataset.dniRaw || '';
                                    const estudiante = fila.dataset.estudianteRaw || '—';
                                    const programa = fila.dataset.programaRaw || '—';
                                    const periodo = fila.dataset.periodo || '—';
                                    const fecha = fila.dataset.fecha || '—';
                                    const monto = fila.dataset.monto || '—';
                                    const estado = fila.dataset.estado || '—';
                                    const avatar = fila.dataset.avatar || 'sofia.svg';

                                    document.getElementById('detalleEstudiante').textContent = estudiante;
                                    document.getElementById('detallePrograma').textContent = programa;
                                    document.getElementById('detallePeriodoSub').textContent =
                                        (dni ? 'DNI: ' + dni + ' • ' : '') + 'Periodo: ' + periodo;
                                    document.getElementById('detalleFecha').textContent = fecha;
                                    document.getElementById('detalleMonto').textContent = monto;
                                    document.getElementById('detalleEstadoTexto').textContent = estado;

                                    const idInput = document.getElementById('modalIdMatricula');
                                    if (idInput) idInput.value = id;

                                    const selEstadoModal = document.getElementById('modalNuevoEstado');
                                    if (selEstadoModal) selEstadoModal.value = estado;

                                    const btnCert = document.getElementById('btnModalCertificado');
                                    if (btnCert) {
                                        btnCert.href = '${ctx}/matricula?accion=constancia&id=' + encodeURIComponent(id);
                                    }

                                    const avatarImg = document.getElementById('detalleAvatar');
                                    if (avatarImg) {
                                        avatarImg.src = '${ctx}/assets/images/users/' + avatar;
                                    }

                                    const badge = document.getElementById('detalleEstadoBadge');
                                    if (badge) {
                                        const e = estado.toLowerCase();
                                        let cls = 'cancelada';
                                        if (e === 'activa' || e === 'matriculada' || e === 'completada') cls = 'completada';
                                        else if (e === 'pendiente') cls = 'pendiente';
                                        else if (e === 'en proceso') cls = 'en-proceso';
                                        badge.className = 'est-badge ' + cls;
                                    }

                                    const modalEl = document.getElementById('modalDetalleMatricula');
                                    if (modalEl && typeof bootstrap !== 'undefined') {
                                        bootstrap.Modal.getOrCreateInstance(modalEl).show();
                                    }
                                }

                                // Auto-ocultar flash después de 5 seg
                                document.addEventListener('DOMContentLoaded', function () {
                                    const flash = document.getElementById('flashMsg');
                                    if (flash) {
                                        setTimeout(function () {
                                            flash.style.transition = 'opacity 0.5s ease';
                                            flash.style.opacity = '0';
                                            setTimeout(function () { flash.remove(); }, 500);
                                        }, 5000);
                                    }
                                });
                            </script>

                            <%@ include file="/WEB-INF/views/layout/scripts.jspf" %>