sourceGET = $(wildcard src/get/*.java)
sourcePOST = $(wildcard src/post/*.java)
source = $(wildcard src/*.java) $(sourceGET) $(sourcePOST)
JAVAPATH = C:\Program Files\Java\jdk-21\bin
JAVAC = $(JAVAPATH)\javac.exe
JAVA = $(JAVAPATH)\java.exe

build :
	$(JAVAC) -d bin $(source)
	@echo "Compilo Exitosamente!!!"
run-server:
	$(JAVA) -cp bin Main Server	
run-cliente:
	$(JAVA) -cp bin Main Cliente
push:
	git status
	git add .
	git commit -a
	git push