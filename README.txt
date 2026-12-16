============================================================
                     FIDNESS WEB
      Sistema web para la gestión integral de un gimnasio
============================================================

UNIVERSIDAD FIDÉLITAS
Curso: Desarrollo de Aplicaciones Web y Patrones
Proyecto Final – Grupo #10
Tercer Cuatrimestre, 2026
Costa Rica

============================================================
1. DESCRIPCIÓN DEL PROYECTO
============================================================

Fidness Web es una aplicación web desarrollada para centralizar y facilitar la gestión administrativa y operativa de un gimnasio.

El sistema permite administrar clientes, entrenadores, categorías, ejercicios, membresías, rutinas de entrenamiento, clases y reservas mediante una plataforma integrada.

La aplicación contempla tres roles de usuario: administrador, entrenador y cliente.

El proyecto incorpora las 15 historias de usuario definidas durante la etapa de planificación y una base de datos relacional conformada por 13 tablas.

============================================================
2. TECNOLOGÍAS UTILIZADAS
============================================================

- Java.
- Spring Boot.
- Spring MVC.
- Spring Security.
- Spring Data JPA.
- Hibernate.
- Thymeleaf.
- HTML5.
- CSS3.
- Bootstrap.
- JavaScript.
- MySQL.
- MySQL Workbench.
- Apache Maven.
- Apache NetBeans.
- Figma.
- Git y GitHub.

============================================================
3. REQUISITOS PARA LA EJECUCIÓN
============================================================

Para ejecutar correctamente la aplicación se requiere:

- Java JDK compatible con la versión definida en el archivo pom.xml.
- Apache NetBeans o un IDE compatible con Maven.
- Apache Maven.
- MySQL Server.
- MySQL Workbench.
- Navegador web actualizado.
- Conexión a Internet para descargar las dependencias iniciales de Maven.

============================================================
4. CONFIGURACIÓN DE LA BASE DE DATOS
============================================================

1. Abrir MySQL Workbench.
2. Establecer una conexión con el servidor local de MySQL.
3. Seleccionar Server > Data Import.
4. Seleccionar Import from Self-Contained File.
5. Buscar el archivo Fidness_Web_Base_de_Datos.sql, correspondiente al Anexo 6.
6. Seleccionar el esquema fidness_web o crearlo si el script no incluye su creación.
7. Presionar Start Import.
8. Esperar hasta que finalice la importación.
9. Actualizar el listado de esquemas.
10. Verificar que la base de datos contenga las 13 tablas correspondientes.

Para comprobar las tablas, ejecutar:

USE fidness_web;
SHOW TABLES;

IMPORTANTE: realizar la importación en un entorno de pruebas. El script podría sustituir tablas existentes.

============================================================
5. TABLAS DE LA BASE DE DATOS
============================================================

Nombre del esquema: fidness_web

Tablas:

01. usuarios
02. roles
03. clientes
04. entrenadores
05. categorias
06. ejercicios
07. clases
08. reservas
09. membresias
10. cliente_membresias
11. rutinas
12. rutina_ejercicios
13. cliente_rutinas

============================================================
6. CONFIGURACIÓN DEL PROYECTO
============================================================

1. Descomprimir el archivo ZIP correspondiente al código fuente de Fidness Web.

2. Abrir Apache NetBeans.

3. Seleccionar File > Open Project.

4. Buscar la carpeta del proyecto que contiene el archivo pom.xml.

5. Abrir el proyecto.

6. Localizar el archivo de configuración:

src/main/resources/application.properties

7. Verificar y modificar los parámetros de conexión con MySQL según la configuración del equipo.

Ejemplo:

spring.datasource.url=jdbc:mysql://localhost:3306/fidness_web
spring.datasource.username=root
spring.datasource.password=SU_CONTRASEÑA

Los valores anteriores deben ajustarse a las credenciales y al puerto del servidor MySQL utilizado.

8. Guardar los cambios.

9. Esperar hasta que Maven descargue las dependencias necesarias.

============================================================
7. EJECUCIÓN DE LA APLICACIÓN
============================================================

1. Seleccionar el proyecto Fidness Web en Apache NetBeans.

2. Presionar clic derecho sobre el proyecto.

3. Seleccionar Clean and Build.

4. Verificar que la compilación finalice correctamente.

5. Seleccionar Run Project.

6. Esperar hasta que Spring Boot complete su inicialización.

7. Abrir un navegador web.

8. Ingresar a la siguiente dirección, si se utiliza el puerto predeterminado:

http://localhost:8080/

También se puede ejecutar el proyecto desde una terminal mediante:

mvn spring-boot:run

Este comando debe ejecutarse desde la carpeta que contiene el archivo pom.xml.

============================================================
8. ACCESO AL SISTEMA
============================================================

La aplicación dispone de tres perfiles de acceso:

- ADMINISTRADOR.
- ENTRENADOR.
- CLIENTE.

Para acceder al sistema se deben utilizar las cuentas de demostración correspondientes a la base de datos importada y las credenciales de prueba documentadas en el informe del proyecto.

También se encuentra disponible la opción de registro público para nuevos clientes.

Las cuentas de demostración están destinadas exclusivamente a fines académicos y de evaluación.

============================================================
9. FUNCIONALIDADES DEL ADMINISTRADOR
============================================================

- Inicio y cierre de sesión.
- Dashboard administrativo.
- Gestión de clientes.
- Gestión de entrenadores.
- Gestión de categorías.
- Gestión de ejercicios.
- Gestión de membresías.
- Asignación de membresías.
- Programación de renovaciones.
- Consulta de membresías vigentes.
- Consulta de historiales.
- Activación y desactivación de registros.
- Búsqueda y filtrado de información.

============================================================
10. FUNCIONALIDADES DEL ENTRENADOR
============================================================

- Inicio y cierre de sesión.
- Dashboard del entrenador.
- Consulta de agenda semanal.
- Creación y administración de clases.
- Confirmación y rechazo de reservas.
- Consulta de asistentes.
- Gestión del catálogo de ejercicios.
- Creación de rutinas de entrenamiento.
- Configuración de ejercicios por día.
- Configuración de series, repeticiones y descansos.
- Duplicación de rutinas.
- Asignación de rutinas a clientes.
- Consulta de asignaciones.
- Cancelación de asignaciones.
- Consulta de historiales.

============================================================
11. FUNCIONALIDADES DEL CLIENTE
============================================================

- Registro de cuenta.
- Inicio y cierre de sesión.
- Dashboard personalizado.
- Consulta y actualización del perfil.
- Consulta de membresías vigentes.
- Consulta de fechas de vencimiento.
- Consulta del historial de membresías.
- Consulta de rutinas asignadas.
- Visualización de ejercicios por día.
- Consulta de series, repeticiones y descansos.
- Seguimiento temporal de la rutina.
- Consulta de clases disponibles.
- Solicitud de reservas.
- Cancelación de reservas.
- Consulta del historial de reservas.

============================================================
12. ARQUITECTURA DEL SISTEMA
============================================================

Fidness Web utiliza el patrón Modelo-Vista-Controlador (MVC), complementado mediante capas de servicios y repositorios.

La estructura principal del proyecto incluye los siguientes paquetes:

com.fidness.web.domain
    Entidades y modelos de datos.

com.fidness.web.controller
    Controladores de la aplicación.

com.fidness.web.repository
    Repositorios y acceso a datos.

com.fidness.web.service
    Servicios y reglas de negocio.

com.fidness.web.security
    Configuración y componentes de seguridad.

Adicionalmente, el proyecto contiene los siguientes directorios:

src/main/resources/templates
    Interfaces HTML y plantillas Thymeleaf.

src/main/resources/static
    Recursos estáticos, estilos CSS, imágenes y JavaScript.

src/main/resources/application.properties
    Configuración general de la aplicación.

pom.xml
    Configuración del proyecto y dependencias de Maven.

============================================================
13. SEGURIDAD Y VALIDACIONES
============================================================

El sistema incorpora mecanismos orientados a proteger la información y garantizar la consistencia de las operaciones:

- Autenticación mediante Spring Security.
- Autorización basada en roles.
- Protección de contraseñas mediante BCrypt.
- Validación de cuentas activas.
- Validación de formularios.
- Validación de propiedad de recursos.
- Prevención de registros duplicados.
- Prevención de asignaciones superpuestas.
- Control de capacidad de clases.
- Gestión transaccional.
- Conservación de registros históricos.
- Restricciones de acceso a información de otros usuarios.

Los mecanismos implementados requieren pruebas adicionales especializadas antes de un despliegue comercial.

============================================================
14. CONTENIDO DE LA ENTREGA FINAL
============================================================

La entrega final del proyecto incluye los siguientes recursos:

DOCUMENTO PRINCIPAL:

Trabajo final de investigación – Fidness Web – Grupo #10.

ANEXO 1.
Archivo exportado del prototipo desarrollado en Figma.

ANEXO 2.
Documento de historias de usuario y criterios de aceptación.

ANEXO 3.
Evidencias del desarrollo y pruebas funcionales del segundo avance de Fidness Web.

ANEXO 4.
Evidencias del desarrollo y pruebas funcionales del último avance de Fidness Web.

ANEXO 5.
Código fuente completo de la aplicación Fidness Web.

ANEXO 6.
Script SQL correspondiente a la base de datos de Fidness Web.

RECURSOS COMPLEMENTARIOS:

- Presentación final de PowerPoint.
- Archivo README.txt.
- Repositorio del proyecto en GitHub.

============================================================
15. REPOSITORIO DEL PROYECTO
============================================================

GitHub:

https://github.com/lrivero12/Fidness-Web-Proyecto-Final

El repositorio contiene el código fuente del proyecto, sujeto a los permisos de acceso correspondientes.

============================================================
16. SOLUCIÓN DE PROBLEMAS FRECUENTES
============================================================

ERROR DE CONEXIÓN CON MYSQL:

- Verificar que MySQL Server se encuentre iniciado.
- Comprobar el usuario y contraseña.
- Revisar el archivo application.properties.
- Verificar el puerto de conexión.
- Comprobar que exista la base de datos fidness_web.

ERROR DE DEPENDENCIAS MAVEN:

- Verificar la conexión a Internet.
- Desactivar el modo Offline de Maven, si está habilitado.
- Ejecutar nuevamente Clean and Build.
- Verificar la compatibilidad de la versión de Java.

ERROR DE PUERTO 8080 OCUPADO:

- Cerrar la aplicación que utiliza el puerto.
- Detener otras instancias de Spring Boot.
- Configurar un puerto alternativo en application.properties.

Ejemplo:

server.port=8081

Posteriormente, acceder mediante:

http://localhost:8081/

ERROR DE AUTENTICACIÓN:

- Verificar las credenciales ingresadas.
- Comprobar que el usuario exista en la base de datos.
- Verificar que la cuenta se encuentre activa.
- Comprobar que el usuario tenga un rol asignado.
- Verificar que la contraseña almacenada sea compatible con BCrypt.

ERROR DE TABLAS INEXISTENTES:

- Verificar la importación del archivo SQL.
- Comprobar que existan las 13 tablas.
- Revisar que la aplicación esté conectada al esquema correcto.

============================================================
17. ESTADO FINAL DEL PROYECTO
============================================================

Nombre: Fidness Web.
Tipo: Aplicación web.
Arquitectura: Modelo-Vista-Controlador.
Base de datos: MySQL.
Cantidad de tablas: 13.
Cantidad de roles: 3.
Historias de usuario definidas: 15.
Historias de usuario implementadas: 15.
Cobertura de implementación funcional: 100 %.

El porcentaje indicado corresponde a la implementación de las historias de usuario y no representa una cobertura total de pruebas de software.

La aplicación fue desarrollada y evaluada dentro de un entorno académico. Se recomienda completar las pruebas de regresión, seguridad, rendimiento y concurrencia antes de su implementación en un entorno comercial.

============================================================
18. CONSIDERACIONES FINALES
============================================================

Fidness Web fue desarrollado como parte del proyecto final del curso de Desarrollo de Aplicaciones Web y Patrones de la Universidad Fidélitas.

El sistema tiene fines académicos y demuestra la aplicación práctica de conocimientos relacionados con programación, arquitectura de software, patrones de diseño, bases de datos, seguridad informática y desarrollo web.

Los datos de demostración, precios de membresías, usuarios y programas de entrenamiento se utilizan con fines de prueba y evaluación.

============================================================
                  FIN DEL DOCUMENTO README
============================================================

Universidad Fidélitas.
Grupo #10.
Tercer Cuatrimestre, 2026.
Costa Rica.