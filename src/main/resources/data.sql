-- Datos de prueba para MiniMarket Plus (Semana 8 - OpenAPI y HATEOAS)
-- Se cargan al iniciar la aplicacion gracias a spring.jpa.defer-datasource-initialization=true,
-- lo que asegura que Hibernate ya haya creado las tablas antes de insertar estos datos.

-- Roles
INSERT INTO rol (id, nombre) VALUES (1, 'ROLE_ADMIN');
INSERT INTO rol (id, nombre) VALUES (2, 'ROLE_CLIENTE');

-- Usuarios de prueba (passwords encriptadas con BCrypt)
-- admin   / admin123
-- cliente / cliente123
INSERT INTO usuario (id, username, password) VALUES (1, 'admin', '$2b$10$NUqNwPDQhdPCksb9YQjHbOlJ2rQZfbmY/6yedV.oaTLzyZuXGIy0y');
INSERT INTO usuario (id, username, password) VALUES (2, 'cliente', '$2b$10$Sp03P/8XF.lkjNE1vBnqWeaViMdBtghgLjMcc04yuYhHJDFgH7cN6');

-- Asignacion de roles
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (1, 1);
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (2, 2);

-- Categorias
INSERT INTO categoria (id, nombre) VALUES (1, 'Abarrotes');
INSERT INTO categoria (id, nombre) VALUES (2, 'Bebidas');
INSERT INTO categoria (id, nombre) VALUES (3, 'Limpieza');

-- Productos
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (1, 'Arroz 1kg', 1200, 50, 1);
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (2, 'Bebida Cola 1.5L', 1500, 30, 2);
INSERT INTO producto (id, nombre, precio, stock, categoria_id) VALUES (3, 'Detergente 900ml', 3200, 20, 3);

-- Como los INSERT de arriba usan IDs explicitos, el contador interno de IDENTITY
-- de H2 no avanza solo. Sin este ajuste, la siguiente fila autogenerada intentaria
-- usar el ID 1 de nuevo y chocaria con una llave primaria ya existente.
ALTER TABLE rol ALTER COLUMN id RESTART WITH 3;
ALTER TABLE usuario ALTER COLUMN id RESTART WITH 3;
ALTER TABLE categoria ALTER COLUMN id RESTART WITH 4;
ALTER TABLE producto ALTER COLUMN id RESTART WITH 4;