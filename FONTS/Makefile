BACKEND_SRC  := $(shell find backend/src/main -name "*.java")
FRONTEND_SRC := $(shell find frontend/src/main -name "*.java")
TEST_SRC     := $(shell find backend/src/test -name "*.java")

TEST_CLASSES := $(shell for f in $$(grep -rl "@Test" backend/src/test --include="*Test.java"); do \
                  pkg=$$(sed -n 's/^package \([^;]*\);.*/\1/p' $$f); \
                  echo $${pkg:+$$pkg.}$$(basename $$f .java); done)
TEST_CP      := out/backend:out/test:backend/lib/*
DRIVER_SRC   := $(shell find backend/src/drivers -name "*.java")
DRIVER_CP    := ../EXE/out
JAR          := ../EXE/GestionaTusAtracos.jar

.PHONY: compile run jar clean compile-test test compile-drivers driver test-juegos javadoc

compile:
	mkdir -p out/backend out/frontend
	javac -encoding UTF-8 -d out/backend $(BACKEND_SRC)
	javac -encoding UTF-8 -cp out/backend -d out/frontend $(FRONTEND_SRC)
	cp -R frontend/src/main/resources/. out/frontend/

run: compile
	java -cp out/backend:out/frontend presentacion.Main

# genera el ejecutable de la aplicacion en EXE (se lanza con los scripts ejecutar.* de EXE)
jar: compile
	jar --create --file $(JAR) --main-class presentacion.Main -C out/backend . -C out/frontend .

compile-test: compile
	mkdir -p out/test
	javac -encoding UTF-8 -cp "$(TEST_CP)" -d out/test $(TEST_SRC)


test: compile-test
	java -cp "$(TEST_CP)" org.junit.runner.JUnitCore $(if $(T),$(T),$(TEST_CLASSES))

compile-drivers:
	mkdir -p $(DRIVER_CP)
	javac -encoding UTF-8 -d $(DRIVER_CP) $(BACKEND_SRC) $(DRIVER_SRC)

# make driver
# make driver IN=ruta/entrada.txt (ruta relativa al directorio EXE)
D ?= DriverPrincipal
driver: compile-drivers
	cd ../EXE && java -Dstdout.encoding=UTF-8 -cp out drivers.$(D) $(if $(IN),< $(IN))

# ejecuta cada juego de prueba de EXE y compara su salida con la esperada
test-juegos: compile-drivers
	@cd ../EXE && for e in 0*/entrada*.txt; do \
		s=$$(echo $$e | sed 's/entrada/salida/; s/\.txt$$/.out/'); \
		java -Dstdout.encoding=UTF-8 -cp out drivers.DriverPrincipal < $$e | diff -q - $$s > /dev/null && echo "OK $$e" || echo "DIFERENTE $$e"; \
	done

# genera la documentacion Javadoc (incluidos los miembros privados) en DOCS/javadoc
javadoc:
	rm -rf ../DOCS/javadoc
	javadoc -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -private -author -quiet \
		-doctitle "Sistema de Gesti&oacute; Criminal - PROP Subgrupo 12.2 (versi&oacute;n 3.0)" \
		-windowtitle "PROP 12.2 - Javadoc" \
		-d ../DOCS/javadoc -sourcepath backend/src:frontend/src/main -subpackages main:presentacion

clean:
	rm -rf out $(DRIVER_CP)
