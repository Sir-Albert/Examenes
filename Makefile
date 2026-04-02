sourceGET = $(wildcard src/get/*.java)
sourcePOST = $(wildcard src/post/*.java)
sourceUI = $(wildcard src/ui/*.java)
source =  $(sourceGET) $(sourcePOST) $(sourceUI) $(wildcard src/*.java)
JAVAPATH = C:\Program Files\Java\jdk-21\bin
JAVAC = "$(JAVAPATH)\javac.exe"
JAVA = "$(JAVAPATH)\java.exe"
LIB = -cp lib/gson-2.13.1.jar
LIBR = -cp ".;lib/gson-2.13.1.jar;bin"
build :
	$(JAVAC) $(LIB) -d bin $(source)
	@echo "Compilo Exitosamente!!!"
run-server:
	$(JAVA) $(LIBR) Main Server	
run-cliente:
	$(JAVA) $(LIBR) Main Cliente
push:
	git status
	git add .
	git commit -a
	git push