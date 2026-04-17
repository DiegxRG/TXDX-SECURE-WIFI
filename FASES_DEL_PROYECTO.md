# Fases del Proyecto

## 1. Proposito

Registrar fases, estado, avances y pendientes del proyecto BYOD WiFi 802.1X.

Documentos relacionados:

- `documentacion_plataforma_onboarding_byod_wi_fi_802.md`
- `LINEAMIENTOS_ARQUITECTURA_Y_DESARROLLO.md`

---

## 2. Estado general actual

- Fecha de corte: `2026-04-17`
- Estado: transicion de frontend mock a inicio de backend
- Prioridad actual: definir base FastAPI y contratos API

---

## 3. Fase 0 - Definicion y reglas

### Estado

Completada

### Resultado

- arquitectura base definida
- reglas de trabajo y documentacion definidas
- criterio funcional Microsoft + backend formalizado

---

## 4. Fase 1 - Frontend mock end-to-end

### Estado

Muy avanzado

### Resultado

- home animado y flujo completo de pantallas
- UI unificada azul/naranja/blanco
- acceso principal con Microsoft (mock)
- resumen, provisioning y success simulados
- launcher icon actualizado con `logo.png`

### Pendiente menor de Fase 1

- pulido visual final por captura real en dispositivo

---

## 5. Fase 2 - Backend base FastAPI

### Estado

Siguiente fase activa

### Objetivo

Implementar backend inicial de empresa unica con contratos estables para reemplazar mock de Android.

### Alcance inicial propuesto

- endpoint de validacion/identidad para la empresa actual
- endpoint de perfil WiFi de la empresa actual
- estructura de respuesta con dominio, CA-ROOT, EAP y version
- validacion basica y errores controlados

---

## 6. Fase 3 - Integracion real Android + Backend

### Estado

Pendiente

### Objetivo

Conectar app Android al backend real y retirar resoluciones mock por feature.

---

## 7. Fase 4 - Seguridad y escalabilidad

### Estado

Pendiente

### Objetivo

Fortalecer seguridad real de onboarding y evolucionar a multiempresa en produccion.

---

## 8. Registro de avances

### 2026-04-17

- se unifico la identidad visual en todo el flujo Android
- se cambio launcher icon para usar `logo.png`
- se cambio el flujo principal de acceso a Microsoft (mock funcional)
- se actualizaron docs tecnicos, lineamientos y fases al estado real
- se definio que backend inicia con empresa unica y multiempresa pasa a futura actualizacion
