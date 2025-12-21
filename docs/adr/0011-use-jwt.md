# Architectural Decision Record (ADR)

**Título:** Implementación de Seguridad Stateless mediante JWT para Validación de Roles  
**Versión:** MADR v2.1  
**Estado:** Aprobado  
**Fecha:** 2025-12-21

---

## 1. Contexto y Problema

En una arquitectura de microservicios, cada petición a endpoints protegidos requiere verificar la identidad del usuario y sus permisos (roles).

**Problema:** Si cada microservicio (Plazoleta, Mensajería, Trazabilidad) tuviera que llamar al microservicio de **Usuarios** en cada petición para obtener el perfil completo y validar el rol, se generaría un cuello de botella crítico, aumentaría la latencia de red y el microservicio de Usuarios colapsaría ante el alto volumen de tráfico.

---

## 2. Fuerzas

- **Rendimiento:** Minimizar las llamadas inter-servicio para validaciones de rutina.
- **Escalabilidad:** Permitir que los microservicios validen permisos de forma independiente y concurrente.
- **Autonomía:** Cada microservicio debe ser capaz de tomar decisiones de autorización básicas sin depender de la disponibilidad inmediata del servicio de Usuarios.
- **Seguridad:** Garantizar que la información del usuario no pueda ser alterada durante el tránsito.

---

## 3. Decisión

Implementar **JSON Web Tokens (JWT)** como el mecanismo de seguridad estándar para la validación de credenciales en todo el ecosistema:

- **Contenedor de Información (Claims):** El JWT incluirá dentro de su carga útil (payload) el `username`, el `id` y, lo más importante, los `roles` del usuario.
- **Validación Local:** Los microservicios secundarios utilizarán la clave secreta compartida (o llave pública) para verificar la firma del token. Si la firma es válida, confiarán en los roles contenidos en el token sin consultar la base de datos de usuarios.
- **Arquitectura Stateless:** El servidor no almacenará sesiones; toda la información necesaria para la autorización viajará en cada petición dentro del encabezado `Authorization`.

---

## 4. Estado

✅ **Aprobado e Implementado.**

---

## 5. Consecuencias

**Positivas:**
- **Latencia Mínima:** La validación de permisos ocurre en milisegundos de forma local en cada microservicio.
- **Reducción de Carga:** El microservicio de Usuarios solo trabaja durante el Login, quedando libre para sus tareas de gestión de perfiles.
- **Alta Disponibilidad:** Si el microservicio de Usuarios cae temporalmente, los usuarios con tokens activos pueden seguir operando en los demás servicios.

**Negativas:**
- **Desactualización Temporal:** Si se le cambia el rol a un usuario, este cambio no se verá reflejado hasta que su token actual expire y genere uno nuevo (Stale Token).
- **Gestión de Secretos:** La clave secreta debe ser distribuida y protegida en todos los microservicios.

---

## 6. Alternativas consideradas

1. **Introspección de Tokens (Opaque Tokens):** Cada servicio llama a un endpoint de validación. Se descartó porque no resuelve el problema original de la sobrecarga de red y dependencia del servicio de Usuarios.
2. **Consultas a Base de Datos Compartida:** Se descartó porque viola el principio de "Base de datos por servicio" y genera un acoplamiento fuerte a nivel de datos.

---

## 7. Resultados esperados

- Eliminación del 100% de las llamadas de validación de identidad hacia el microservicio de Usuarios durante el flujo normal de operación.
- Un sistema capaz de escalar horizontalmente sin que la seguridad sea un impedimento para el rendimiento.