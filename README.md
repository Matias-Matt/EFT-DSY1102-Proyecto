# SelloCraft

Aplicación de escritorio en JavaFX para gestionar órdenes de fabricación de sellos (**SelloManual** y **SelloAutomatico**), desarrollada para la Evaluación Final Transversal (EFT) de **DSY1102 – Programación Orientada a Objetos** (Duoc UC).

**Integrantes:**
* Benjamin Barrios
* Matías Rojas

---

## Descripción del proyecto

Sistema desarrollado bajo arquitectura **MVC** y patrón **DAO / Repository** para registrar, consultar, editar y eliminar órdenes de sellos (`OrdenSello`) asociadas a un cliente (`Comprador`), con persistencia en MySQL:

* **Sello Manual:** `unidades × caracteres × tarifa` ($50 goma / $150 polímero).
* **Sello Automático:** `unidades × (tarifa tamaño + recargo tinta)` ($2.000 pequeño / $3.500 grande; +$500 tinta color).
* **Variante R3 (Cupo activo):** máximo 10 órdenes manuales y 8 automáticas activas al mismo tiempo (no cuenta las *Finalizadas*).
* **Variante I2 (Estilo visual):** filas de la tabla pintadas según su estado (*Pendiente*, *En proceso*, *Finalizada*).

---

## Tecnologías utilizadas

* **Java 21**
* **JavaFX 21.0.6** (FXML + CSS)
* **MySQL 8** (`mysql-connector-j 8.4.0` vía JDBC)
* **Maven** (`javafx-maven-plugin`)
* **Git y GitHub**

---

## Instalación, configuración y ejecución

### Requisitos
* JDK 21 instalado.
* MySQL Server 8 activo en el puerto `3306`.

### Pasos
1. **Clonar el repositorio:**
   ```bash
   git clone [https://github.com/Matias-Matt/EFT-DSY1102-Proyecto.git](https://github.com/Matias-Matt/EFT-DSY1102-Proyecto.git)
   cd EFT-DSY1102-Proyecto
