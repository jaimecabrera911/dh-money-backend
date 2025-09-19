### Plan de Pruebas: Autenticación

**Funcionalidades:** Registro, Inicio de Sesión, Cierre de Sesión

**Objetivo:** Verificar que las funcionalidades de autenticación (registro, inicio de sesión y cierre de sesión) funcionen de forma correcta y segura.

---

### Organización de las Pruebas Exploratorias

#### 1. Sesiones

*   **Sesión 1: Registro de Usuario (Camino Feliz)**
    *   **Objetivo:** Probar el proceso de registro de usuario con datos válidos.
    *   **Duración:** 30 minutos
    *   **Tester:** Tester 1

*   **Sesión 2: Registro de Usuario (Caminos Alternativos y Errores)**
    *   **Objetivo:** Probar el proceso de registro de usuario con datos inválidos, duplicados e incompletos.
    *   **Duración:** 45 minutos
    *   **Tester:** Tester 1

*   **Sesión 3: Inicio de Sesión de Usuario (Camino Feliz)**
    *   **Objetivo:** Probar el proceso de inicio de sesión de usuario con credenciales válidas.
    *   **Duración:** 20 minutos
    *   **Tester:** Tester 2

*   **Sesión 4: Inicio de Sesión de Usuario (Caminos Alternativos y Errores)**
    *   **Objetivo:** Probar el proceso de inicio de sesión de usuario con credenciales inválidas y usuarios inexistentes.
    *   **Duración:** 30 minutos
    *   **Tester:** Tester 2

*   **Sesión 5: Cierre de Sesión de Usuario**
    *   **Objetivo:** Probar el proceso de cierre de sesión de usuario.
    *   **Duración:** 15 minutos
    *   **Tester:** Tester 2

#### 2. Tours

*   **Tour 1: El Tour del "Nuevo Usuario"**
    *   **Descripción:** Este tour sigue el camino de un nuevo usuario, desde el registro hasta su primer inicio de sesión y posterior cierre de sesión.
    *   **Pasos:**
        1.  Registrar un nuevo usuario.
        2.  Iniciar sesión con las credenciales del nuevo usuario.
        3.  Cerrar sesión.

*   **Tour 2: El Tour de los "Datos Inválidos"**
    *   **Descripción:** Este tour se enfoca en cómo el sistema maneja datos inválidos durante el registro y el inicio de sesión.
    *   **Pasos:**
        1.  Intentar registrar un usuario con un correo electrónico existente.
        2.  Intentar registrar un usuario con un DNI existente.
        3.  Intentar registrar un usuario con campos obligatorios faltantes.
        4.  Intentar iniciar sesión con una contraseña incorrecta.
        5.  Intentar iniciar sesión con un correo electrónico inexistente.

*   **Tour 3: El Tour de "Seguridad"**
    *   **Descripción:** Este tour se enfoca en los aspectos de seguridad del proceso de autenticación.
    *   **Pasos:**
        1.  Verificar que la contraseña no se devuelva en la respuesta de registro.
        2.  Verificar que se genere un JWT al iniciar sesión correctamente.
        3.  Verificar que no se pueda acceder a los endpoints protegidos sin un JWT válido.
        4.  Verificar que el proceso de cierre de sesión invalide el token del lado del cliente.

#### 3. Escenarios y Flujos de Trabajo

**Escenario 1: Registro de Usuario Exitoso**

*   **Flujo de trabajo:**
    1.  **Dado** que un usuario proporciona todos los datos válidos requeridos (nombre, apellido, dni, email, teléfono, contraseña, alias).
    2.  **Cuando** el usuario envía el formulario de registro.
    3.  **Entonces** el sistema crea un nuevo usuario en la base de datos.
    4.  **Y** el sistema crea una nueva cuenta asociada al usuario, con un CVU generado y un saldo inicial de 0.
    5.  **Y** el sistema devuelve una respuesta de éxito con el ID de la cuenta, el correo electrónico del usuario y el ID del usuario.

**Escenario 2: Registro de Usuario con Datos Duplicados**

*   **Flujo de trabajo:**
    1.  **Dado** que un usuario proporciona un correo electrónico o DNI que ya existe en la base de datos.
    2.  **Cuando** el usuario envía el formulario de registro.
    3.  **Entonces** el sistema devuelve un mensaje de error indicando que el usuario ya existe.
    4.  **Y** no se crea ningún nuevo usuario o cuenta.

**Escenario 3: Registro de Usuario con Datos Inválidos**

*   **Flujo de trabajo:**
    1.  **Dado** que un usuario proporciona datos inválidos (por ejemplo, un formato de correo electrónico no válido, un campo en blanco).
    2.  **Cuando** el usuario envía el formulario de registro.
    3.  **Entonces** el sistema devuelve un mensaje de error indicando qué campos no son válidos.
    4.  **Y** no se crea ningún nuevo usuario o cuenta.

**Escenario 4: Inicio de Sesión de Usuario Exitoso**

*   **Flujo de trabajo:**
    1.  **Dado** que un usuario registrado proporciona su correo electrónico y contraseña correctos.
    2.  **Cuando** el usuario envía el formulario de inicio de sesión.
    3.  **Entonces** el sistema autentica al usuario.
    4.  **Y** el sistema genera y devuelve un JWT.

**Escenario 5: Inicio de Sesión de Usuario con Contraseña Incorrecta**

*   **Flujo de trabajo:**
    1.  **Dado** que un usuario registrado proporciona su correo electrónico correcto pero una contraseña incorrecta.
    2.  **Cuando** el usuario envía el formulario de inicio de sesión.
    3.  **Entonces** el sistema devuelve un mensaje de error que indica que las credenciales no son válidas.
    4.  **Y** no se devuelve ningún JWT.

**Escenario 6: Inicio de Sesión de Usuario con Usuario Inexistente**

*   **Flujo de trabajo:**
    1.  **Dado** que un usuario proporciona un correo electrónico que no está registrado en el sistema.
    2.  **Cuando** el usuario envía el formulario de inicio de sesión.
    3.  **Entonces** el sistema devuelve un mensaje de error indicando que no se encontró el usuario.
    4.  **Y** no se devuelve ningún JWT.

**Escenario 7: Cierre de Sesión de Usuario Exitoso**

*   **Flujo de trabajo:**
    1.  **Dado** un usuario que ha iniciado sesión.
    2.  **Cuando** el usuario solicita cerrar la sesión.
    3.  **Entonces** el sistema devuelve un mensaje de éxito.
    4.  **Y** el cliente es responsable de eliminar el JWT.

**Escenario 8: Acceso a un Recurso Protegido sin un Token**

*   **Flujo de trabajo:**
    1.  **Dado** un usuario que no ha iniciado sesión (no tiene un JWT).
    2.  **Cuando** el usuario intenta acceder a un recurso protegido.
    3.  **Entonces** el sistema devuelve un error de "No autorizado".

**Escenario 9: Acceso a un Recurso Protegido con un Token Inválido**

*   **Flujo de trabajo:**
    1.  **Dado** un usuario con un JWT inválido o caducado.
    2.  **Cuando** el usuario intenta acceder a un recurso protegido.
    3.  **Entonces** el sistema devuelve un error de "No autorizado".