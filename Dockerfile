FROM tomcat:9.0-jdk8-openjdk

ENV JAVA_OPTS="-Dfile.encoding=UTF-8"
ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8

COPY target/user-management.war /usr/local/tomcat/webapps/

EXPOSE 8080

CMD ["catalina.sh", "run"]
