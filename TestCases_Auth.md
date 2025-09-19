# Planilla de Casos de Prueba - Funcionalidades de Autenticación

## Casos de Prueba para LOGIN

### TC_LOGIN_001 - Login con credenciales válidas
- **Objetivo**: Verificar que el usuario pueda iniciar sesión con credenciales correctas
- **Prerrequisitos**: Usuario registrado en el sistema
- **Pasos**:
  1. Navegar a la página de login
  2. Ingresar email válido: `test@example.com`
  3. Ingresar contraseña válida: `Password123`
  4. Hacer clic en "Iniciar sesión"
- **Resultado esperado**: Usuario redirigido al dashboard principal
- **Suite**: Smoke Test
- **Prioridad**: Alta

### TC_LOGIN_002 - Login con email inválido
- **Objetivo**: Verificar que el sistema rechace emails con formato incorrecto
- **Prerrequisitos**: Sistema disponible
- **Pasos**:
  1. Navegar a la página de login
  2. Ingresar email inválido: `invalid-email`
  3. Ingresar contraseña: `Password123`
  4. Hacer clic en "Iniciar sesión"
- **Resultado esperado**: Mensaje de error "Formato de email inválido"
- **Suite**: Regression Test
- **Prioridad**: Media

### TC_LOGIN_003 - Login con contraseña incorrecta
- **Objetivo**: Verificar que el sistema rechace contraseñas incorrectas
- **Prerrequisitos**: Usuario registrado en el sistema
- **Pasos**:
  1. Navegar a la página de login
  2. Ingresar email válido: `test@example.com`
  3. Ingresar contraseña incorrecta: `WrongPassword`
  4. Hacer clic en "Iniciar sesión"
- **Resultado esperado**: Mensaje de error "Credenciales inválidas"
- **Suite**: Regression Test
- **Prioridad**: Alta

### TC_LOGIN_004 - Login con campos vacíos
- **Objetivo**: Verificar validación de campos obligatorios
- **Prerrequisitos**: Sistema disponible
- **Pasos**:
  1. Navegar a la página de login
  2. Dejar campos email y contraseña vacíos
  3. Hacer clic en "Iniciar sesión"
- **Resultado esperado**: Mensajes de error "Email requerido" y "Contraseña requerida"
- **Suite**: Smoke Test
- **Prioridad**: Media

### TC_LOGIN_005 - Login con usuario bloqueado
- **Objetivo**: Verificar comportamiento con usuario bloqueado
- **Prerrequisitos**: Usuario bloqueado en el sistema
- **Pasos**:
  1. Navegar a la página de login
  2. Ingresar email de usuario bloqueado: `blocked@example.com`
  3. Ingresar contraseña: `Password123`
  4. Hacer clic en "Iniciar sesión"
- **Resultado esperado**: Mensaje "Usuario bloqueado. Contacte al administrador"
- **Suite**: Regression Test
- **Prioridad**: Alta

## Casos de Prueba para LOGOUT

### TC_LOGOUT_001 - Logout exitoso
- **Objetivo**: Verificar que el usuario pueda cerrar sesión correctamente
- **Prerrequisitos**: Usuario autenticado en el sistema
- **Pasos**:
  1. Estar logueado en el sistema
  2. Hacer clic en el botón "Cerrar sesión"
  3. Confirmar la acción si es requerido
- **Resultado esperado**: Usuario redirigido a la página de login, sesión cerrada
- **Suite**: Smoke Test
- **Prioridad**: Alta

### TC_LOGOUT_002 - Acceso a páginas protegidas después del logout
- **Objetivo**: Verificar que no se pueda acceder a páginas protegidas tras cerrar sesión
- **Prerrequisitos**: Usuario previamente autenticado
- **Pasos**:
  1. Realizar logout exitoso
  2. Intentar acceder directamente a una URL protegida (ej: /dashboard)
- **Resultado esperado**: Usuario redirigido a la página de login
- **Suite**: Regression Test
- **Prioridad**: Alta

### TC_LOGOUT_003 - Logout con sesión expirada
- **Objetivo**: Verificar comportamiento del logout cuando la sesión ya expiró
- **Prerrequisitos**: Sesión de usuario expirada
- **Pasos**:
  1. Esperar a que la sesión expire automáticamente
  2. Hacer clic en "Cerrar sesión"
- **Resultado esperado**: Usuario redirigido a login sin errores
- **Suite**: Regression Test
- **Prioridad**: Media

## Casos de Prueba para REGISTER

### TC_REGISTER_001 - Registro con datos válidos
- **Objetivo**: Verificar que un nuevo usuario pueda registrarse correctamente
- **Prerrequisitos**: Email no registrado previamente
- **Pasos**:
  1. Navegar a la página de registro
  2. Ingresar nombre: `Juan Pérez`
  3. Ingresar email: `nuevo@example.com`
  4. Ingresar contraseña: `Password123`
  5. Confirmar contraseña: `Password123`
  6. Hacer clic en "Registrarse"
- **Resultado esperado**: Usuario registrado exitosamente, redirigido al dashboard o página de confirmación
- **Suite**: Smoke Test
- **Prioridad**: Alta

### TC_REGISTER_002 - Registro con email ya existente
- **Objetivo**: Verificar que no se permita registrar un email ya existente
- **Prerrequisitos**: Email ya registrado en el sistema
- **Pasos**:
  1. Navegar a la página de registro
  2. Ingresar nombre: `Juan Pérez`
  3. Ingresar email existente: `test@example.com`
  4. Ingresar contraseña: `Password123`
  5. Confirmar contraseña: `Password123`
  6. Hacer clic en "Registrarse"
- **Resultado esperado**: Mensaje de error "El email ya está registrado"
- **Suite**: Regression Test
- **Prioridad**: Alta

### TC_REGISTER_003 - Registro con contraseñas no coincidentes
- **Objetivo**: Verificar validación de confirmación de contraseña
- **Prerrequisitos**: Sistema disponible
- **Pasos**:
  1. Navegar a la página de registro
  2. Ingresar nombre: `Juan Pérez`
  3. Ingresar email: `nuevo@example.com`
  4. Ingresar contraseña: `Password123`
  5. Confirmar contraseña: `DifferentPassword`
  6. Hacer clic en "Registrarse"
- **Resultado esperado**: Mensaje de error "Las contraseñas no coinciden"
- **Suite**: Smoke Test
- **Prioridad**: Media

### TC_REGISTER_004 - Registro con contraseña débil
- **Objetivo**: Verificar validación de fortaleza de contraseña
- **Prerrequisitos**: Sistema disponible
- **Pasos**:
  1. Navegar a la página de registro
  2. Ingresar nombre: `Juan Pérez`
  3. Ingresar email: `nuevo@example.com`
  4. Ingresar contraseña débil: `123`
  5. Confirmar contraseña: `123`
  6. Hacer clic en "Registrarse"
- **Resultado esperado**: Mensaje de error sobre requisitos de contraseña
- **Suite**: Regression Test
- **Prioridad**: Media

### TC_REGISTER_005 - Registro con campos obligatorios vacíos
- **Objetivo**: Verificar validación de campos obligatorios
- **Prerrequisitos**: Sistema disponible
- **Pasos**:
  1. Navegar a la página de registro
  2. Dejar todos los campos vacíos
  3. Hacer clic en "Registrarse"
- **Resultado esperado**: Mensajes de error para todos los campos obligatorios
- **Suite**: Smoke Test
- **Prioridad**: Media

### TC_REGISTER_006 - Registro con formato de email inválido
- **Objetivo**: Verificar validación de formato de email
- **Prerrequisitos**: Sistema disponible
- **Pasos**:
  1. Navegar a la página de registro
  2. Ingresar nombre: `Juan Pérez`
  3. Ingresar email inválido: `email-invalido`
  4. Ingresar contraseña: `Password123`
  5. Confirmar contraseña: `Password123`
  6. Hacer clic en "Registrarse"
- **Resultado esperado**: Mensaje de error "Formato de email inválido"
- **Suite**: Regression Test
- **Prioridad**: Media

## Resumen de Clasificación

### Suite de Smoke Test (6 casos)
- TC_LOGIN_001 - Login con credenciales válidas
- TC_LOGIN_004 - Login con campos vacíos
- TC_LOGOUT_001 - Logout exitoso
- TC_REGISTER_001 - Registro con datos válidos
- TC_REGISTER_003 - Registro con contraseñas no coincidentes
- TC_REGISTER_005 - Registro con campos obligatorios vacíos

### Suite de Regression Test (8 casos)
- TC_LOGIN_002 - Login con email inválido
- TC_LOGIN_003 - Login con contraseña incorrecta
- TC_LOGIN_005 - Login con usuario bloqueado
- TC_LOGOUT_002 - Acceso a páginas protegidas después del logout
- TC_LOGOUT_003 - Logout con sesión expirada
- TC_REGISTER_002 - Registro con email ya existente
- TC_REGISTER_004 - Registro con contraseña débil
- TC_REGISTER_006 - Registro con formato de email inválido