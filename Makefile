sourceGET = $(wildcard src/get/*.java)
sourcePOST = $(wildcard src/post/*.java)
sourceUI = $(wildcard src/ui/*.java)
sourceNET = $(wildcard src/net/*.java)
source =  $(sourceGET) $(sourcePOST) $(sourceUI) $(sourceNET) $(wildcard src/*.java)
JAVAPATH = C:\Program Files\Java\jdk-21\bin
JAVAC = "$(JAVAPATH)\javac.exe"
JAVA = "$(JAVAPATH)\java.exe"
JAVAW = "$(JAVAPATH)\javaw.exe"
JAR = "$(JAVAPATH)\jar.exe"
LIB = -cp lib/gson-2.13.1.jar
LIBR = -cp ".;lib/gson-2.13.1.jar;bin"
build :
	$(JAVAC) $(LIB) -d bin $(source) 
	@echo "Compilo Exitosamente!!!"
run:
	$(JAVA) $(LIBR) Main Both	
run-server:
	$(JAVA) $(LIBR) Main Server	
run-cliente:
	$(JAVA) $(LIBR) Main Cliente
test:
	$(JAVAW) -jar MyJar.jar Cliente
build-jar:
	$(JAR) cvfm MyJar.jar manifest.txt -C bin/ .
run-jar:
	$(JAVA) -jar MyJar.jar Both
push:
	git status
	git add .
	git commit -a
	git push