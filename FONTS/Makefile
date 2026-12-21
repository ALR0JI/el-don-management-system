BACKEND_SRC  := $(shell find backend/src/main -name "*.java")
FRONTEND_SRC := $(shell find frontend/src/main -name "*.java")
TEST_SRC     := $(shell find backend/src/test -name "*.java")

TEST_CLASSES := $(shell for f in $$(grep -rl "@Test" backend/src/test --include="*Test.java"); do \
                  pkg=$$(sed -n 's/^package \([^;]*\);.*/\1/p' $$f); \
                  echo $${pkg:+$$pkg.}$$(basename $$f .java); done)
TEST_CP      := out/backend:out/test:backend/lib/*
JAR          := ../EXE/GestionaTusAtracos.jar

.PHONY: compile run jar clean compile-test test javadoc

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

# make test
# make test T=test.model.MisionTest (solo una clase de test, con su paquete)
test: compile-test
	java -cp "$(TEST_CP)" org.junit.runner.JUnitCore $(if $(T),$(T),$(TEST_CLASSES))

# genera la documentacion Javadoc (incluidos los miembros privados) en DOCS/javadoc
javadoc:
	rm -rf ../DOCS/javadoc
	javadoc -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -private -author -quiet \
		-doctitle "Sistema de Gesti&oacute; Criminal - PROP Subgrupo 12.2 (versi&oacute;n 3.0)" \
		-windowtitle "PROP 12.2 - Javadoc" \
		-d ../DOCS/javadoc -sourcepath backend/src:frontend/src/main -subpackages main:presentacion

clean:
	rm -rf out
