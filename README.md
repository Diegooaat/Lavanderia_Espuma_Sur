#Lavanderia_Espuma_Sur
Aplicación de escritorio utilizando el lenguaje de programación de Java + JavaFX + MySQL para registrar y controlar pedidos de una lavandería: ropa, ropa de cama y alfombras. Proyecto de Lavanderia Espuma Sur – Desarrollo Orientado a Objetos

Qué hace
Registrar, editar y eliminar pedidos.
Buscar por código, nombre o RUT, y filtrar por tipo.
Avanzar el estado del pedido: Recibido, En lavado, Listo, Entregado.
Calcular el valor de cada pedido según su tipo.
Límite de 5 pedidos por cliente.
Conceptos de POO usados
Herencia: Ropa, RopaDeCama y Alfombra extienden la clase abstracta Pedido.
Polimorfismo: cada tipo calcula su propio precio con calcularPrecio().
Interfaz: IDesinfectable.
Patrón DAO para acceder a la base de datos.
Cómo ejecutarlo
Iniciar MySQL Query Browser
Ejecutar script.sql para crear la base de datos y las tablas.
Revisar usuario y clave en dao/Conexion.java.
Abrir el proyecto en IntelliJ y ejecutar la clase Launcher.

Autor
Jhustin Paredes

Diego vergara