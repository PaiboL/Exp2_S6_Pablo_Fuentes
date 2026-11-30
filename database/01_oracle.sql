-- Ejecutar UNA VEZ en un esquema de práctica vacío. No elimina objetos existentes.
CREATE TABLE libros (
 id NUMBER(19,0) PRIMARY KEY,
 titulo VARCHAR2(200 CHAR) NOT NULL,
 autor VARCHAR2(120 CHAR) NOT NULL,
 anio_publicacion NUMBER(10,0) NOT NULL,
 genero VARCHAR2(80 CHAR) NOT NULL,
 CONSTRAINT chk_libro_anio CHECK (anio_publicacion >= 1)
);
CREATE SEQUENCE libro_seq START WITH 100 INCREMENT BY 1 NOCACHE;
INSERT INTO libros VALUES (1,'Cien años de soledad','Gabriel García Márquez',1967,'Novela');
INSERT INTO libros VALUES (2,'La casa de los espíritus','Isabel Allende',1982,'Novela');
INSERT INTO libros VALUES (3,'El principito','Antoine de Saint-Exupéry',1943,'Fábula');
COMMIT;
SELECT id,titulo,autor,anio_publicacion,genero FROM libros ORDER BY id;
