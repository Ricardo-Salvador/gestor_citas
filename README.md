# Sistema de Administración de Citas Médicas (Java)

Aplicación de consola en Java 17 que simula la administración de citas médicas:
alta de doctores, pacientes y citas, con control de acceso de administrador
(máximo 3 intentos) y persistencia en archivos de texto plano (CSV/JSON).

## Características técnicas

- **Arquitectura POO**: herencia (`Persona` → `Doctor`/`Paciente`/`Administrador`),
  polimorfismo (`getTipo()`, `getDescripcion()`) e interfaces
  (`IRepositorio`, `Validable`, `IAutenticacion`, `IFormato`).
- **Patrón Repositorio Genérico**: `Repositorio<T>` abstracto + repositorios concretos.
- **Patrón Estrategia para formatos**: `FormatoCSV` / `FormatoJSON` intercambiables.
- **Manejo centralizado de excepciones**: `ManejadorExcepciones` evita que el
  programa termine abruptamente ante errores de E/S o de entrada del usuario.
- **Persistencia auto-reparable**: al iniciar, `GestorArchivos` valida la carpeta
  `db/` y **regenera los archivos faltantes**.
- **FAT JAR portable**: empaquetado con `maven-shade-plugin`.

## Estructura del proyecto

```
sistema_citas_medicas/
├── pom.xml                     # Configuración Maven + Shade (FAT JAR)
├── .gitignore                  # Ignora target/, *.class, IDEs, etc.
├── setup_git.sh                # Script que genera branches/merges/tag v1.0
├── db/
│   └── .gitignore              # Ignora el contenido de db/ (no se sube al repo)
└── src/main/java/com/clinica/
    ├── model/        Persona, Doctor, Paciente, Administrador, Cita,
    │                 Validable, IAutenticacion
    ├── repository/   IRepositorio, Repositorio<T>, RepositorioDoctor,
    │                 RepositorioPaciente, RepositorioCita
    ├── format/       IFormato, FormatoCSV, FormatoJSON
    ├── util/         GestorArchivos, ManejadorExcepciones, SistemaMenu
    └── service/      SistemaCitas (clase principal con main)
```

## Compilación (FAT JAR)

Requisitos: **JDK 17** y **Maven 3.8+**.

```bash
mvn clean package
```

Esto genera el JAR portable:

```
target/sistema-citas.jar
```

## Ejecución

```bash
java -jar target/sistema-citas.jar
```

Credenciales del administrador por defecto:

- Usuario: `admin`
- Contraseña: `admin123`

> Los datos se guardan automáticamente en la carpeta `db/` (archivos
> `doctores.csv`, `pacientes.csv`, `citas.csv`). Esta carpeta y su contenido
> **no se suben al repositorio** gracias a `db/.gitignore`.

## Flujo de trabajo Git solicitado

El script `setup_git.sh` reproduce automáticamente:

- Rama `master`: código final estable + **tag `v1.0`**.
- Rama `develop`: integra **todos** los commits del desarrollo.
- Una rama por funcionalidad (`feature/...`) con sus commits.
- Cada feature hace **merge a `develop` sin borrar** la rama de origen
  (se usa `git merge --no-ff`, nunca `git branch -d`).

Ejecútalo en la raíz del proyecto:

```bash
bash setup_git.sh
```

Luego súbelo a tu GitHub (con **tus** credenciales):

```bash
git remote add origin https://github.com/USUARIO/sistema-citas-medicas.git
git push -u origin --all
git push origin --tags
```
