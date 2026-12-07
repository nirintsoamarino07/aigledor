@REM  Pointer JAVA_HOME vers Java 8

@REM  Mettre Java 8 et Ant en tête de liste du PATH
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-8.0.504.1-hotspot"
$env:PATH = "$env:JAVA_HOME\bin;C:\apache-ant-1.10.18-bin\apache-ant-1.10.18\bin" + $env:PATH

@REM  Lancer la compilation et le déploiement
ant -f build-aigledor.xml