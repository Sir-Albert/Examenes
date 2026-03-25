source = $(wildcard src/*.java) 
JAVAPATH = C:\Program Files\Java\jdk-21\bin
JAVAC = $(JAVAPATH)\javac.exe
JAVA = $(JAVAPATH)\java.exe

build :
	$(JAVAC) -d bin $(source)
	@echo "Compilo Exitosamente!!!"
run:
	$(JAVA) -cp bin Main
push:
	git status
	git add .
	git commit -a
	git push