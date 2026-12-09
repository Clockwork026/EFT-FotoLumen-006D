# EFT-FotoLumen-006D
Examen Transversal de Desarrollo Orientado a Objetos

Sistema de gestión de solicitudes para estudio fotográfico **FotoLumen** (Caso 06 - Variantes R1 / I1).

- **Estudiante:** Nicolás Pavlich
- **Asignatura:** DSY1102 - Programación Orientada a Objetos
- **Sección:** 006D
- **Modalidad:** Individual


## FotoLumen - Sistema de Gestión de Estudio Fotográfico

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX 21** y **MySQL** bajo una arquitectura por capas (**Model – DAO – Repository – Controller – View**) para administrar clientes y reservas de sesiones fotográficas de tipo **Retrato** y **Producto**.

---

## Arquitectura del Proyecto

El código fuente está organizado siguiendo separación de responsabilidades y programación orientada a objetos (herencia, polimorfismo e interfaces):

```text
src/main/
├── java/cl/duoc/fotolumen/
│   ├── controller/
│   │   └── MainController.java          # Controlador JavaFX que enlaza la vista FXML con los repositorios
│   ├── dao/
│   │   ├── ClienteDAO.java              # Operaciones CRUD JDBC (PreparedStatement) para clientes
│   │   ├── ReservaFotoDAO.java          # Operaciones CRUD JDBC para reservas polimórficas
│   │   └── PersistenciaException.java   # Excepción personalizada para encapsular errores de SQL
│   ├── database/
│   │   └── DatabaseConnection.java      # Gestión de conexión JDBC hacia MySQL (XAMPP)
│   ├── model/
│   │   ├── Resumible.java               # Interfaz polimórfica para generación de resúmenes
│   │   ├── Cliente.java                 # Entidad cliente con validaciones de dominio
│   │   ├── ReservaFoto.java             # Clase base abstracta para reservas fotográficas
│   │   ├── Retrato.java                 # Subclase con recargos por cantidad de personas y maquillaje
│   │   └── Producto.java                # Subclase con recargos por cantidad de productos y fondo
│   ├── repository/
│   │   ├── ClienteRepository.java       # Caché en memoria, reglas de unicidad y generación de códigos
│   │   └── ReservaFotoRepository.java   # Validación de disponibilidad, filtros y cálculo de ingresos
│   ├── App.java                         # Clase principal de JavaFX (carga de FXML y Stage)
│   └── Launcher.java                    # Punto de entrada auxiliar para ejecución sin conflictos de módulos
└── resources/
    ├── cl/duoc/fotolumen/view/
    │   └── main-view.fxml               # Interfaz gráfica con pestañas para Reservas y Clientes
    └── schema.sql                       # Script SQL de creación de base de datos, tablas y datos iniciales
