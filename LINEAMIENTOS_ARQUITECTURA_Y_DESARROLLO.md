# Lineamientos de Arquitectura y Desarrollo

## 1. Proposito

Registrar decisiones de arquitectura, reglas de implementacion y criterios de evolucion del proyecto.

Documentos relacionados:

- `documentacion_plataforma_onboarding_byod_wi_fi_802.md`
- `FASES_DEL_PROYECTO.md`

---

## 2. Arquitectura base vigente

- `MVVM` para presentacion.
- `Repository` para coordinacion de datos.
- `Use Cases` opcionales cuando agreguen claridad real.
- Estructura por feature con capas internas.
- Modularizacion Gradle como evolucion posterior.

No usar hexagonal pura como punto de partida.

---

## 3. Regla funcional clave (onboarding actual)

Flujo principal aprobado:

1. Usuario inicia con Microsoft/Entra ID.
2. Backend identifica tenant y empresa.
3. Backend entrega perfil WiFi + dominio + CA-ROOT.
4. App ejecuta onboarding guiado.

Notas:

- Microsoft no "entrega" CA-ROOT directamente.
- CA-ROOT y parametros tecnicos se resuelven desde backend.
- QR y Codigo son metodos alternativos, no flujo principal.
- Backend de fase actual: empresa unica.
- Multiempresa: se implementa en fase de evolucion futura.

---

## 4. Reglas de implementacion obligatorias

- UI no contiene logica de negocio compleja.
- Fragment/Activity no hace logica de red ni seguridad.
- ViewModel no debe crecer sin control.
- Repositorios no contienen logica de UI.
- No hardcodear reglas sensibles de produccion.
- No mezclar responsabilidades en un solo archivo.

---

## 5. Seguridad y datos

- No guardar credenciales en texto plano.
- No desactivar validaciones de dominio/certificado para "salir del paso".
- Mantener reglas de confianza encapsuladas.

---

## 6. Documentacion minima por cambio

Cada implementacion relevante debe registrar:

- que se cambio
- por que se cambio
- impacto por capa o feature
- riesgos/pendientes

---

## 7. Estado acordado al 2026-04-17

- Frontend mock implementado y navegable.
- Tema visual unificado en toda la app.
- Launcher icon migrado a `logo.png`.
- Acceso principal actualizado a Microsoft.
- Backend real aun pendiente (sigue mock repository).
- Alcance backend confirmado: una empresa en primera version.
