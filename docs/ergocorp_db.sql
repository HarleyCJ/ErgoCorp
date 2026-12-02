-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 01-12-2026 a las 03:16:27
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `ergocorp_db`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `auditorias_calidad`
--

CREATE TABLE `auditorias_calidad` (
  `id` bigint(20) NOT NULL,
  `decision` varchar(30) NOT NULL,
  `fecha` datetime(6) NOT NULL,
  `motivo_correccion` varchar(500) DEFAULT NULL,
  `resultado` varchar(30) NOT NULL,
  `usuario_auditor` varchar(120) NOT NULL,
  `solicitud_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `auditorias_calidad`
--

INSERT INTO `auditorias_calidad` (`id`, `decision`, `fecha`, `motivo_correccion`, `resultado`, `usuario_auditor`, `solicitud_id`) VALUES
(1, 'Corrección', '2026-11-30 20:52:03.000000', 'Prueba devolucion', 'Diferencia', 'auditor@ergocorp.com', 8),
(2, 'Autorizada', '2026-11-30 20:53:18.000000', NULL, 'Conforme', 'auditor@ergocorp.com', 8);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `bitacora_operaciones`
--

CREATE TABLE `bitacora_operaciones` (
  `id` bigint(20) NOT NULL,
  `accion` varchar(120) NOT NULL,
  `detalle` varchar(500) DEFAULT NULL,
  `estado_resultado` varchar(20) NOT NULL,
  `fecha_hora` datetime(6) NOT NULL,
  `rol` varchar(30) NOT NULL,
  `usuario_email` varchar(120) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `bitacora_operaciones`
--

INSERT INTO `bitacora_operaciones` (`id`, `accion`, `detalle`, `estado_resultado`, `fecha_hora`, `rol`, `usuario_email`) VALUES
(1, 'Checklist de ensamble', 'Ítem actualizado en COT-022: ERG-ESTA-005 · Estación de Trabajo Dual (1 und.)', 'EXITOSO', '2026-11-30 20:49:49.000000', 'ENSAMBLADOR', 'ensamble@ergocorp.com'),
(2, 'Checklist de ensamble', 'Ítem actualizado en COT-022: ERG-ESCR-003 · Escritorio Ajustable Eléctrico (1 und.)', 'EXITOSO', '2026-11-30 20:50:13.000000', 'ENSAMBLADOR', 'ensamble@ergocorp.com'),
(3, 'Ensamblaje completado', 'Pedido COT-022 marcado como Ensamblado', 'EXITOSO', '2026-11-30 20:50:22.000000', 'ENSAMBLADOR', 'ensamble@ergocorp.com'),
(4, 'Devolución CR-001', 'Pedido COT-022 devuelto a corrección: Prueba devolucion', 'EXITOSO', '2026-11-30 20:52:03.000000', 'AUDITOR', 'auditor@ergocorp.com'),
(5, 'Checklist de ensamble', 'Ítem actualizado en COT-022: ERG-ESTA-005 · Estación de Trabajo Dual (1 und.)', 'EXITOSO', '2026-11-30 20:52:46.000000', 'ENSAMBLADOR', 'ensamble@ergocorp.com'),
(6, 'Checklist de ensamble', 'Ítem actualizado en COT-022: ERG-ESCR-003 · Escritorio Ajustable Eléctrico (1 und.)', 'EXITOSO', '2026-11-30 20:52:50.000000', 'ENSAMBLADOR', 'ensamble@ergocorp.com'),
(7, 'Checklist de ensamble', 'Ítem actualizado en COT-022: ERG-ESCR-003 · Escritorio Ajustable Eléctrico (1 und.)', 'EXITOSO', '2026-11-30 20:52:53.000000', 'ENSAMBLADOR', 'ensamble@ergocorp.com'),
(8, 'Ensamblaje completado', 'Pedido COT-022 marcado como Ensamblado', 'EXITOSO', '2026-11-30 20:52:55.000000', 'ENSAMBLADOR', 'ensamble@ergocorp.com'),
(9, 'Autorización de entrega', 'Pedido COT-022 autorizado para entrega final', 'EXITOSO', '2026-11-30 20:53:18.000000', 'AUDITOR', 'auditor@ergocorp.com');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `checklist_ensamble`
--

CREATE TABLE `checklist_ensamble` (
  `id` bigint(20) NOT NULL,
  `completado` bit(1) NOT NULL,
  `descripcion` varchar(200) NOT NULL,
  `fecha_actualizacion` datetime(6) DEFAULT NULL,
  `observacion_novedad` varchar(500) DEFAULT NULL,
  `usuario_ensamblador` varchar(120) DEFAULT NULL,
  `detalle_id` bigint(20) DEFAULT NULL,
  `solicitud_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `checklist_ensamble`
--

INSERT INTO `checklist_ensamble` (`id`, `completado`, `descripcion`, `fecha_actualizacion`, `observacion_novedad`, `usuario_ensamblador`, `detalle_id`, `solicitud_id`) VALUES
(1, b'1', 'ERG-ESTA-005 · Estación de Trabajo Dual (1 und.)', '2026-11-30 20:52:46.000000', '', 'ensamble@ergocorp.com', 5, 8),
(2, b'1', 'ERG-ESCR-003 · Escritorio Ajustable Eléctrico (1 und.)', '2026-11-30 20:52:53.000000', 'prueba reporte bitacora', 'ensamble@ergocorp.com', 6, 8),
(3, b'0', 'ERG-SILL-001 · Silla Ergonómica con Soporte Lumbar (2 und.)', NULL, NULL, NULL, 3, 7),
(4, b'0', 'ERG-ESCR-003 · Escritorio Ajustable Eléctrico (3 und.)', NULL, NULL, NULL, 4, 7),
(5, b'0', 'ERG-SILL-001 · Silla Ergonómica con Soporte Lumbar (2 und.)', NULL, NULL, NULL, 1, 6),
(6, b'0', 'ERG-ESCR-003 · Escritorio Ajustable Eléctrico (3 und.)', NULL, NULL, NULL, 2, 6),
(7, b'0', 'Brazos 3D Regulables (12 und.)', NULL, NULL, NULL, NULL, 5),
(8, b'0', 'Estación de Trabajo Dual (4 und.)', NULL, NULL, NULL, NULL, 3);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `clientes_corporativos`
--

CREATE TABLE `clientes_corporativos` (
  `id` bigint(20) NOT NULL,
  `contacto` varchar(120) NOT NULL,
  `correo` varchar(150) NOT NULL,
  `nit` varchar(40) NOT NULL,
  `nombre_empresa` varchar(150) NOT NULL,
  `telefono` varchar(40) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `clientes_corporativos`
--

INSERT INTO `clientes_corporativos` (`id`, `contacto`, `correo`, `nit`, `nombre_empresa`, `telefono`) VALUES
(1, 'María Gómez', 'gerencia@nexustowers.com', '900123456-1', 'Nexus Towers', '+57 1 555 0101'),
(2, 'Andrés López', 'proveedores@globalbank.com', '900654321-2', 'GlobalBank', '+57 1 555 0202'),
(3, 'Laura Restrepo', 'compras@techcore.com.co', '900987654-3', 'TechCore', '+57 1 555 0303'),
(4, 'Ana Prueba', 'ana@prueba.com', '999555444-1', 'Cliente Prueba QA', '57 1 555 9999'),
(5, 'Ana Ventas', 'ana@ventasqa.com', '800999111-3', 'Ventas QA', '57 1 555 1313'),
(6, 'Admin Final', 'adminfinal@qa.com', 'QA239875', 'Admin Final QA', '3000000000'),
(7, 'William Castillo', 'william@gmail.com', '900123454-1', 'UTS S.A.S', '3224840669');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `cotizacion_detalles`
--

CREATE TABLE `cotizacion_detalles` (
  `id` bigint(20) NOT NULL,
  `cajas` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `subtotal` decimal(14,2) NOT NULL,
  `cotizacion_id` bigint(20) NOT NULL,
  `pieza_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `cotizacion_detalles`
--

INSERT INTO `cotizacion_detalles` (`id`, `cajas`, `cantidad`, `subtotal`, `cotizacion_id`, `pieza_id`) VALUES
(1, 1, 2, 2500000.00, 6, 1),
(2, 1, 3, 6300000.00, 6, 3),
(3, 1, 2, 2500000.00, 7, 1),
(4, 1, 3, 6300000.00, 7, 3),
(5, 1, 1, 3850000.00, 8, 5),
(6, 1, 1, 2100000.00, 8, 3);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `piezas`
--

CREATE TABLE `piezas` (
  `id` bigint(20) NOT NULL,
  `categoria` varchar(80) NOT NULL,
  `codigo` varchar(40) NOT NULL,
  `nombre` varchar(150) NOT NULL,
  `precio` decimal(12,2) NOT NULL,
  `stock` int(11) NOT NULL,
  `version` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `piezas`
--

INSERT INTO `piezas` (`id`, `categoria`, `codigo`, `nombre`, `precio`, `stock`, `version`) VALUES
(1, 'Sillas', 'ERG-SILL-001', 'Silla Ergonómica con Soporte Lumbar', 1250000.00, 14, 2),
(2, 'Accesorios', 'ERG-BRAZ-002', 'Brazos 3D Regulables', 320000.00, 23, 0),
(3, 'Escritorios', 'ERG-ESCR-003', 'Escritorio Ajustable Eléctrico', 2100000.00, 3, 3),
(4, 'Accesorios', 'ERG-RESP-004', 'Respaldo de Malla Transpirable', 450000.00, 24, 0),
(5, 'Estaciones', 'ERG-ESTA-005', 'Estación de Trabajo Dual', 3850000.00, 1, 1),
(6, 'Sillas', 'ERG-PRES-006', 'Silla Presidencial en Cuero Genuino', 2500000.00, 5, 0),
(7, 'Estaciones', 'ERG-JUNT-007', 'Mesa de Juntas Modular (10 Puestos)', 5200000.00, 2, 0),
(8, 'Almacenamiento', 'ERG-ARCH-008', 'Archivador Metálico 3 Gavetas', 850000.00, 12, 0),
(9, 'Almacenamiento', 'ERG-CAJO-009', 'Cajonera Móvil con Cerradura', 420000.00, 0, 0),
(10, 'Accesorios', 'ERG-SOP-010', 'Soporte Ergonómico Portátil', 180000.00, 40, 0),
(11, 'Estaciones', 'ERG-TAND-011', 'Tándem Operativo 4 Puestos', 4100000.00, 3, 0),
(12, 'Sillas', 'ERG-OPER-012', 'Silla Operativa Estándar 24/7', 890000.00, 15, 0);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `solicitudes_cotizacion`
--

CREATE TABLE `solicitudes_cotizacion` (
  `id` bigint(20) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `codigo` varchar(20) NOT NULL,
  `contacto_email` varchar(150) NOT NULL,
  `empresa_cliente` varchar(150) NOT NULL,
  `estado` varchar(40) NOT NULL,
  `fecha` datetime(6) NOT NULL,
  `nit` varchar(40) NOT NULL,
  `pieza_nombre` varchar(150) NOT NULL,
  `total_estimado` decimal(14,2) NOT NULL,
  `cliente_corporativo_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `solicitudes_cotizacion`
--

INSERT INTO `solicitudes_cotizacion` (`id`, `cantidad`, `codigo`, `contacto_email`, `empresa_cliente`, `estado`, `fecha`, `nit`, `pieza_nombre`, `total_estimado`, `cliente_corporativo_id`) VALUES
(1, 6, 'COT-016', 'gerencia@nexustowers.com', 'Nexus Towers', 'Configurando', '2026-11-09 21:42:04.000000', '900123456-1', 'Escritorio Ajustable Eléctrico', 12600000.00, NULL),
(2, 12, 'COT-017', 'proveedores@globalbank.com', 'GlobalBank', 'Pagada', '2026-11-12 21:42:04.000000', '900654321-2', 'Silla Ergonómica con Soporte Lumbar', 15000000.00, NULL),
(3, 4, 'COT-018', 'compras@techcore.com.co', 'TechCore', 'Reservada', '2026-11-15 21:42:04.000000', '900987654-3', 'Estación de Trabajo Dual', 15400000.00, NULL),
(5, 12, 'COT-019', 'pruebas@gmail.com', 'Pruebas S.A.S', 'Reservada', '2026-11-17 23:33:18.000000', '900234561', 'Brazos 3D Regulables', 3840000.00, NULL),
(6, 5, 'COT-020', 'gerencia@nexustowers.com', 'Nexus Towers', 'Reservada', '2026-11-23 18:38:08.000000', '900123456-1', 'Silla Ergonómica con Soporte Lumbar', 8800000.00, 1),
(7, 5, 'COT-021', 'gerencia@nexustowers.com', 'Nexus Towers', 'Reservada', '2026-11-23 19:21:20.000000', '900123456-1', 'Silla Ergonómica con Soporte Lumbar', 8800000.00, 1),
(8, 2, 'COT-022', 'william@gmail.com', 'UTS S.A.S', 'Entregada', '2026-11-23 19:44:09.000000', '900123454-1', 'Estación de Trabajo Dual', 5950000.00, 7);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `id` bigint(20) NOT NULL,
  `activo` bit(1) NOT NULL,
  `email` varchar(120) NOT NULL,
  `nombre` varchar(120) NOT NULL,
  `password` varchar(255) NOT NULL,
  `rol` enum('ADMIN','ALMACENISTA','AUDITOR','ENSAMBLADOR','VENTAS') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`id`, `activo`, `email`, `nombre`, `password`, `rol`) VALUES
(1, b'1', 'admin@ergocorp.com', 'Administrador General', '$2a$10$WWpKwkLJ8LJkClc1Kc7RPOvzF8KZdMz/U6hlp7w5/fRqMQOyhiDJq', 'ADMIN'),
(2, b'1', 'ventas@ergocorp.com', 'Ejecutivo Comercial B2B', '$2a$10$zlmhChB6xa7KCIBy1RUKOu8wdZAGuP75VEr0oy3OTaSJP5ALP6oVW', 'VENTAS'),
(3, b'1', 'almacen@ergocorp.com', 'Jefe de Bodega', '$2a$10$EkdlasDumA1ET4B7M1tYCu7eZa3sfp7Xwbi8djtV6pjo4E8HzEJKq', 'ALMACENISTA'),
(4, b'1', 'ensamble@ergocorp.com', 'Técnico de Ensamble', '$2a$10$linEh2rY7U29r3sdK3H0OOiZRZjoSasraAOWSL4POEkVi6V8R0PN6', 'ENSAMBLADOR'),
(5, b'1', 'auditor@ergocorp.com', 'Auditor de Calidad', '$2a$10$mvXKwM3CqHONgS.F2ioJAuQ.kCtoBMpvq16Q0AR6GPC4rZYiqBOH6', 'AUDITOR'),
(6, b'0', 'prueba1981@ergocorp.com', 'Usuario Prueba', '$2a$10$Fn4qYeyjvpNYlZeTPt4JQed6JmKUpA40ZFa1i5PgJxAyVKOW0FHPS', 'VENTAS'),
(7, b'0', 'pruebas@gmail.com', 'Juan Villamizar', '$2a$10$2pTYLSZizc/QOq1.u/O/F.xmyWEq6mE3URiT4H6qruK/rN5rah9AO', 'ALMACENISTA');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `auditorias_calidad`
--
ALTER TABLE `auditorias_calidad`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKhm8bdnqr3oyvt5gldgp0t5a3f` (`solicitud_id`);

--
-- Indices de la tabla `bitacora_operaciones`
--
ALTER TABLE `bitacora_operaciones`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `checklist_ensamble`
--
ALTER TABLE `checklist_ensamble`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKgdymwxmpt8i9p0iqa5u17fcpi` (`detalle_id`),
  ADD KEY `FKlmw5j9jh908ljuhpvgevsxsyb` (`solicitud_id`);

--
-- Indices de la tabla `clientes_corporativos`
--
ALTER TABLE `clientes_corporativos`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKl5gqe6r5eibk3rdta28nfyt9g` (`nit`);

--
-- Indices de la tabla `cotizacion_detalles`
--
ALTER TABLE `cotizacion_detalles`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKbuo0aouxrywhkj5xqd5f1kxff` (`cotizacion_id`),
  ADD KEY `FKj16vlrblossrib4cgqfeldvgs` (`pieza_id`);

--
-- Indices de la tabla `piezas`
--
ALTER TABLE `piezas`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK7g6jv9uo2sm6oybyr6v6dyf0p` (`codigo`);

--
-- Indices de la tabla `solicitudes_cotizacion`
--
ALTER TABLE `solicitudes_cotizacion`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKht1cpngo10om5w228r1uslfgd` (`codigo`),
  ADD KEY `FKgvwyklneeeexmsdbq1g6up9cb` (`cliente_corporativo_id`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKkfsp0s1tflm1cwlj8idhqsad0` (`email`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `auditorias_calidad`
--
ALTER TABLE `auditorias_calidad`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `bitacora_operaciones`
--
ALTER TABLE `bitacora_operaciones`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT de la tabla `checklist_ensamble`
--
ALTER TABLE `checklist_ensamble`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT de la tabla `clientes_corporativos`
--
ALTER TABLE `clientes_corporativos`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT de la tabla `cotizacion_detalles`
--
ALTER TABLE `cotizacion_detalles`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT de la tabla `piezas`
--
ALTER TABLE `piezas`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT de la tabla `solicitudes_cotizacion`
--
ALTER TABLE `solicitudes_cotizacion`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `auditorias_calidad`
--
ALTER TABLE `auditorias_calidad`
  ADD CONSTRAINT `FKhm8bdnqr3oyvt5gldgp0t5a3f` FOREIGN KEY (`solicitud_id`) REFERENCES `solicitudes_cotizacion` (`id`);

--
-- Filtros para la tabla `checklist_ensamble`
--
ALTER TABLE `checklist_ensamble`
  ADD CONSTRAINT `FKgdymwxmpt8i9p0iqa5u17fcpi` FOREIGN KEY (`detalle_id`) REFERENCES `cotizacion_detalles` (`id`),
  ADD CONSTRAINT `FKlmw5j9jh908ljuhpvgevsxsyb` FOREIGN KEY (`solicitud_id`) REFERENCES `solicitudes_cotizacion` (`id`);

--
-- Filtros para la tabla `cotizacion_detalles`
--
ALTER TABLE `cotizacion_detalles`
  ADD CONSTRAINT `FKbuo0aouxrywhkj5xqd5f1kxff` FOREIGN KEY (`cotizacion_id`) REFERENCES `solicitudes_cotizacion` (`id`),
  ADD CONSTRAINT `FKj16vlrblossrib4cgqfeldvgs` FOREIGN KEY (`pieza_id`) REFERENCES `piezas` (`id`);

--
-- Filtros para la tabla `solicitudes_cotizacion`
--
ALTER TABLE `solicitudes_cotizacion`
  ADD CONSTRAINT `FKgvwyklneeeexmsdbq1g6up9cb` FOREIGN KEY (`cliente_corporativo_id`) REFERENCES `clientes_corporativos` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
