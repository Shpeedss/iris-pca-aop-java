# Iris Veri Seti Üzerinde PCA ve AspectJ ile AOP İzleme

Bu proje, **Iris** veri seti üzerinde **Temel Bileşenler Analizi (PCA)** uygulamak ve analiz sürecini **Aspect-Oriented Programming (AspectJ)** yaklaşımıyla izlemek, doğrulamak, loglamak ve performans metriklerini toplamak amacıyla Java ile geliştirilmiştir.

## Proje Yapısı

```text
iris-pca-aop-java/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/example/pcaaop/
        │       ├── Main.java
        │       ├── model/
        │       │   └── IrisRecord.java
        │       ├── pipeline/
        │       │   └── IrisPcaPipeline.java
        │       └── aspect/
        │           ├── MetricsCollector.java
        │           └── PcaMonitoringAspect.java
        └── resources/
            └── iris.csv
```

## Kullanılan Teknolojiler

- **Java 11** & **Maven**
- **AspectJ** (`aspectjrt`, `aspectjweaver`, `aspectj-maven-plugin`)
- **EJML** (`ejml-all`) matris ve özdeğer/özvektör işlemleri için

## Derleme ve Çalıştırma

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.example.pcaaop.Main"
```
