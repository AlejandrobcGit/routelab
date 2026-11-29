# Guía de arranque (tarea T01 de la Fase 1)

Objetivo: tener el esqueleto multi-módulo funcionando antes de implementar nada.

## 1. Requisitos
JDK 21 · Maven · Node LTS · Git. Comprueba: `java -version`, `mvn -v`, `node -v`, `git --version`.

## 2. Módulo API (start.spring.io)
| Campo | Valor |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | 4.1.x (estable, no SNAPSHOT) |
| Group / Artifact | `com.routelab` / `routelab-api` |
| Packaging / Java | Jar / 21 |
| Dependencies | Spring Web |

Nada más (constitución, principio 6): sin JPA, PostgreSQL ni Docker hasta que una fase lo exija.
Descomprime dentro de `routelab/`. Verifica los nombres de los starters en el `pom.xml` generado (ADR-004).

## 3. Raíz multi-módulo
`pom.xml` en la raíz:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.routelab</groupId>
  <artifactId>routelab</artifactId>
  <version>0.1.0-SNAPSHOT</version>
  <packaging>pom</packaging>
  <modules>
    <module>routing-engine</module>
    <module>routelab-api</module>
  </modules>
</project>
```

`routing-engine/pom.xml` (Java puro, **sin parent de Spring**):

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.routelab</groupId>
  <artifactId>routing-engine</artifactId>
  <version>0.1.0-SNAPSHOT</version>
  <properties>
    <maven.compiler.release>21</maven.compiler.release>
  </properties>
  <dependencies>
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version><!-- última estable en Maven Central --></version>
      <scope>test</scope>
    </dependency>
  </dependencies>
</project>
```

En `routelab-api/pom.xml`: `<version>0.1.0-SNAPSHOT</version>` y la dependencia al motor:

```xml
<dependency>
  <groupId>com.routelab</groupId>
  <artifactId>routing-engine</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```

Comprueba desde la raíz: `mvn -q verify`.

## 4. Frontend
```bash
npm create vite@latest routelab-web -- --template react-ts
```
Tailwind y TanStack Query no se instalan en T01: se evaluarán y justificarán en `plan.md` cuando se ejecuten las tareas T13/T14.

## 5. Git
```bash
git init
printf "target/\nnode_modules/\n.idea/\n*.iml\n.DS_Store\n" > .gitignore
git add . && git commit -m "T01: esqueleto del proyecto"
```

## 6. Cierre de T01
Marca `T01` como hecha en `specs/001-graph/tasks.md`.

## 7. Arrancar el agente
- OpenCode: `opencode` desde la raíz; elige modelo con su selector. **No ejecutes `/init`.**
- Claude Code: `claude` desde la raíz.

## 8. Primer ciclo
```
/analyze 1
/implement T02
/implement T03
```
Tras cada tarea, ejecuta tú mismo `mvn -pl routing-engine test`.
