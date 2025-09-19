.PHONY: clean jar run

all: jar

clean:
	mvn clean

jar:
	mvn package

run: jar
	java -jar target/web1-1.0.jar