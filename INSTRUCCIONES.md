# EsSalud – Plataforma de citas médicas (Java + MySQL/XAMPP)

Aplicación de escritorio en **Java puro (Swing)** conectada a **MySQL (XAMPP)** mediante JDBC.
Sin HTML, CSS ni JavaScript. Arquitectura **MVC + DAO + capas**, como lo define la sección 3.8 del informe.

---

## 1. Qué necesitas instalado

| Programa | Para qué | Cómo comprobarlo |
|---|---|---|
| **JDK 17 o superior** (21 también sirve) | compilar y ejecutar Java | abre `cmd` y escribe `javac -version` |
| **XAMPP** | trae el servidor MySQL | debe abrir el *XAMPP Control Panel* |
| **Conector MySQL** (`.jar`) | permite que Java hable con MySQL | lo descargas en el paso 3 |

> Si `javac -version` dice "no se reconoce el comando", instala el JDK (por ejemplo Temurin 17 o 21) y vuelve a abrir `cmd`.
> Con solo el JRE no compila: necesitas el **JDK**.

---

## 2. Paso a paso para ejecutarlo (Windows)

### Paso 1 – Descomprimir
Descomprime el zip en una carpeta sencilla, por ejemplo `C:\proyectos\essalud-citas-java`.
Evita rutas con caracteres raros.

### Paso 2 – Encender MySQL en XAMPP
1. Abre **XAMPP Control Panel**.
2. En la fila **MySQL** pulsa **Start**. Debe ponerse en verde y mostrar el puerto **3306**.
3. *Apache no es necesario*, solo si quieres ver la base en phpMyAdmin (paso 6).

> Si MySQL se pone en rojo: otro programa usa el puerto 3306. Cierra otros MySQL/MariaDB o cambia el puerto
> (en ese caso cambia también el `3306` en `config/db.properties`).

### Paso 3 – Descargar el conector de MySQL
1. Descarga este archivo: https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar
2. Cópialo dentro de la carpeta **`lib`** del proyecto.
   Debe quedar así: `essalud-citas-java\lib\mysql-connector-j-8.4.0.jar`

### Paso 4 – Revisar la conexión
Abre `config/db.properties`. Por defecto XAMPP usa:
```
db.user=root
db.password=
```
(contraseña vacía). Si tú le pusiste contraseña a MySQL, escríbela en `db.password=`.
**No necesitas crear la base de datos a mano**: la aplicación crea `essalud_citas`, las tablas y los datos de prueba al iniciar.

### Paso 5 – Ejecutar
**Opción A (la más fácil):** doble clic en **`ejecutar.bat`**. Compila y abre la ventana de inicio de sesión.

**Opción B – Con un IDE** (NetBeans, IntelliJ, Eclipse o VS Code):
- *Proyecto Maven (recomendado):* abre la carpeta como proyecto Maven (`pom.xml`). El IDE descarga el conector solo.
  Ejecuta la clase `pe.edu.utp.essalud.Main`.
- *Sin Maven:* crea un proyecto Java, copia la carpeta `src/main/java`, agrega `lib/mysql-connector-j-8.4.0.jar`
  a las librerías del proyecto y ejecuta `Main`. Asegúrate de que el directorio de trabajo sea la carpeta del proyecto
  (así encuentra `config/db.properties`).

**Opción C – Maven por consola:** `mvn compile exec:java` (desde la carpeta del proyecto).

### Paso 6 – (Opcional) Ver los datos en phpMyAdmin
En XAMPP inicia también **Apache** y entra a http://localhost/phpmyadmin → base **essalud_citas**.
Verás las tablas: `especialidad`, `medico`, `agenda_medica`, `turno`, `asegurado`, `usuario`, `cita_medica`, `notificacion`.
(El archivo `sql/schema.sql` tiene el mismo esquema por si tu docente pide crearlo manualmente: pestaña *Importar*.)

---

## 3. Usuarios de prueba

| Rol | DNI | Contraseña |
|---|---|---|
| Paciente / Asegurado | `70000001` | `paciente123` |
| Paciente vulnerable (prioritario) | `70000002` | `paciente123` |
| Personal de Admisión / Coordinador | `10000001` | `admin123` |
| Médico (Dr. Carlos Mendoza) | `20000001` | `medico123` |

También puedes crear tu propio asegurado con **“Registrarme como asegurado”**.

## 4. Guion de prueba para la demo / sustentación

1. **RF-01** Inicia sesión como `70000001`. Prueba una contraseña incorrecta (debe mostrar error).
2. **RF-02** Pestaña *Consultar y reservar*: filtra por especialidad, médico y fecha (formato `AAAA-MM-DD`).
3. **RF-03** Selecciona un horario → *Reservar cita*. La cita queda `CONFIRMADA` y verás en la consola la notificación (RF-04).
4. **Doble reserva:** abre dos veces la app (dos sesiones), intenta reservar el mismo turno: la segunda recibe “ya no está disponible”.
5. **RF-05** Pestaña *Mis citas* → *Reprogramar*: elige otro horario; el turno anterior vuelve a quedar libre.
6. **RF-06** *Cancelar cita*: estado `CANCELADA` y el turno se libera.
7. **RF-07** Cierra sesión, entra como `10000001`: consulta la agenda, **crea turnos** (rango horario + duración),
   **bloquea/desbloquea** un turno. Un turno con cita asignada no se puede bloquear.
8. Entra como `20000001` (médico): solo ve su propia agenda (solo lectura). Los pacientes vulnerables aparecen como “Prioritario”.

---

## 5. Arquitectura (cómo se relaciona con el informe)

```
pe.edu.utp.essalud
├── Main                     Punto de entrada
├── view/                    VISTA (MVC) – ventanas Swing, sin lógica
├── controller/              CONTROLADOR (MVC) – recibe eventos de la vista y llama a los servicios
├── service/                 CAPA DE LÓGICA DE NEGOCIO (el "Modelo" de MVC del informe)
│                            Autenticacion, Disponibilidad, Cita, Agenda, Notificacion
├── dao/                     CAPA DE ACCESO A DATOS – interfaces DAO
│   └── impl/                implementaciones JDBC para MySQL
├── model/                   Clases de entidad (Asegurado, CitaMedica, Turno, Medico, Especialidad, Usuario)
├── config/                  Conexión (Conexion), transacciones, creación de tablas y datos de demo
└── util/                    Excepciones, fechas y hash de contraseñas
```

Flujo de "Programar cita" (igual al de la figura Y del informe):
`PacienteView → PacienteController → CitaService (reglas de negocio) → CitaDAO/TurnoDAO → MySQL`

Reglas de negocio implementadas en `CitaService` / `AgendaService`:
- Evita la **doble reserva** (UPDATE condicional del turno dentro de una **transacción**).
- Un asegurado no puede tener dos citas el mismo día y hora.
- Reprogramar: si el nuevo turno falla, **se conserva la cita original**.
- Cancelar libera el turno; no se puede cancelar/reprogramar una cita pasada.
- Falla de notificación **no** cancela la cita (caso de uso “Confirmar cita”).
- No se bloquea un turno que ya tiene cita; no se crean turnos en conflicto de horario.

## 6. Diferencias con el informe (para que las puedas justificar)

- El modelo físico agrega a **`turno`** las columnas `fecha` y `bloqueado` (sin fecha no se puede buscar disponibilidad por día),
  y las tablas **`usuario`** (DNI + contraseña con rol) y **`notificacion`** (registro de avisos).
- La columna `year` se llama `anio` (evita palabra reservada).
- **Microservicios / API REST / balanceadores / WCAG 2.1:** el informe los plantea, pero esta versión es una aplicación de
  escritorio por capas (monolito). Para el curso demuestra MVC + DAO + capas; no implementa microservicios.
- **Notificaciones:** son simuladas (se imprimen en consola y se guardan en `notificacion`). Para SMS/correo reales se
  implementaría la interfaz `CanalNotificacion`.
- **Priorización por vulnerabilidad:** el sistema registra la condición y la muestra como “Prioritario” en la agenda,
  pero todavía no reordena la asignación de turnos.
- No se implementaron cronograma, integración con SIGH/SIGA ni pruebas de carga.

## 7. Problemas frecuentes

| Mensaje / síntoma | Solución |
|---|---|
| “No se pudo conectar… MySQL” | Inicia **MySQL** en XAMPP (verde). Revisa usuario/contraseña en `config/db.properties`. |
| `No suitable driver found` / `ClassNotFoundException: com.mysql...` | Falta el `.jar` en `lib/` (o la dependencia Maven). Paso 3. |
| `Access denied for user 'root'` | Tu MySQL tiene contraseña: ponla en `db.password=`. |
| `javac no se reconoce` | Instala el **JDK 17+** y reabre la consola. |
| `Communications link failure` | MySQL apagado o puerto distinto de 3306. |
| `Unknown system variable ...` al conectar con una versión muy nueva de MariaDB/MySQL | Usa el conector 8.4.0 indicado (o más reciente). |
| No aparecen horarios | Los turnos se generan para los próximos 7 días hábiles al iniciar; los sábados y domingos no hay. Crea turnos como Admisión. |
| Quieres reiniciar los datos | En phpMyAdmin elimina la base `essalud_citas` y vuelve a ejecutar la app. |
