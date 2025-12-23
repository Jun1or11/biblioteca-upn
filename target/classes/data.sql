-- =====================================================
-- ✅ INSERCIÓN SEGURA DEL ADMINISTRADOR (solo si no existe)
-- =====================================================
INSERT INTO usuario (nombre, email, username, password, rol, dni)
SELECT 
    'Admin Principal',
    'admin@biblioteca.com',
    'admin',
    '$2a$10$Ag7Efiw./RXYaw1amV9Xy.1EwB8SZVw0jCb3NnX1/F5f9egDPne9y',  -- Contraseña: mortalkombat
    'ROLE_ADMIN',
    '00000000'
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE dni = '00000000');

-- =====================================================
-- 📚 INSERCIÓN SEGURA DE LIBRO DE EJEMPLO
-- =====================================================
INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Introducción a Python', 'Guido van Rossum', '978-0134685991', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0134685991');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Java: La Guía Definitiva', 'Herbert Schildt', '978-0134685992', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0134685992');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Aprenda HTML y CSS', 'Jon Duckett', '978-1118871644', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-1118871644');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Estructuras de Datos y Algoritmos en Java', 'Robert Lafore', '978-0672324536', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0672324536');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Matemáticas Discretas y sus Aplicaciones', 'Kenneth Rosen', '978-0073383095', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0073383095');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Cálculo: Trascendentes Tempranas', 'James Stewart', '978-0538497817', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0538497817');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Física Universitaria', 'Hugh D. Young', '978-0130612100', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0130612100');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Algoritmos: Teoría y Práctica', 'Thomas H. Cormen', '978-0262033848', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0262033848');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Programación en C++', 'Bjarne Stroustrup', '978-0321563842', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0321563842');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Python para Todos', 'Charles Severance', '978-1491919538', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-1491919538');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Matemáticas para la Computación', 'Eric Lehman', '978-1934124653', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-1934124653');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Aprenda JavaScript', 'Ethan Brown', '978-1491947074', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-1491947074');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Matemáticas Avanzadas para Ingeniería', 'Dennis G. Zill', '978-1111534443', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-1111534443');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Fundamentos de Física', 'David Halliday', '978-1118175785', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-1118175785');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Programación Web con HTML5 y CSS3', 'Jon Duckett', '978-1118008188', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-1118008188');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Introducción a la Inteligencia Artificial', 'Stuart Russell', '978-0136042594', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0136042594');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Estructuras de Datos y Algoritmos en Python', 'Michael T. Goodrich', '978-1118290279', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-1118290279');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Matemáticas Aplicadas a la Programación', 'Gilbert Strang', '978-0030105678', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0030105678');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Fundamentos de Algoritmos', 'Sedgewick & Wayne', '978-0321573513', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0321573513');

INSERT INTO libro (titulo, autor, isbn, editorial, disponible, version)
SELECT 'Aprendiendo Java', 'Marc Loy', '978-0596008733', 'Editorial UPN', 1, 0
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE isbn = '978-0596008733');


