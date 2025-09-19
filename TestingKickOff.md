**Plan de Pruebas**

Este documento establece las directrices y criterios para la realización eficiente y efectiva de pruebas en el desarrollo de software. A continuación, se detallan los aspectos clave solicitados:

---

### 1. **¿Cómo escribir un caso de prueba?**

Un caso de prueba debe ser claro, conciso y reproducible. Se recomienda seguir la siguiente estructura:

- **Título del caso de prueba**: Descripción breve y descriptiva del objetivo.
- **Objetivo**: Qué funcionalidad o requisito se está probando.
- **Prerrequisitos**: Condiciones necesarias antes de ejecutar el caso (ej. sesión iniciada, datos previos).
- **Pasos a seguir**: Lista numerada de acciones que debe realizar el tester.
- **Datos de entrada**: Valores específicos utilizados en cada paso.
- **Resultado esperado**: Lo que debe ocurrir si el sistema funciona correctamente.
- **Resultado real**: Espacio para registrar lo observado durante la ejecución.
- **Estado del caso**: Aprobado, fallido, bloqueado, pendiente.

Ejemplo:
> **Título:** Validar login con credenciales correctas
> **Objetivo:** Verificar que el usuario pueda ingresar al sistema con credenciales válidas
> **Prerrequisitos:** El sistema está disponible y el usuario tiene una cuenta activa
> **Pasos:**
> 1. Navegar a la página de inicio de sesión
> 2. Ingresar el correo electrónico: `usuario@test.com`
> 3. Ingresar la contraseña: `Contraseña123`
> 4. Hacer clic en "Iniciar sesión"
> **Resultado esperado:** El usuario es redirigido a la página principal del sistema

---

### 2. **¿Cómo reportar un defecto?**

Para asegurar una comunicación clara y eficiente, todos los defectos deben reportarse siguiendo esta plantilla:

- **Título del defecto**: Breve descripción del problema (ej. "Error al guardar formulario de contacto").
- **Descripción detallada**: Explicación completa del fallo, incluyendo pasos para reproducirlo.
- **Pasos para reproducir**: Lista ordenada de acciones que llevan al error.
- **Entorno de prueba**: Plataforma, navegador, versión del software, dispositivo, etc.
- **Gravedad**: Bajo, Medio, Alto, Crítico.
- **Prioridad**: Baja, Media, Alta, Urgente.
- **Adjuntos**: Capturas de pantalla, logs, videos si es necesario.
- **Estado**: Nuevo, En revisión, Reproducido, Corregido, Cerrado.

Ejemplo:
> **Título:** Error 500 al intentar enviar mensaje desde chat
> **Descripción:** Al hacer clic en "Enviar", se muestra un mensaje de error interno del servidor.
> **Pasos para reproducir:**
> 1. Abrir aplicación web
> 2. Iniciar sesión como usuario regular
> 3. Ir al chat con un contacto
> 4. Escribir un mensaje y hacer clic en "Enviar"
> **Entorno:** Chrome v120, Windows 11, Versión 2.3.1 del sistema
> **Gravedad:** Alto
> **Prioridad:** Alta
> **Adjuntos:** [captura_errores.png]

---

### 3. **Criterio para incluir un caso de prueba en una suite de humo**

Una **suite de humo** (pruebas de humo) se enfoca en verificar que las funcionalidades principales del sistema estén funcionando tras una nueva entrega o deploy. Los criterios para incluir un caso de prueba en esta suite son:

- La funcionalidad es crítica para el uso básico del sistema (ej. login, navegación principal, guardado de datos).
- El caso de prueba debe ser rápido de ejecutar (menos de 5 minutos).
- Debe cubrir una funcionalidad que no dependa de otras complejas o externas.
- Debe haber sido validada en versiones anteriores como parte del proceso de integración.
- No debe requerir configuraciones especiales o datos complejos.

Ejemplo: Verificación de acceso al sistema, carga de la página principal, envío de un formulario básico.

---

### 4. **Criterio para incluir un caso de prueba en una suite de regresión**

La **suite de regresión** asegura que cambios recientes no hayan afectado funcionalidades ya implementadas. Los criterios para incluir un caso de prueba son:

- La funcionalidad ha sido modificada, mejorada o corregida en versiones anteriores.
- Ha sido identificada como punto crítico por historial de errores.
- Está relacionada con áreas de alto riesgo (seguridad, pagos, autenticación).
- Se ha ejecutado anteriormente y ha detectado defectos.
- Cubre flujos de negocio principales o transacciones clave.

Además, se recomienda mantener un registro de casos de regresión actualizado, eliminando aquellos que ya no sean relevantes debido a cambios en el producto.

---

Este plan de pruebas garantiza coherencia, calidad y eficiencia en los procesos de verificación del software.