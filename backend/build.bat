call mvn clean package -DskipTests -Dquarkus.profile=%1 -Dquarkus.container-image.build=true

call C:\Desenvolvimento\doctl-1.59.0-windows-amd64\doctl.exe auth switch --context default

call C:\Desenvolvimento\doctl-1.59.0-windows-amd64\doctl.exe registry login

call docker push registry.digitalocean.com/thinkproject/sistemaged-backend:%1
