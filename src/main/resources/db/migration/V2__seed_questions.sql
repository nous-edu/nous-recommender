-- HU #5: banco de preguntas del test vocacional (ADR-006).
-- 36 preguntas, 6 por área, en orden intercalado (R1, I1, A1, S1, E1, C1, R2, ...).
-- Cada pregunta tiene 5 opciones con value de 0 a 4. NO editar una vez mergeada: los cambios van en una migración nueva.

INSERT INTO recommender.question (code, area, text, position) VALUES
                                                                ('R1', 'R', 'Armar o reparar objetos, aparatos o muebles con tus propias manos', 1),
                                                                ('I1', 'I', 'Hacer experimentos para descubrir cómo funciona algo', 2),
                                                                ('A1', 'A', 'Dibujar, pintar o diseñar imágenes y objetos', 3),
                                                                ('S1', 'S', 'Ayudar a otras personas a resolver sus problemas personales', 4),
                                                                ('E1', 'E', 'Convencer a otras personas de que apoyen una idea o un proyecto tuyo', 5),
                                                                ('C1', 'C', 'Organizar documentos, archivos o información de forma ordenada', 6),
                                                                ('R2', 'R', 'Trabajar con herramientas o maquinaria, como taladros, soldadura o motores', 7),
                                                                ('I2', 'I', 'Resolver problemas de matemáticas o de lógica difíciles', 8),
                                                                ('A2', 'A', 'Escribir cuentos, poemas, canciones o guiones', 9),
                                                                ('S2', 'S', 'Enseñar o explicar algo a otros hasta que lo entiendan', 10),
                                                                ('E2', 'E', 'Crear tu propio negocio o emprendimiento', 11),
                                                                ('C2', 'C', 'Llevar cuentas, presupuestos o registros de dinero', 12),
                                                                ('R3', 'R', 'Cultivar plantas o cuidar animales en el campo', 13),
                                                                ('I3', 'I', 'Investigar a fondo las causas de un fenómeno natural o de una enfermedad', 14),
                                                                ('A3', 'A', 'Tocar un instrumento, cantar o componer música', 15),
                                                                ('S3', 'S', 'Cuidar a personas enfermas, mayores o que necesitan apoyo', 16),
                                                                ('E3', 'E', 'Liderar un grupo y tomar decisiones por todos', 17),
                                                                ('C3', 'C', 'Seguir procedimientos y reglas paso a paso con exactitud', 18),
                                                                ('R4', 'R', 'Trabajar al aire libre en lugar de en una oficina', 19),
                                                                ('I4', 'I', 'Leer sobre descubrimientos científicos o avances tecnológicos', 20),
                                                                ('A4', 'A', 'Actuar, bailar o presentarte frente a un público', 21),
                                                                ('S4', 'S', 'Participar en proyectos de voluntariado o ayuda a la comunidad', 22),
                                                                ('E4', 'E', 'Vender productos o servicios y negociar un buen precio', 23),
                                                                ('C4', 'C', 'Trabajar con hojas de cálculo, tablas o bases de datos', 24),
                                                                ('R5', 'R', 'Instalar o arreglar conexiones eléctricas, tuberías o equipos de una casa', 25),
                                                                ('I5', 'I', 'Analizar datos o estadísticas para encontrar patrones', 26),
                                                                ('A5', 'A', 'Tomar fotos o grabar y editar videos', 27),
                                                                ('S5', 'S', 'Escuchar y acompañar a alguien que está pasando por un mal momento', 28),
                                                                ('E5', 'E', 'Organizar eventos o proyectos y lograr que otros participen', 29),
                                                                ('C5', 'C', 'Revisar datos o textos para encontrar y corregir errores', 30),
                                                                ('R6', 'R', 'Mantener o reparar vehículos, como motos, carros o bicicletas', 31),
                                                                ('I6', 'I', 'Estudiar cómo funcionan el cuerpo humano, los ecosistemas o el universo', 32),
                                                                ('A6', 'A', 'Crear ideas o diseños propios, sin seguir un modelo ya establecido', 33),
                                                                ('S6', 'S', 'Participar en actividades en grupo donde todos se apoyan entre sí', 34),
                                                                ('E6', 'E', 'Asumir riesgos para alcanzar una meta ambiciosa', 35),
                                                                ('C6', 'C', 'Planear tu tiempo y tus tareas con una agenda o una lista detallada', 36);

INSERT INTO recommender.question_option (question_id, text, value, position)
SELECT q.id, o.text, o.value, o.value + 1
FROM recommender.question q
       CROSS JOIN (VALUES
                     ('No me gusta nada', 0),
                     ('Me gusta poco', 1),
                     ('Me es indiferente', 2),
                     ('Me gusta', 3),
                     ('Me gusta mucho', 4)
) AS o(text, value)
ORDER BY q.position, o.value;
