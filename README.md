# 🪑 ErgoCorp — Sistema Corporativo de Amoblamiento B2B

<div align="center">

**Trazabilidad total desde la cotización hasta la auditoría final en sitio.**

Aplicación web corporativa para la gestión integral de amoblamiento de oficinas B2B: catálogo y stock en tiempo real, cotizaciones corporativas, reserva atómica de inventario, ensamblaje con checklist técnico, auditoría de calidad con control de cambios (`CR-001`), bitácora filtrable y reportes operativos.

| `Lenguaje` | `Framework` | `Seguridad` | `Base de datos` | `Vistas y UI` | `Build` |
| :---: | :---: | :---: | :---: | :---: | :---: |
| **Java 21** | **Spring Boot 3.5** | **Spring Security · BCrypt** | **MySQL 8.0 · JPA** | **Thymeleaf · Bootstrap 5** | **Maven** |

</div>

---

## 📖 Descripción del proyecto

**ErgoCorp** es un prototipo web desarrollado bajo marco **Scrum** y **Desarrollo Dirigido por Especificaciones (SDD)** para la asignatura *Programación en Java* en la **Universitaria Tecnológica de Santander (UTS)**.

Su objetivo (*Product Goal*) es garantizar que ninguna estación de trabajo corporativa se despache incompleta ni se instale sin validación: toda cotización, reserva de inventario, ensamblaje físico y auditoría de calidad queda trazada paso a paso por roles física y logísticamente separados (*Separation of Duties*).

Esta versión corresponde a la **versión final v1.1 — Sprint 3**, con las **20 Historias de Usuario (`HU-01` a `HU-20`)** implementadas, 40 tarjetas Kanban completadas y el control de cambio **`CR-001`** (devolución a corrección con motivo obligatorio) verificado de punta a punta.

---

## ✨ Características principales

| Módulo | Funcionalidades |
|---|---|
| 🔐 Autenticación y seguridad | Inicio/cierre de sesión con BCrypt, recuperación de contraseña y control de acceso por rol (HTTP 403 en rutas no autorizadas). |
| 👥 Gestión de usuarios | Creación de cuentas con los 5 roles corporativos y activación/desactivación de usuarios. |
| 📦 Catálogo y stock | Administración de piezas/accesorios, composición de estaciones, consulta en vivo (`/catalogo`) y endpoints REST (`/api/piezas`, `/api/trm`). |
| 💼 Ventas y cotizaciones | Registro de clientes corporativos (NIT único), cotizaciones multi-línea con alertas de stock y confirmación de pago bloqueante. |
| 🏭 Almacén e inventario | Reserva atómica de inventario solo sobre pedidos pagados, descuento real de stock y generación de Lista de Empaque. |
| 🛠️ Ensamblaje en sitio | Checklist técnico por estación, reporte de piezas faltantes/dañadas, gestión de devoluciones `CR-001` y cierre a `Ensamblado` al 100%. |
| ✅ Auditoría de calidad | Contraste lado a lado (cotizado vs. armado), autorización de entrega final o devolución `CR-001` con motivo obligatorio. |
| 📜 Bitácora de operaciones | Registro automático de eventos `EXITOSO` y `RECHAZADO`, filtrable por usuario, fecha y acción. |
| 📊 Reportes operativos | Panel administrativo (`/admin/reportes`) con KPIs en tiempo real, pedidos por estado, inventario reservado, stock crítico y devoluciones `CR-001`. |

---

## 👤 Roles del sistema (*Separation of Duties*)

ErgoCorp implementa **5 roles independientes** con cuentas de prueba precargadas:

| Rol | Cuenta de prueba | Responsabilidad principal |
|---|---|---|
| **Administrador** (`ADMIN`) | `admin@ergocorp.com` | Gestión de catálogo, usuarios/roles y Reportes Operativos (`/admin/reportes`). |
| **Ejecutivo de Ventas** (`VENTAS`) | `ventas@ergocorp.com` | Registro de clientes corporativos, cotizaciones con validación de stock y confirmación de pago (`/modulos/ventas`). |
| **Almacenista** (`ALMACENISTA`) | `almacen@ergocorp.com` | Reserva atómica de inventario de pedidos en estado `Pagada`, descuento de stock y Lista de Empaque (`/modulos/almacen`). |
| **Ensamblador** (`ENSAMBLADOR`) | `ensamble@ergocorp.com` | Checklist técnico de pedidos `Reservada` o `En Corrección`, reporte de novedades y paso a `Ensamblado` (`/modulos/ensamble`). |
| **Auditor de Calidad** (`AUDITOR`) | `auditor@ergocorp.com` | Contraste cotizado vs. armado, autorización de entrega final, devolución `CR-001` y consulta filtrada de bitácora (`/modulos/auditor`). |

---

## 🔄 Flujo de estados de un pedido (Máquina de estados + `CR-001`)

```text
Configurando
     │  (Ventas confirma pago -> bloquea edición)
     ▼
   Pagada
     │  (Almacenista reserva inventario -> descuenta stock)
     ▼
  Reservada
     │  (Ensamblador completa 100% del checklist)
     ▼
 Ensamblado ◄────────────────────────┐
     │                               │
     ├──► [CR-001: Diferencia] ──► En Corrección
     │     (Motivo obligatorio;      (Ensamblador corrige
     │      vuelve al Ensamblador)    y reenvía a Ensamblado)
     ▼
 Entregada  (Auditor autoriza entrega final)
```

---

## 📸 Capturas de pantalla

A continuación se muestran las principales vistas operativas de la plataforma:

### Página principal (`/`)
<img width="1023" height="528" alt="image" src="https://github.com/user-attachments/assets/817e37ea-3ad0-40b5-b8da-7681e609d30c" />


### Portal de operaciones — Inicio de sesión (`/login`)
<img width="1023" height="529" alt="image" src="https://github.com/user-attachments/assets/bcf9f873-5765-4d4a-8968-86de8abb9792" />


### Catálogo de piezas y stock en tiempo real (`/catalogo`)
<img width="1919" height="958" alt="image" src="https://github.com/user-attachments/assets/bedff503-0759-431e-b892-eef223cd2a80" />


### Módulo de Ventas y cotizaciones corporativas (`/modulos/ventas`)
<img width="1024" height="530" alt="image" src="https://github.com/user-attachments/assets/578edd0b-6f2f-4151-b10f-f0834e13a19f" />


### Módulo de Almacén y reserva de inventario (`/modulos/almacen`)
<img width="1919" height="952" alt="image" src="https://github.com/user-attachments/assets/833353a6-b84e-438f-91f4-5bb288b08fe7" />


### Módulo de Ensamblaje en sitio (`/modulos/ensamble`)
<img width="1919" height="950" alt="image" src="https://github.com/user-attachments/assets/0d666cdc-0044-4a6e-9f2e-f2c31e0fd241" />


### Módulo de Auditoría de calidad y Bitácora (`/modulos/auditor`)
<img width="1919" height="950" alt="image" src="https://github.com/user-attachments/assets/83a23652-2653-4b84-a64b-75fa1a6a9dd8" />


### Reportes operativos — Administrador (`/admin/reportes`)
<img width="1023" height="507" alt="image" src="https://github.com/user-attachments/assets/88f1cbb8-30f8-4c26-b64c-2043b113c24b" />


---

## 🏗️ Arquitectura y tecnologías

| Tecnología | Uso dentro del proyecto |
|---|---|
| **Java 21** | Lenguaje principal de programación. |
| **Spring Boot MVC** | Framework monolítico servidor en puerto `8089`. |
| **Spring Security** | Autenticación por formulario, cifrado `BCrypt` y autorización por rol. |
| **Spring Data JPA / Hibernate** | Persistencia relacional con repositorios directos en `WebController` (sin capa `@Service` artificial). |
| **Thymeleaf + Bootstrap** | Renderizado de vistas en servidor y diseño responsivo. |
| **MySQL 8 (XAMPP)** | Base de datos relacional `ergocorp_db`. |
| **Maven** | Gestión de dependencias y ejecución de pruebas (`mvnw test`). |

---

## 🗄️ Base de datos (`ergocorp_db`)

El esquema relacional consta de **8 tablas** (script completo en `docs/ergocorp_db.sql`):

1. `usuarios` — Cuentas, roles (`ENUM`), estado activo y contraseñas cifradas con BCrypt.
2. `piezas` — Catálogo maestro de 12 referencias ergonómicas con código único, precio y stock.
3. `clientes_corporativos` — Clientes B2B ficticios (cumplimiento Ley 1581 de 2012) con NIT único.
4. `solicitudes_cotizacion` — Cabecera de pedidos, estado actual y motivo `CR-001`.
5. `cotizacion_detalles` — Líneas de detalle por pedido (piezas, cantidades y subtotales).
6. `checklist_ensamble` — Avance técnico por ítem, novedad reportada, usuario y fecha.
7. `auditorias_calidad` — Historial de auditorías, resultado, decisión y motivo de corrección.
8. `bitacora_operaciones` — Trazabilidad de eventos (`EXITOSO` / `RECHAZADO`) por usuario, rol y acción.

---

## 🚀 Instalación y ejecución local

### Requisitos previos
- **Java 21** (JDK 21).
- **XAMPP** (Apache + MySQL).
- **Spring Tools Suite (STS)** o terminal con Maven Wrapper (`mvnw`).

### 1. Clonar el repositorio
```bash
git clone [https://github.com/HarleyCJ/ErgoCorp.git](https://github.com/HarleyCJ/ErgoCorp.git)
cd ErgoCorp
```

### 2. Importar la base de datos
1. Inicia **Apache** y **MySQL** en XAMPP.
2. Abre phpMyAdmin (`http://localhost/phpmyadmin`), crea la base de datos `ergocorp_db` e importa el archivo `docs/ergocorp_db.sql`.
3. Verifica las credenciales en `src/main/resources/application.properties` (por defecto en local: usuario `root` sin contraseña; en laboratorio UTS: `estudiantes` / `Uts2022`, puerto `3306` o `3307`).

### 3. Ejecutar la aplicación
Desde **STS**: clic derecho sobre el proyecto → **Run As → Spring Boot App**.  
O desde terminal:
```bash
.\mvnw.cmd spring-boot:run
```

### 4. Acceder al sistema
Abre el navegador en:
```text
http://localhost:8089/login
```

---

## 🧪 Pruebas automatizadas

Con el servidor detenido, ejecuta en la raíz del proyecto:
```bash
.\mvnw.cmd test
```
Resultado esperado: **`BUILD SUCCESS`** (validación de contexto Spring Boot y prueba MockMvc de acceso autenticado como `ADMIN` a `/admin/reportes` respondiendo HTTP 200).

---

## 📂 Documentación y entregables incluidos (`docs/`)

- `ErgoCorp_Documentacion_SDD_v1.1.docx` — Constitución, Especificación v1.1 (EARS, Given/When/Then y CR-001), Plan Técnico con ADRs y cierre de sprints.
- `ErgoCorp_Matriz_Trazabilidad.xlsx` — Matriz de trazabilidad completa (`HU-01` a `HU-20`), KPIs dinámicos y registro de QA/CR-001.
- `ErgoCorp_Proyecto.xlsx` — Seguimiento Scrum/Kanban con las 40 tarjetas en *Hecho*, carga horaria (101 h) e impedimentos resueltos.
- `ergocorp_db.sql` — Respaldo SQL completo de las 8 tablas y datos de prueba.

---

## 👨‍💻 Autores

- **William Harley Castillo Jaimes** — *Construcción IA, Infraestructura y Seguridad*
- **Juan David Villamizar Lagos** — *Scrum Master, Especificación, Pruebas y Calidad*

**Docente / Product Owner:** Julián Barney Jaimes Rincón  
**Institución:** Universitaria Tecnológica de Santander (UTS) — Bucaramanga, Colombia (2026)
