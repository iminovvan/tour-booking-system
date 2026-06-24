#!/bin/bash

export CATALINA_HOME=/opt/homebrew/Cellar/tomcat/11.0.22/libexec

mvn clean package -DskipTests || exit 1

rm -rf "$CATALINA_HOME/webapps/tour-booking-system"
rm -f "$CATALINA_HOME/webapps/tour-booking-system.war"

cp target/tour-booking-system.war "$CATALINA_HOME/webapps/"

$CATALINA_HOME/bin/catalina.sh stop
$CATALINA_HOME/bin/catalina.sh start
