# Architectural Decision Record (ADR)

**Título:** Acceso Propio y por Rol al Endpoint de Consulta de Usuarios por ID  
**Versión:** MADR v2.1  
**Estado:** Aprobado  
**Fecha:** 2026-12-04  
**Reemplaza a:** ADR 0012

---

## 1. Contexto y Problema

La ADR 0012 abrió `GET /api/usuarios/{id}` a los roles **ADMIN**, **OWNER** y **EMPLOYEE**, pero dejó fuera al **CLIENT**.

El microservicio de **Plazoleta** llama a este endpoint reenviando el token de quien hace la petición. Cuando un cliente crea o cancela un pedido, Plazoleta consulta los datos del propio cliente (correo para la trazabilidad, celular para el SMS) con el token del cliente. Usuarios responde **403** y el flujo del cliente no puede completarse.

Además, la ADR 0012 permite que un **propietario** consulte a cualquier usuario, aunque ningún flujo actual lo necesita: el propietario solo usa `check-role`.

**Regla de negocio deseada:**

- El administrador puede ver a todos los usuarios.
- Cada usuario puede verse a sí mismo.
- El propietario debería ver a los usuarios de sus restaurantes.
- El empleado necesita los datos del cliente de los pedidos de su restaurante.

**Limitación:** el microservicio de Usuarios no conoce qué empleado trabaja en qué restaurante ni qué cliente tiene pedidos en cuál. Esa relación vive en Plazoleta. Usuarios solo puede verificar dos cosas por sí mismo: el **rol** y si el id consultado es **el del propio usuario**.

---

## 2. Fuerzas

- **Seguridad (Principio de Menor Privilegio):** cada rol debe acceder solo a la información que necesita.
- **Continuidad de los flujos:** el cliente debe poder crear y cancelar pedidos, y el empleado debe poder cambiar estados y notificar al cliente.
- **Responsabilidad de los datos:** cada servicio debe autorizar lo que conoce; Usuarios no debe depender de datos de Plazoleta.
- **Simplicidad:** la solución debe ser pequeña, explicable y verificable con tests.

---

## 3. Decisión

Reemplazar la regla por rol de la ADR 0012 por una regla de **acceso propio más roles con acceso completo**:

| Rol | Puede consultar |
|---|---|
| ADMINISTRADOR | Cualquier usuario |
| EMPLEADO | Cualquier usuario (lo necesita para obtener el correo y el celular del cliente del pedido) |
| PROPIETARIO | Solo su propio usuario |
| CLIENTE | Solo su propio usuario |
| Sin token | Nadie (401) |

El empleado conserva el acceso completo porque Plazoleta ya valida, antes de pedir los datos del cliente, que el pedido pertenezca al restaurante del empleado (`OrderUseCase.validateOrder`).

**Implementación:**

- `UserAccessPolicy.canReadUser(authentication, id)` concentra la regla en una sola clase.
- `WebSecurityConfig`:
  `.antMatchers(HttpMethod.GET, "/api/usuarios/{id}").access("@userAccessPolicy.canReadUser(authentication, #id)")`
- `JwtFilter` guarda el `CustomUserDetails` como principal (antes guardaba solo el correo), para poder comparar el id del usuario autenticado con el id consultado. Tampoco guarda el hash de la contraseña como credencial.

---

## 4. Estado

✅ **Aprobado.** Reemplaza a la ADR 0012.

---

## 5. Consecuencias

**Positivas:**
- **Flujos del cliente operativos:** el cliente puede crear y cancelar pedidos sin recibir 403.
- **Menor exposición que la ADR 0012:** el propietario deja de poder consultar los datos personales de cualquier usuario.
- **Regla en un solo lugar:** `UserAccessPolicy` es fácil de leer y está cubierta por `UserRestControllerSecurityTest` (un caso por rol).
- **Principal con id:** el usuario autenticado ahora expone su id, lo que habilita futuras reglas de acceso propio.

**Negativas:**
- **El empleado sigue pudiendo leer cualquier usuario** si llama directamente al microservicio de Usuarios sin pasar por Plazoleta. Es un riesgo aceptado: la validación de la relación pedido–restaurante vive en Plazoleta.
- **"El propietario ve a los usuarios de sus restaurantes" no está implementado,** porque Usuarios no puede evaluarlo.
- **Plazoleta sigue reenviando el token del usuario final** en las llamadas entre servicios, así que los permisos del usuario siguen limitando las llamadas internas.

---

## 6. Alternativas consideradas

1. **Mantener la ADR 0012 y agregar CLIENT a la lista de roles:** se descartó porque cualquier cliente podría consultar los datos de cualquier usuario.
2. **Credencial de servicio para las llamadas de Plazoleta a Usuarios:** `GET /api/usuarios/{id}` quedaría solo para ADMIN y para el propio usuario, y Plazoleta, después de validar la relación, consultaría los datos de contacto con su propia identidad (API key interna o token de servicio). Cierra el hueco del empleado y permitiría que el propietario consulte a sus empleados mediante un endpoint de Plazoleta. **Se pospone** porque afecta a dos microservicios y requiere elegir el mecanismo de autenticación entre servicios. El argumento de la ADR 0012 para descartarla (conservar la identidad real en la auditoría) ya no aplica: Plazoleta toma el id del empleado de su propio token para la trazabilidad, no de la respuesta de Usuarios.
3. **Replicar en Usuarios la relación con los restaurantes** (guardar el restaurante de cada empleado o consultar a Plazoleta): se descartó porque duplica datos o crea una dependencia circular Usuarios → Plazoleta.

---

## 7. Resultados esperados

- El cliente crea y cancela pedidos sin errores de autorización.
- Cada rol obtiene la respuesta esperada al consultar `GET /api/usuarios/{id}`, verificada por `UserRestControllerSecurityTest`.
- La alternativa 2 queda documentada como siguiente paso para aplicar el principio de menor privilegio también al empleado.
