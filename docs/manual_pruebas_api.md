# 📖 Manual de Pruebas API: Cronoclase (Completo)

Este manual detalla el flujo completo para probar la API, incluyendo la seguridad JWT y las lógicas de negocio implementadas.

---

## 🔐 FASE 0: Autenticación y Seguridad

Ahora la API está protegida. Para probar cualquier endpoint (excepto login y registro), debes obtener un token.

### 1. Iniciar Sesión
- **Endpoint**: `POST /api/auth/login`
- **Body**:
```json
{
  "email": "oak@pokemon.com",
  "contrasena": "password123"
}
```
- **Acción**: Copia el valor de `"token"` de la respuesta.
- **Configuración en Postman**: En la pestaña **Auth**, selecciona **Bearer Token** y pega el código.

---

## 🟢 FASE 1: Configuración de Datos Base

### 2. Crear un Curso
- **Endpoint**: `POST /api/curso`
- **Body**: `{"nombre": "Java Spring", "descripcion": "Backend"}`

### 3. Crear un Grupo (con Capacidad)
- **Endpoint**: `POST /api/grupo`
- **Body**:
```json
{
  "nombre": "Grupo A",
  "dia": "LUNES",
  "jornada": "MAÑANA",
  "cursoId": 1,
  "profesorId": 1,
  "capacidad": 2
}
```

---

## 🟡 FASE 2: Pruebas de Lógica de Negocio

### 4. Prueba: Anti-Choque de Horarios
Intenta crear otro grupo para el **mismo profesor** el **mismo día y jornada**.
- **Resultado esperado**: Error 500/400 con mensaje: *"El profesor ya tiene un grupo asignado en ese día y jornada."*

### 5. Prueba: Duplicidad y Cupos (Matrícula)
- **Matricular Estudiante 1**: `POST /api/matricula` con `estudianteId: 1, grupoId: 1`. (Éxito)
- **Re-matricular Estudiante 1**: Intenta lo mismo.
    - **Resultado esperado**: Error: *"El estudiante ya se encuentra matriculado en este grupo."*
- **Matricular Estudiante 2 y 3**: Si la capacidad era 2, el Estudiante 3 debe fallar.
    - **Resultado esperado**: Error: *"El grupo ha alcanzado su capacidad máxima (2)."*

### 6. Prueba: Tope de Porcentajes (Evaluaciones)
- **Crear Evaluación 1**: `porcentaje: 60.0` (Éxito)
- **Crear Evaluación 2**: `porcentaje: 50.0`
    - **Resultado esperado**: Error: *"La suma de porcentajes del grupo excedería el 100%. Espacio disponible: 40.0%"*

---

## 🔴 FASE 3: Entregas y Archivos

### 7. Prueba: Extensiones de Archivo
- **Intento Fallido**: `POST /api/entrega` con `archivoUrl: "virus.exe"`.
    - **Resultado esperado**: Error: *"Formato de archivo no permitido. Solo se aceptan: [.pdf, .zip, .rar, .docx, .png, .jpg]"*
- **Intento Exitoso**: Usa `archivoUrl: "tarea.pdf"`.

### 8. Prueba: Estado Automático (Tarde/A Tiempo)
- Si la `fechaEntrega` de la evaluación era `2026-05-10`:
    - `fechaEntregaReal: "2026-05-11"` -> Estado: `TARDE`.
    - `fechaEntregaReal: "2026-05-09"` -> Estado: `ENTREGADO`.

---

## 🛠️ Notas Adicionales
- **Swagger**: Puedes usar `http://localhost:8080/swagger-ui.html`. Usa el botón **Authorize** para pegar tu token JWT una sola vez y probar todo desde el navegador.
- **Roles**: Recuerda que si logueas como `ESTUDIANTE`, no podrás crear grupos ni calificar entregas.
