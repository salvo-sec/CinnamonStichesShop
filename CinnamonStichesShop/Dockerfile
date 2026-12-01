# Usa un'immagine ufficiale di Tomcat con Java 17
FROM tomcat:9.0-jdk17-temurin

# Rimuove le applicazioni di default di Tomcat
RUN rm -rf /usr/local/tomcat/webapps/*

# Copia il file .war compilato dentro Tomcat, rinominandolo ROOT.war
COPY target/*.war /usr/local/tomcat/webapps/ROOT.war

# Espone la porta 8080
EXPOSE 8080

# Comando di avvio di Tomcat
CMD ["catalina.sh", "run"]