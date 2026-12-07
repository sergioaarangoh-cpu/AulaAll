-- =====================================================================
-- AulaAll - Datos de prueba
-- Ejecutar después de 01_crear_tablas.sql:  mysql -u root -p < 02_datos_prueba.sql
--
-- Usuarios de prueba (todos con la contraseña de prueba: AulaAll2026)
--   Estudiante: estudiante@autonoma.edu.co
--   Estudiante: lectora@autonoma.edu.co
--   Docente:    docente@autonoma.edu.co
--   Docente:    docente2@autonoma.edu.co
-- Las contraseñas se guardan como hash BCrypt, nunca en texto plano (RNF-02).
-- =====================================================================

USE aulaall;

INSERT INTO rol (nombre) VALUES ('estudiante'), ('docente');

INSERT INTO usuario (nombre, email, contrasenia_hash, id_rol) VALUES
    ('Estudiante de Prueba', 'estudiante@autonoma.edu.co',
     '$2a$10$rSYh6KDD.rYJ1JPBSsFIneBcqB/wDDg0oxzCSvalYdni6dff1v/FK',
     (SELECT id_rol FROM rol WHERE nombre = 'estudiante')),
    ('Lectora de Prueba', 'lectora@autonoma.edu.co',
     '$2a$10$rSYh6KDD.rYJ1JPBSsFIneBcqB/wDDg0oxzCSvalYdni6dff1v/FK',
     (SELECT id_rol FROM rol WHERE nombre = 'estudiante')),
    ('Docente de Prueba', 'docente@autonoma.edu.co',
     '$2a$10$rSYh6KDD.rYJ1JPBSsFIneBcqB/wDDg0oxzCSvalYdni6dff1v/FK',
     (SELECT id_rol FROM rol WHERE nombre = 'docente')),
    ('Segundo Docente', 'docente2@autonoma.edu.co',
     '$2a$10$rSYh6KDD.rYJ1JPBSsFIneBcqB/wDDg0oxzCSvalYdni6dff1v/FK',
     (SELECT id_rol FROM rol WHERE nombre = 'docente'));

-- "Diseño de modas" se deja sin material para probar el caso de fallo de RF-02.
INSERT INTO area (nombre) VALUES
    ('Negocios'), ('Ingeniería'), ('Salud'), ('Ciencias básicas'), ('Diseño de modas');

SET @docente  = (SELECT id_usuario FROM usuario WHERE email = 'docente@autonoma.edu.co');
SET @docente2 = (SELECT id_usuario FROM usuario WHERE email = 'docente2@autonoma.edu.co');

INSERT INTO material (titulo, contenido, tiempo_lectura_min, id_area, id_docente, fecha_publicacion) VALUES
('Costos y gastos: conoce la diferencia',
'Cuando un negocio utiliza dinero, no todos los pagos tienen la misma función. Distinguir entre costos y gastos permite saber cuánto vale producir y cuánto se necesita para mantener el negocio en marcha.

Un costo está relacionado directamente con la elaboración de un producto o la prestación de un servicio. En una panadería, la harina, los huevos y el trabajo de quien prepara el pan son costos: sin estos recursos, el producto no podría elaborarse.

Un gasto permite administrar el negocio o vender lo que produce. La publicidad de la panadería y el salario de la persona que lleva sus cuentas son gastos. Aunque no forman parte del pan, ayudan a que el negocio funcione y llegue a sus clientes.

¿Por qué importa la diferencia? Porque el costo se recupera con cada venta y sirve para fijar el precio, mientras que el gasto se controla para que no se coma la ganancia. Un negocio que confunde ambos puede vender mucho y aun así perder dinero.

Para practicar, toma un emprendimiento que conozcas y haz dos listas: en una escribe todo lo que se necesita para fabricar o prestar el servicio, y en la otra todo lo que se necesita para administrarlo y venderlo. Esa es la base de cualquier análisis financiero.',
 3, (SELECT id_area FROM area WHERE nombre = 'Negocios'), @docente, NOW() - INTERVAL 6 DAY),

('Cómo calcular el punto de equilibrio',
'El punto de equilibrio es la cantidad de unidades que un negocio debe vender para no ganar ni perder dinero. En ese punto, los ingresos cubren exactamente los costos fijos y los costos variables.

Los costos fijos son los que se pagan sin importar cuánto se venda: el arriendo, los servicios básicos o el salario del administrador. Los costos variables cambian según la producción: materia prima, empaques o comisiones por venta.

La fórmula es sencilla: punto de equilibrio = costos fijos / (precio de venta unitario - costo variable unitario). A la resta del denominador se le llama margen de contribución, porque indica cuánto aporta cada unidad vendida para pagar los costos fijos.

Ejemplo: una tienda de jugos paga 1.200.000 pesos de arriendo y servicios al mes. Cada jugo se vende a 6.000 pesos y cuesta 2.000 pesos prepararlo. El margen de contribución es 4.000 pesos, así que la tienda necesita vender 300 jugos al mes para llegar al punto de equilibrio. Desde el jugo 301, empieza a ganar.

Conocer este número ayuda a tomar decisiones: si el arriendo sube, si conviene bajar el precio o si vale la pena abrir los domingos.',
 5, (SELECT id_area FROM area WHERE nombre = 'Negocios'), @docente, NOW() - INTERVAL 5 DAY),

('Tu primer presupuesto de negocio',
'Un presupuesto es un plan escrito de cuánto dinero esperas recibir y cuánto piensas gastar en un periodo. No es una adivinanza: es una herramienta para anticiparte a los problemas.

Empieza por los ingresos. Estima cuántas unidades venderás cada mes y a qué precio. Sé conservador: es mejor sorprenderte con más ventas que quedarte corto de dinero.

Luego lista los egresos: costos de producción, gastos de administración, impuestos y pagos de deudas. Incluye una reserva para imprevistos, de al menos el cinco por ciento de los egresos.

Por último, compara mes a mes lo presupuestado con lo que realmente pasó. Las diferencias te enseñan dónde estimaste mal y te permiten corregir a tiempo.',
 4, (SELECT id_area FROM area WHERE nombre = 'Negocios'), @docente2, NOW() - INTERVAL 4 DAY),

('Introducción a los Sistemas Operativos',
'Un sistema operativo es el programa que administra los recursos de un computador y sirve de intermediario entre el hardware y las aplicaciones que usamos. Windows, Linux, macOS y Android son ejemplos conocidos.

Sus funciones principales son cuatro. Primero, administra los procesos: decide qué programa usa el procesador y durante cuánto tiempo, para que varios parezcan ejecutarse al mismo tiempo. Segundo, administra la memoria: reparte la memoria RAM entre los programas y evita que uno invada el espacio de otro.

Tercero, administra los archivos: organiza la información en carpetas, controla quién puede leer o modificar cada archivo y la guarda de forma ordenada en el disco. Cuarto, administra los dispositivos de entrada y salida, como el teclado, la pantalla o la impresora, por medio de programas llamados controladores.

Gracias al sistema operativo, quien programa una aplicación no necesita saber cómo funciona cada modelo de disco o de tarjeta de video: le pide el servicio al sistema y éste se encarga de los detalles.',
 3, (SELECT id_area FROM area WHERE nombre = 'Ingeniería'), @docente, NOW() - INTERVAL 3 DAY),

('Hábitos de sueño para estudiar mejor',
'Dormir bien no es una pérdida de tiempo de estudio: es parte del estudio. Mientras dormimos, el cerebro organiza y guarda lo que aprendimos durante el día.

Los adultos jóvenes necesitan entre siete y nueve horas de sueño. Trasnochar antes de un examen suele empeorar el resultado, porque reduce la atención y la memoria de trabajo.

Algunas recomendaciones sencillas: acuéstate y levántate a la misma hora, evita las pantallas media hora antes de dormir, no tomes café en la tarde y mantén tu habitación oscura y en silencio.

Si te cuesta concentrarte, prueba estudiar en bloques de veinticinco minutos con pausas cortas. Tu cerebro descansado rendirá mucho más.',
 2, (SELECT id_area FROM area WHERE nombre = 'Salud'), @docente2, NOW() - INTERVAL 2 DAY),

('Límites y continuidad',
'El límite de una función describe a qué valor se acerca la función cuando la variable se acerca a un punto. No importa tanto qué pasa exactamente en el punto, sino lo que ocurre muy cerca de él.

Por ejemplo, la función f(x) = (x² - 1) / (x - 1) no está definida en x = 1, porque se dividiría entre cero. Sin embargo, si simplificamos, f(x) = x + 1 para todo x distinto de 1. Cuando x se acerca a 1, f(x) se acerca a 2. Decimos que el límite de f(x) cuando x tiende a 1 es 2.

Una función es continua en un punto si se cumplen tres condiciones: la función está definida en ese punto, el límite existe y el valor de la función coincide con el límite. Intuitivamente, una función continua se puede dibujar sin levantar el lápiz del papel.

Los límites son la base del cálculo: con ellos se definen la derivada, que mide cómo cambia una función, y la integral, que mide la acumulación.',
 4, (SELECT id_area FROM area WHERE nombre = 'Ciencias básicas'), @docente, NOW() - INTERVAL 1 DAY);
