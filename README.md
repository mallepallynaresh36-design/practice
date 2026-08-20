# DevOps Tomcat CI/CD Demo

This is a small real-world-style Java WAR project for practicing:

Git/GitHub -> Jenkins Agent -> Maven -> Unit Test -> SonarQube -> Quality Gate -> Nexus -> Tomcat -> Smoke Test

## 1. Run locally

Requirements:
- JDK 11+
- Maven 3.9+
- Tomcat 9/10/10.1 compatible with your servlet API choice

Run:

    mvn clean test package

The WAR will be:

    target/devops-demo.war

Deploy the WAR to Tomcat's webapps directory or use the Tomcat Manager.

Application:

    http://localhost:8080/devops-demo/

Health:

    http://localhost:8080/devops-demo/health

Expected health response:

    UP

## 2. Git

    git init
    git branch -M main
    git add .
    git commit -m "Initial DevOps demo"
    git remote add origin git@github.com:YOUR-USER/devops-demo.git
    git push -u origin main

## 3. Jenkins

Create a Pipeline job and connect it to this repository.

Required Jenkins tools:
- JDK
- Maven named: mymaven
- SonarQube Scanner/SonarQube Jenkins integration
- Pipeline: Maven Integration (optional but useful)
- Credentials Binding
- Git

Create credentials:
- nexus-creds = Nexus username/password
- tomcat-creds = Tomcat manager username/password

Configure SonarQube in:
Manage Jenkins -> System -> SonarQube servers

Use the same name in Jenkinsfile:
YOUR-SONAR-CONFIG-NAME

Configure SonarQube webhook:

    http://YOUR-JENKINS/sonarqube-webhook/

The trailing slash matters.

## 4. Nexus

Create a hosted Maven2 repository in Nexus:
- maven-releases
- maven-snapshots

Update pom.xml:

    http://YOUR-NEXUS-IP:8081/repository/maven-releases/

Do NOT use the Nexus web UI URL containing #admin/... as the repository URL.
The Maven repository endpoint is the /repository/<repo-name>/ URL.

The Jenkins Nexus credential ID must match the <server><id> in settings.xml:
nexus-releases

## 5. Tomcat

Enable Tomcat Manager text interface and create a user with the manager-script role.

The Jenkins deployment uses:

    /manager/text/deploy

Make sure AWS Security Group allows Jenkins -> Tomcat on port 8080.

## 6. Pipeline flow

1. Checkout code from Git
2. Maven compiles and packages WAR
3. Unit tests run
4. SonarQube analyzes code
5. Jenkins waits for the Quality Gate
6. Maven deploys WAR to Nexus
7. Jenkins deploys WAR to Tomcat
8. curl checks /health
9. WAR is archived in Jenkins

## 7. Important troubleshooting

### Error: No plugin found for prefix 'sonar'

This project explicitly declares sonar-maven-plugin in pom.xml.

Also verify:

    mvn sonar:sonar

can download the plugin from Maven Central.

### Nexus 403 Forbidden

Usually means authentication/authorization or repository configuration.

Check:
- repository is hosted, not proxy/group
- user has permission to upload
- Jenkins credential is correct
- repository URL is correct
- <server><id> matches distributionManagement <id>

### Nexus EULA/onboarding

Complete Nexus onboarding/EULA before API uploads. If onboarding is incomplete, uploads can fail even when the URL and password look correct.

### Tomcat 401/403

Check:
- manager-script role
- username/password
- /manager/text endpoint
- Tomcat port 8080 reachable from Jenkins

### AWS networking

Allow only required traffic:
- Developer -> Jenkins 8080
- Jenkins -> Nexus 8081
- Jenkins -> Tomcat 8080
- User -> Tomcat 8080 (or preferably expose Tomcat through a load balancer/reverse proxy)

Do not open every port to 0.0.0.0/0 in a production environment.

## 8. Recommended real-world improvement

For production, do not use a static version like 1.0.0 forever. Use a release version/build number, immutable artifacts, approvals for production, secrets in Jenkins Credentials, HTTPS, restricted security groups, and separate dev/stage/prod environments.
