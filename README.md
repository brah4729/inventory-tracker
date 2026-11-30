# Inventory Tracker

Console app in plain Java (no libraries).

## Run (from the project root)

    mkdir -p out
    javac -d out $(find src -name "*.java")
    java -cp out com.inventory.Main

## Run with db enabled version 

    javac -cp lib/mariadb-java-client-4.0.0.jar -d out $(find src -name "*.java")
    sudo systemctl start mariadb
    java -cp out:lib/mariadb-java-client-4.0.0.jar com.inventory.Main

On Windows PowerShell:

    mkdir out -Force
    javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
    java -cp out com.inventory.Main
