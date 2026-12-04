# Architectural Decision Record (ADR)

**Título:** Acceso Multirrol al Endpoint de Consulta de Usuarios por ID  
**Versión:** MADR v2.1  
**Estado:** Reemplazado por ADR 0015  
**Fecha:** 2025-12-21

---

## 1. Contexto y Problema

El microservicio de **Usuarios** protege la información sensible mediante roles. Originalmente, la consulta de un usuario por su ID (`GET /api/usuarios/{id}`) estaba restringida a roles administrativos. Sin embargo, en el flujo de negocio de **Plazoleta**, cuando un pedido cambia de estado (ej. de 'Pendiente' a 'En preparación'), el sistema de **Trazabilidad** requiere registrar la información completa del cliente asociado al pedido.

**Problema:** El empleado es quien ejecuta el cambio de estado del pedido, pero su rol no tenía permisos para consultar la información del cliente en el microservicio de usuarios, lo que impedía completar el registro de trazabilidad necesario para la auditoría y el historial del pedido.

---

## 2. Fuerzas

- **Seguridad (Principio de Menor Privilegio):** Solo deben acceder a la información quienes realmente la necesiten para una función de negocio.
- **Trazabilidad:** Es obligatorio registrar los datos del cliente en cada etapa del ciclo de vida del pedido.
- **Integridad de Datos:** El sistema debe asegurar que los registros de auditoría estén completos y sean veraces.
- **Interoperabilidad:** Los microservicios deben permitir consultas necesarias para completar procesos de negocio transversales.

---

## 3. Decisión

Expandir los permisos del endpoint `GET /api/usuarios/{id}` en el microservicio de Usuarios para permitir el acceso a tres roles específicos:

- **ADMIN:** Para gestión global y soporte.
- **OWNER (Propietario):** Para supervisión de los clientes en sus restaurantes.
- **EMPLOYEE (Empleado):** Específicamente para que el sistema pueda recuperar la información del cliente durante el proceso de cambio de estado de pedidos y enviarla al microservicio de trazabilidad.

Configuración implementada:
`.antMatchers(HttpMethod.GET, "/api/usuarios/{id}").hasAnyRole(ADMIN, OWNER, EMPLOYEE)`

---

## 4. Estado

⚠️ **Reemplazado por la ADR 0015** (`0015-self-access-getUserById.md`), que permite al cliente consultar su propio usuario y retira al propietario el acceso a otros usuarios.

---

## 5. Consecuencias

**Positivas:**
- **Continuidad del Flujo:** Permite que el microservicio de Plazoleta/Trazabilidad obtenga los datos necesarios para sus registros sin bloqueos de seguridad.
- **Auditoría Completa:** Se garantiza que el historial de pedidos contenga la información correcta del cliente involucrado.

**Negativas:**
- **Exposición de Datos:** Se aumenta la superficie de acceso a los datos de usuario. El rol de empleado ahora puede consultar cualquier ID, por lo que se debe confiar en que la lógica del cliente (Frontend/Gateway) o auditorías posteriores mitiguen el uso indebido de este permiso.

---

## 6. Alternativas consideradas

1. **Endpoint Público:** Se descartó por ser una vulnerabilidad crítica de seguridad.
2. **Uso de Clientes Feign con Token de Sistema:** Se consideró usar un "Service Token" para la comunicación entre microservicios, pero se optó por la propagación del token del empleado para mantener la identidad real de quien realiza la acción en los logs de auditoría.

---

## 7. Resultados esperados

- Ejecución exitosa de los cambios de estado de pedidos con persistencia de trazabilidad completa.
- Cumplimiento de los requisitos de negocio que exigen conocer quién es el cliente en cada paso del proceso logístico.