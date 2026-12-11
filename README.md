# EsSalud – Plataforma de citas médicas

Sistema de escritorio en **Java (Swing)** conectado a **MySQL (XAMPP)** para optimizar la gestión de citas médicas en EsSalud: consultar disponibilidad, reservar, reprogramar y cancelar citas, y administrar la agenda médica.

## Tecnologías

- Java 17 o superior
- MySQL (XAMPP) con JDBC
- Swing para la interfaz
- Maven (opcional)

## Arquitectura

**MVC + DAO + capas**

```
pe.edu.utp.essalud
├── view/          Vista: ventanas Swing
├── controller/    Controlador: recibe eventos y llama a los servicios
├── service/       Lógica de negocio
├── dao/           Interfaces de acceso a datos
│   └── impl/      Implementaciones JDBC (MySQL)
├── model/         Entidades (Asegurado, CitaMedica, Turno, Medico, ...)
├── config/        Conexión, transacciones, creación de tablas, datos de demo
└── util/          Excepciones, fechas, hash de contraseñas
```

## Funcionalidades

| Código | Funcionalidad |
|---|---|
| RF-01 | Autenticación con DNI y contraseña, y registro de asegurados |
| RF-02 | Consultar disponibilidad por especialidad, médico y fecha |
| RF-03 | Reservar cita (evita la doble reserva con transacciones) |
| RF-04 | Confirmación de la cita (notificación simulada) |
| RF-05 | Reprogramar cita |
| RF-06 | Cancelar cita |
| RF-07 | Gestionar agenda médica (crear, consultar y bloquear turnos) |

## Cómo ejecutarlo

1. Instala el **JDK 17+** y **XAMPP**.
2. Abre el *XAMPP Control Panel* y pulsa **Start** en **MySQL** (debe quedar en verde).
3. Descarga el conector de MySQL y cópialo en la carpeta `lib/`:
   https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar
   (si usas Maven, no hace falta).
4. Revisa `config/db.properties` (por defecto: usuario `root`, sin contraseña).
5. Ejecuta `ejecutar.bat` (Windows) o la clase `pe.edu.utp.essalud.Main` desde tu IDE.

La aplicación crea la base `essalud_citas`, las tablas y los datos de prueba al iniciar.

Guía detallada: [INSTRUCCIONES.md](INSTRUCCIONES.md)

## Usuarios de prueba

| Rol | DNI | Contraseña |
|---|---|---|
| Paciente | 70000001 | paciente123 |
| Paciente vulnerable | 70000002 | paciente123 |
| Admisión / Coordinador | 10000001 | admin123 |
| Médico | 20000001 | medico123 |

## Alcance y limitaciones

- Aplicación de escritorio por capas; no implementa microservicios ni API REST.
- Las notificaciones son simuladas (consola y tabla `notificacion`).
- Los pacientes vulnerables se marcan como "Prioritario" en la agenda, pero aún no se reordena la asignación de turnos.
