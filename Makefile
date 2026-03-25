source = $(wildcard src/*.java) 

build :
	javac -d bin $(source)
	@echo "Compilo Exitosamente!!!"
run:
	java -cp bin Main