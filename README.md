# Inventory Tracker

Console app in plain Java (Libary are installed in /lib )

## Requirement 
    MariaDb 
    jdk 
## Run (from the project root)
    copy .env.example and set the credential point it to desired database
    start maria db 
    bash
    javac -cp lib/mariadb-java-client-4.0.0.jar -d out $(find src -name "*.java")
    sudo systemctl start mariadb
    java -cp out:lib/mariadb-java-client-4.0.0.jar com.inventory.Main
    
