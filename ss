[1mdiff --git a/pom.xml b/pom.xml[m
[1mindex 7bacd5d..cd49a34 100644[m
[1m--- a/pom.xml[m
[1m+++ b/pom.xml[m
[36m@@ -46,6 +46,15 @@[m
 			<artifactId>lombok</artifactId>[m
 			<optional>true</optional>[m
 		</dependency>[m
[32m+[m		[32m<dependency>[m
[32m+[m			[32m<groupId>org.springframework.boot</groupId>[m
[32m+[m			[32m<artifactId>spring-boot-starter-data-jpa</artifactId>[m
[32m+[m		[32m</dependency>[m
[32m+[m		[32m<dependency>[m
[32m+[m			[32m<groupId>org.postgresql</groupId>[m
[32m+[m			[32m<artifactId>postgresql</artifactId>[m
[32m+[m			[32m<scope>runtime</scope>[m
[32m+[m		[32m</dependency>[m
 		<dependency>[m
 			<groupId>org.springframework.boot</groupId>[m
 			<artifactId>spring-boot-starter-webmvc-test</artifactId>[m
[1mdiff --git a/src/main/java/com/example/chamados/model/Ticket.java b/src/main/java/com/example/chamados/model/Ticket.java[m
[1mindex 9b6fb28..f9471c6 100644[m
[1m--- a/src/main/java/com/example/chamados/model/Ticket.java[m
[1m+++ b/src/main/java/com/example/chamados/model/Ticket.java[m
[36m@@ -1,17 +1,28 @@[m
 package com.example.chamados.model;[m
 [m
 import lombok.*;[m
[32m+[m[32mimport jakarta.persistence.Entity;[m
[32m+[m[32mimport jakarta.persistence.EnumType;[m
[32m+[m[32mimport jakarta.persistence.Enumerated;[m
[32m+[m[32mimport jakarta.persistence.GeneratedValue;[m
[32m+[m[32mimport jakarta.persistence.GenerationType;[m
[32m+[m[32mimport jakarta.persistence.Id;[m
 [m
[32m+[m[32m@Entity[m
 @Getter[m
 @Setter[m
 @NoArgsConstructor[m
 @AllArgsConstructor[m
 public class Ticket {[m
 [m
[32m+[m[32m    @Id[m
[32m+[m[32m    @GeneratedValue(strategy = GenerationType.IDENTITY)[m
     private Long id;[m
     private String titulo;[m
     private String solicitante;[m
     private String setor;[m
[32m+[m[32m    @Enumerated(EnumType.STRING)[m
     private Priority prioridade;[m
[32m+[m[32m    @Enumerated(EnumType.STRING)[m
     private Status status;[m
 }[m
[1mdiff --git a/src/main/resources/application.properties b/src/main/resources/application.properties[m
[1mindex ed66abf..40a1a4d 100644[m
[1m--- a/src/main/resources/application.properties[m
[1m+++ b/src/main/resources/application.properties[m
[36m@@ -1 +1,6 @@[m
 spring.application.name=chamados[m
[32m+[m
[32m+[m[32mspring.datasource.url=jdbc:postgresql://localhost:5432/chamados_db[m
[32m+[m[32mspring.datasource.username=postgres[m
[32m+[m[32mspring.datasource.password=${DB_PASSWORD}[m
[32m+[m[32mspring.jpa.hibernate.ddl-auto=update[m
