sourceDATA = $(wildcard src/data/exam/*.java) $(wildcard src/data/submission/*.java)
sourceCLIENTE = $(wildcard src/cliente/*.java) $(wildcard src/cliente/ui/*.java)
sourceSERVER = $(wildcard src/server/*.java) $(wildcard src/server/ui/*.java)
source =  $(sourceDATA) $(sourceCLIENTE) $(sourceSERVER)   $(wildcard src/*.java)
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
	$(JAR) cvfm MyJar.jar manifest.txt -C bin/ .
run:
	$(JAVA) $(LIBR) Main Both	
run-server:
	$(JAVA) $(LIBR) Main Server	
run-cliente:
	$(JAVA) $(LIBR) Main Cliente
run-jar:
	$(JAVA) -jar MyJar.jar Both
push:
	git status
	git add .
	git commit -a
	git push