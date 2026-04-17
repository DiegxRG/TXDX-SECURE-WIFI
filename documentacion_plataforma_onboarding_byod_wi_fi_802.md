# Documentacion Tecnica

## Plataforma de Onboarding BYOD WiFi 802.1X (Android + Backend)

Documentos relacionados:

- `LINEAMIENTOS_ARQUITECTURA_Y_DESARROLLO.md`
- `FASES_DEL_PROYECTO.md`

---

## 1. Proposito

Definir arquitectura, alcance, lineamientos tecnicos y estado actual de la plataforma de onboarding BYOD para redes WiFi corporativas 802.1X.

---

## 2. Objetivos

- Proveer onboarding WiFi 802.1X seguro para Android.
- Reducir errores de configuracion manual.
- Validar identidad del servidor con CA-ROOT.
- Implementar backend inicial para una sola empresa.
- Preparar evolucion a EAP-TLS, WPA3 e integracion con MDM/Intune.

---

## 3. Alcance

### 3.1 Cliente Android

Aplicacion Android en Java que:

- identifica empresa y tenant
- consume configuracion desde backend
- valida reglas de seguridad (dominio, CA-ROOT)
- simula provisioning de perfil WiFi

### 3.2 Backend

API REST FastAPI que:

- gestiona configuracion de una empresa (fase actual)
- entrega parametros dinamicos de conexion
- entrega metadata de certificados

### 3.3 Infraestructura

- API bajo HTTPS
- base relacional
- almacenamiento de configuraciones y certificados

---

## 4. Arquitectura General

```text
Android App (Java, MVVM)
        ->
API REST (FastAPI)
        ->
PostgreSQL
        ->
Configuracion y certificados de empresa actual
```

Principio clave: la configuracion vive en backend; la app ejecuta el flujo guiado.

---

## 5. Flujo funcional objetivo

1. Usuario abre app.
2. Inicia con Microsoft (principal) o usa metodo alternativo (QR/Codigo).
3. Backend identifica tenant/empresa.
4. Backend responde perfil WiFi + reglas de seguridad + CA-ROOT.
5. App valida y guia instalacion del perfil.
6. Usuario completa autenticacion corporativa.

---

## 6. Seguridad

### 6.1 Rol del CA-ROOT

El CA-ROOT no da Internet por si solo. Sirve para que Android confie en el servidor de autenticacion correcto durante 802.1X.

### 6.2 Controles minimos

- domain suffix match obligatorio
- TLS minimo 1.2
- no guardar credenciales sensibles en texto plano
- backend y app solo por HTTPS

### 6.3 Distincion funcional

- Microsoft/Entra ID: identidad y tenant
- backend: entrega perfil y CA-ROOT
- 802.1X: autenticacion final de acceso

---

## 7. Estado de implementacion actual (2026-04-17)

### 7.1 Android (implementado en modo mock)

- splash + home animado + flujo completo de pantallas
- identidad visual unificada (azul/naranja/blanco)
- simulacion de onboarding end-to-end
- acceso principal "Continuar con Microsoft"
- accesos alternativos: QR y Codigo de empresa
- resumen de configuracion, provisioning simulado y pantalla final
- launcher icon configurado con `logo.png`

### 7.2 Backend (pendiente de implementacion real)

- no hay integracion real FastAPI aun
- se usa repositorio mock con respuestas simuladas
- fase backend actual definida para empresa unica
- soporte multiempresa queda para actualizacion futura

---

## 8. Roadmap actualizado

### Fase 1

UI/UX mock completa y flujo funcional simulado en Android. Estado: avanzado.

### Fase 2

Backend FastAPI inicial para empresa unica + contratos API. Estado: siguiente paso.

### Fase 3

Integracion Android <-> backend real + manejo de errores reales. Estado: pendiente.

### Fase 4

Evolucion a multiempresa y escalabilidad (multi-tenant, politicas por cliente). Estado: pendiente.

---

## 9. Conclusion

La base visual y de flujo de la app esta implementada en modo simulado. El siguiente hito tecnico es el backend real y la integracion de contratos para reemplazar progresivamente el mock sin romper la UX.
