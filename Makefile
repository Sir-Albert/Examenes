sourceDATA = $(wildcard src/data/exam/*.java) $(wildcard src/data/submission/*.java)
sourceCLIENTE = $(wildcard src/cliente/*.java) $(wildcard src/cliente/ui/*.java)
sourceSERVER = $(wildcard src/server/*.java) $(wildcard src/server/ui/*.java)
source =  $(sourceDATA) $(sourceCLIENTE) $(sourceSERVER)   $(wildcard src/*.java)
JAVAPATH = C:\Program Files\Java\jdk-21\bin
JAVAC = "$(JAVAPATH)/javac.exe"
JAVA = "$(JAVAPATH)/java.exe"
JAVAW = "$(JAVAPATH)/javaw.exe"
JAR = "$(JAVAPATH)/jar.exe"
LIB = -cp lib/gson-2.13.1.jar
LIBR = -cp ".;lib/gson-2.13.1.jar;bin"

build :
	$(JAVAC) $(LIB) -d bin $(source) 
	@echo "Compilo Exitosamente!!!"
	$(JAR) cvfm MyCliente.jar manifestCliente.txt -C bin/ data -C bin/ cliente -C bin/ MainCliente.class
	$(JAR) cvfm MyServer.jar manifestServer.txt -C bin/ data -C bin/ server -C bin/ MainServer.class
	@echo "Jar Generados Exitosamente!!!"
run:
	$(JAVA) $(LIBR) Main Both	
run-server:
	$(JAVA) -jar MyServer.jar
run-cliente:
	$(JAVA) -jar MyCliente.jar
push:
	git status
	git add .
	git commit -a
	git push