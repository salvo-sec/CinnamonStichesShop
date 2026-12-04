# Usa un'immagine ufficiale di Tomcat con Java 17
FROM tomcat:9.0-jdk17-temurin

# Crea un utente non-root, rimuove le applicazioni di default e assegna i permessi alle directory
RUN groupadd -r tomcat && \
    useradd -r -g tomcat tomcat && \
    rm -rf /usr/local/tomcat/webapps/* && \
    chown -R tomcat:tomcat /usr/local/tomcat

# Copia il file .war mantenendolo di proprietà di root (sola lettura per l'utente tomcat)
COPY target/*.war /usr/local/tomcat/webapps/ROOT.war

# Esegue il container come utente non privilegiato
USER tomcat

# Espone la porta 8080
EXPOSE 8080

# Comando di avvio di Tomcat
CMD ["catalina.sh", "run"]