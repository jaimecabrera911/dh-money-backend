# Plan de Casos de Prueba Detallado - DH Money Backend

## 1. MÓDULO DE AUTENTICACIÓN

### 1.1 Registro de Usuario (POST /api/auth/register)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| AUTH-001 | Registro exitoso con datos válidos | firstname: "Juan", lastname: "Pérez", dni: "12345678", email: "juan@test.com", phone: "1234567890", password: "Password123!", alias: "juan.perez" | Status: 200, Usuario creado con cuenta bancaria asociada | Alta |
| AUTH-002 | Registro con email duplicado | Email ya existente en BD | Status: 400, Error: "Email already exists" | Alta |
| AUTH-003 | Registro con DNI duplicado | DNI ya existente en BD | Status: 400, Error: "DNI already exists" | Alta |
| AUTH-004 | Registro con alias duplicado | Alias ya existente en BD | Status: 400, Error: "Alias already exists" | Alta |
| AUTH-005 | Registro con email inválido | email: "email-invalido" | Status: 400, Error de validación | Media |
| AUTH-006 | Registro con campos vacíos | firstname: "", lastname: "", etc. | Status: 400, Error de validación | Media |
| AUTH-007 | Registro con password débil | password: "123" | Status: 400, Error de validación | Media |
| AUTH-008 | Registro con DNI inválido | dni: "abc123" | Status: 400, Error de validación | Media |
| AUTH-009 | Registro con teléfono inválido | phone: "abc" | Status: 400, Error de validación | Baja |

### 1.2 Login de Usuario (POST /api/auth/login)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| AUTH-010 | Login exitoso | email: "juan@test.com", password: "Password123!" | Status: 200, JWT token válido | Alta |
| AUTH-011 | Login con email inexistente | email: "noexiste@test.com", password: "Password123!" | Status: 401, Error: "Invalid credentials" | Alta |
| AUTH-012 | Login con password incorrecta | email: "juan@test.com", password: "WrongPassword" | Status: 401, Error: "Invalid credentials" | Alta |
| AUTH-013 | Login con campos vacíos | email: "", password: "" | Status: 400, Error de validación | Media |
| AUTH-014 | Login con email inválido | email: "email-invalido", password: "Password123!" | Status: 400, Error de validación | Media |

### 1.3 Logout de Usuario (POST /api/auth/logout)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| AUTH-015 | Logout exitoso | Authorization: "Bearer valid-token" | Status: 200, Mensaje de logout exitoso | Alta |
| AUTH-016 | Logout sin token | Sin header Authorization | Status: 401, Error: "Unauthorized" | Alta |
| AUTH-017 | Logout con token inválido | Authorization: "Bearer invalid-token" | Status: 401, Error: "Invalid token" | Alta |

## 2. MÓDULO DE CUENTAS

### 2.1 Obtener Cuentas por Usuario (GET /api/accounts/user/{userId})

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| ACCOUNT-001 | Obtener cuentas propias | userId: 1, token del usuario 1 | Status: 200, Lista de cuentas del usuario | Alta |
| ACCOUNT-002 | Obtener cuentas de otro usuario | userId: 2, token del usuario 1 | Status: 403, Error: "Access denied" | Alta |
| ACCOUNT-003 | Obtener cuentas sin autenticación | userId: 1, sin token | Status: 401, Error: "Unauthorized" | Alta |
| ACCOUNT-004 | Obtener cuentas de usuario inexistente | userId: 999, token válido | Status: 404, Error: "User not found" | Media |

### 2.2 Obtener Cuenta por ID (GET /api/accounts/{id})

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| ACCOUNT-005 | Obtener cuenta propia | accountId: 1, token del propietario | Status: 200, Detalles de la cuenta | Alta |
| ACCOUNT-006 | Obtener cuenta ajena | accountId: 2, token de otro usuario | Status: 403, Error: "Access denied" | Alta |
| ACCOUNT-007 | Obtener cuenta inexistente | accountId: 999, token válido | Status: 404, Error: "Account not found" | Media |

### 2.3 Obtener Actividad de Cuenta (GET /api/accounts/{id}/activity)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| ACCOUNT-008 | Obtener actividad de cuenta propia | accountId: 1, token del propietario | Status: 200, Lista de transacciones ordenadas | Alta |
| ACCOUNT-009 | Obtener actividad de cuenta ajena | accountId: 2, token de otro usuario | Status: 403, Error: "Access denied" | Alta |
| ACCOUNT-010 | Obtener actividad sin transacciones | accountId: 1, cuenta sin movimientos | Status: 200, Lista vacía | Media |

## 3. MÓDULO DE TRANSACCIONES

### 3.1 Crear Transacción (POST /api/accounts/{accountId}/transactions)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| TRANS-001 | Crear transacción válida | accountId: 1, amount: 100.00, type: "INCOME" | Status: 200, Transacción creada, saldo actualizado | Alta |
| TRANS-002 | Crear transacción con monto negativo | accountId: 1, amount: -50.00 | Status: 400, Error: "Invalid amount" | Alta |
| TRANS-003 | Crear transacción con monto cero | accountId: 1, amount: 0.00 | Status: 400, Error: "Amount must be greater than zero" | Media |
| TRANS-004 | Crear transacción en cuenta ajena | accountId: 2, token de otro usuario | Status: 403, Error: "Access denied" | Alta |
| TRANS-005 | Crear transacción sin fondos suficientes | accountId: 1, amount: 10000.00, type: "EXPENSE" | Status: 400, Error: "Insufficient funds" | Alta |

### 3.2 Obtener Transacción (GET /api/accounts/{accountId}/transactions/{transactionId})

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| TRANS-006 | Obtener transacción válida | accountId: 1, transactionId: 1, token válido | Status: 200, Detalles de la transacción | Alta |
| TRANS-007 | Obtener transacción inexistente | accountId: 1, transactionId: 999 | Status: 404, Error: "Transaction not found" | Media |
| TRANS-008 | Obtener transacción de cuenta ajena | accountId: 2, transactionId: 1, token de otro usuario | Status: 403, Error: "Access denied" | Alta |

### 3.3 Obtener Últimas Transacciones (GET /api/accounts/{accountId}/transactions)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| TRANS-009 | Obtener últimas 5 transacciones | accountId: 1, token válido | Status: 200, Máximo 5 transacciones más recientes | Alta |
| TRANS-010 | Obtener transacciones de cuenta sin movimientos | accountId: 1, cuenta sin transacciones | Status: 200, Lista vacía | Media |

## 4. MÓDULO DE TRANSFERENCIAS

### 4.1 Crear Transferencia (POST /api/accounts/{accountId}/transferences)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| TRANSF-001 | Transferencia exitosa | accountId: 1, amount: 100.00, destination: "cuenta.destino" | Status: 200, Transferencia creada, saldos actualizados | Alta |
| TRANSF-002 | Transferencia sin fondos suficientes | accountId: 1, amount: 10000.00 | Status: 400, Error: "Insufficient funds" | Alta |
| TRANSF-003 | Transferencia a cuenta inexistente | accountId: 1, destination: "cuenta.inexistente" | Status: 404, Error: "Destination account not found" | Alta |
| TRANSF-004 | Transferencia con monto negativo | accountId: 1, amount: -50.00 | Status: 400, Error: "Invalid amount" | Media |
| TRANSF-005 | Transferencia con monto cero | accountId: 1, amount: 0.00 | Status: 400, Error: "Amount must be greater than zero" | Media |
| TRANSF-006 | Transferencia a cuenta propia | accountId: 1, destination: "mi.cuenta" | Status: 400, Error: "Cannot transfer to same account" | Media |

### 4.2 Obtener Transferencias (GET /api/accounts/{accountId}/transferences)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| TRANSF-007 | Obtener transferencias de cuenta propia | accountId: 1, token válido | Status: 200, Lista de transferencias | Alta |
| TRANSF-008 | Obtener transferencias de cuenta ajena | accountId: 2, token de otro usuario | Status: 403, Error: "Access denied" | Alta |

## 5. MÓDULO DE DEPÓSITOS

### 5.1 Crear Depósito (POST /api/accounts/{accountId}/deposits)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| DEPOSIT-001 | Depósito exitoso | accountId: 1, amount: 500.00, origin: "ATM" | Status: 200, Depósito creado, saldo actualizado | Alta |
| DEPOSIT-002 | Depósito con monto negativo | accountId: 1, amount: -100.00 | Status: 400, Error: "Invalid amount" | Media |
| DEPOSIT-003 | Depósito con monto cero | accountId: 1, amount: 0.00 | Status: 400, Error: "Amount must be greater than zero" | Media |
| DEPOSIT-004 | Depósito en cuenta ajena | accountId: 2, token de otro usuario | Status: 403, Error: "Access denied" | Alta |

## 6. MÓDULO DE TARJETAS

### 6.1 Crear Tarjeta (POST /api/accounts/{accountId}/cards)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| CARD-001 | Crear tarjeta de débito | accountId: 1, type: "DEBIT", brand: "VISA" | Status: 200, Tarjeta creada con número generado | Alta |
| CARD-002 | Crear tarjeta de crédito | accountId: 1, type: "CREDIT", brand: "MASTERCARD" | Status: 200, Tarjeta creada con límite asignado | Alta |
| CARD-003 | Crear tarjeta en cuenta ajena | accountId: 2, token de otro usuario | Status: 403, Error: "Access denied" | Alta |
| CARD-004 | Crear tarjeta con tipo inválido | accountId: 1, type: "INVALID" | Status: 400, Error: "Invalid card type" | Media |

### 6.2 Obtener Tarjetas (GET /api/accounts/{accountId}/cards)

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| CARD-005 | Obtener tarjetas de cuenta propia | accountId: 1, token válido | Status: 200, Lista de tarjetas | Alta |
| CARD-006 | Obtener tarjetas de cuenta ajena | accountId: 2, token de otro usuario | Status: 403, Error: "Access denied" | Alta |
| CARD-007 | Obtener tarjetas de cuenta sin tarjetas | accountId: 1, sin tarjetas | Status: 200, Lista vacía | Media |

### 6.3 Obtener Tarjeta por ID (GET /api/accounts/{accountId}/cards/{cardId})

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| CARD-008 | Obtener tarjeta válida | accountId: 1, cardId: 1, token válido | Status: 200, Detalles de la tarjeta | Alta |
| CARD-009 | Obtener tarjeta inexistente | accountId: 1, cardId: 999 | Status: 404, Error: "Card not found" | Media |
| CARD-010 | Obtener tarjeta de cuenta ajena | accountId: 2, cardId: 1, token de otro usuario | Status: 403, Error: "Access denied" | Alta |

### 6.4 Eliminar Tarjeta (DELETE /api/accounts/{accountId}/cards/{cardId})

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| CARD-011 | Eliminar tarjeta válida | accountId: 1, cardId: 1, token válido | Status: 204, Tarjeta eliminada | Alta |
| CARD-012 | Eliminar tarjeta inexistente | accountId: 1, cardId: 999 | Status: 404, Error: "Card not found" | Media |
| CARD-013 | Eliminar tarjeta de cuenta ajena | accountId: 2, cardId: 1, token de otro usuario | Status: 403, Error: "Access denied" | Alta |

## 7. MÓDULO DE USUARIOS

### 7.1 Obtener Usuario por ID (GET /api/users/{id})

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| USER-001 | Obtener usuario válido | userId: 1, token válido | Status: 200, Información del usuario | Alta |
| USER-002 | Obtener usuario inexistente | userId: 999, token válido | Status: 404, Error: "User not found" | Media |
| USER-003 | Obtener usuario sin autenticación | userId: 1, sin token | Status: 401, Error: "Unauthorized" | Alta |

## 8. CASOS DE PRUEBA DE SEGURIDAD

### 8.1 Autenticación y Autorización

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| SEC-001 | Acceso sin token JWT | Cualquier endpoint protegido sin Authorization header | Status: 401, Error: "Unauthorized" | Alta |
| SEC-002 | Token JWT expirado | Token expirado en Authorization header | Status: 401, Error: "Token expired" | Alta |
| SEC-003 | Token JWT malformado | Token inválido en Authorization header | Status: 401, Error: "Invalid token" | Alta |
| SEC-004 | Inyección SQL en parámetros | Parámetros con código SQL malicioso | Parámetros sanitizados, sin ejecución de SQL | Alta |
| SEC-005 | XSS en campos de texto | Scripts maliciosos en campos de entrada | Contenido escapado correctamente | Media |

### 8.2 Validación de Datos

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| VAL-001 | Campos requeridos vacíos | Campos obligatorios con valores null o vacíos | Status: 400, Errores de validación específicos | Alta |
| VAL-002 | Longitud máxima de campos | Strings que exceden límites definidos | Status: 400, Error de validación de longitud | Media |
| VAL-003 | Formato de email inválido | Emails con formato incorrecto | Status: 400, Error de validación de email | Media |
| VAL-004 | Números negativos donde no corresponde | Montos negativos en depósitos | Status: 400, Error de validación | Media |

## 9. CASOS DE PRUEBA DE RENDIMIENTO

### 9.1 Carga y Estrés

| ID | Caso de Prueba | Datos de Entrada | Resultado Esperado | Prioridad |
|----|----------------|------------------|-------------------|-----------|
| PERF-001 | 100 usuarios concurrentes | 100 requests simultáneos de login | Tiempo de respuesta < 2 segundos | Media |
| PERF-002 | 1000 transacciones por minuto | Alta frecuencia de transacciones | Sistema mantiene consistencia | Media |
| PERF-003 | Consulta de actividad con muchos registros | Cuenta con 10,000+ transacciones | Respuesta paginada en < 3 segundos | Baja |

## 10. CASOS DE PRUEBA DE INTEGRACIÓN

### 10.1 Flujos Completos

| ID | Caso de Prueba | Descripción | Resultado Esperado | Prioridad |
|----|----------------|-------------|-------------------|-----------|
| INT-001 | Flujo completo de registro y primera transacción | Registro → Login → Crear tarjeta → Hacer depósito | Todos los pasos exitosos, datos consistentes | Alta |
| INT-002 | Flujo de transferencia entre usuarios | Usuario A transfiere a Usuario B | Saldos actualizados correctamente en ambas cuentas | Alta |
| INT-003 | Flujo de múltiples operaciones concurrentes | Varias operaciones simultáneas en misma cuenta | Consistencia de datos mantenida | Alta |

## CRITERIOS DE ACEPTACIÓN GENERALES

- **Tiempo de Respuesta**: < 2 segundos para operaciones normales
- **Disponibilidad**: 99.9% uptime
- **Seguridad**: Todos los endpoints protegidos requieren autenticación
- **Consistencia**: Los saldos deben ser siempre consistentes
- **Auditabilidad**: Todas las transacciones deben quedar registradas
- **Validación**: Todos los inputs deben ser validados

## CONFIGURACIÓN DE DATOS DE PRUEBA

### Usuarios de Prueba
- **Usuario 1**: juan@test.com / Password123!
- **Usuario 2**: maria@test.com / Password123!
- **Usuario Admin**: admin@test.com / AdminPass123!

### Cuentas de Prueba
- **Cuenta 1**: Pertenece a Usuario 1, saldo inicial: $1000
- **Cuenta 2**: Pertenece a Usuario 2, saldo inicial: $500

### Configuración de Base de Datos
- Base de datos limpia antes de cada suite de pruebas
- Datos de prueba cargados automáticamente
- Rollback después de cada test individual