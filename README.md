# ShopEasy — Ecommerce App with Full Jenkins CI/CD Pipeline

A minimal Java Servlet/JSP e-commerce app (product listing + cart), packaged as a
WAR, containerized with Tomcat, and deployed through a complete Jenkins pipeline:

```
Checkout → Maven Build & Unit Test → SonarQube Scan → Quality Gate
→ Docker Build → Push to Registry → Deploy (Tomcat container)
```

---

## 1. Project Structure

```
ecommerce-app/
├── pom.xml                     # Maven build config (WAR packaging, Sonar plugin)
├── Dockerfile                  # Multi-stage: Maven build -> Tomcat runtime
├── Jenkinsfile                 # Full CI/CD pipeline definition
├── src/main/java/...           # Servlets, service, model
├── src/main/webapp/...         # JSP views + CSS
├── src/test/java/...           # JUnit tests
└── local-devops-stack/
    └── docker-compose.yml      # Optional: local Jenkins + SonarQube for practice
```

---

## 2. Run It Locally (Without Jenkins) — Sanity Check

```bash
mvn clean package
docker build -t ecommerce-app:local .
docker run -d -p 8081:8080 --name ecommerce-local ecommerce-app:local
```
Visit: `http://localhost:8081/`

---

## 3. Jenkins Setup (One-Time)

### Plugins required
- Pipeline
- Git
- Docker Pipeline
- SonarQube Scanner
- Credentials Binding
- JUnit

### Global Tool Configuration
`Manage Jenkins → Tools → Maven installations` → Add Maven, name it exactly `Maven3`
(the Jenkinsfile references this name in the `tools {}` block).

### SonarQube Server
`Manage Jenkins → System → SonarQube servers` → Add:
- Name: `SonarServer` (must match Jenkinsfile)
- Server URL: your SonarQube URL
- Auth token: generate in SonarQube → My Account → Security → Generate Token,
  add it as a Secret Text credential and select it here.

Also add a webhook in **SonarQube → Administration → Configuration → Webhooks**
pointing to: `http://<your-jenkins-url>/sonarqube-webhook/` — this is what lets
the `waitForQualityGate` step in the Jenkinsfile actually receive the pass/fail result.

### Credentials
`Manage Jenkins → Credentials → System → Global credentials`:
| ID | Type | Purpose |
|---|---|---|
| `docker-hub-creds` | Username/Password | Push images to your registry |
| `tomcat-creds` (only if using Option B deploy) | Username/Password | Deploy WAR to external Tomcat |

### Agent requirements
The Jenkins agent executing this pipeline needs:
- Docker installed and the Jenkins user able to run `docker` commands
  (add jenkins user to `docker` group, or run agent container with the
  Docker socket mounted — see `local-devops-stack/docker-compose.yml`)
- Network access to your Docker registry and to wherever you deploy

---

## 4. Configure the Jenkinsfile for Your Environment

Edit the `environment {}` block at the top of `Jenkinsfile`:
```groovy
DOCKER_REGISTRY = "docker.io/yourdockerhubusername"   // <-- change this
```
Change to your actual registry (Docker Hub namespace, Nexus URL, ECR URI, Harbor URL, etc).

---

## 5. Two Deployment Options (Already in the Jenkinsfile)

**Option A — Deploy as a container (active by default)**
The Docker image already contains Tomcat + the app (see `Dockerfile`). The
pipeline's `Deploy - Docker Container` stage just stops the old container and
runs the new image. This is the recommended approach for anything modern
(portable, reproducible, no manual server config drift).

**Option B — Deploy WAR to an existing external Tomcat (commented out)**
If you already run a standalone Tomcat server (not containerized) and just
want Jenkins to push the WAR to it, uncomment the `Deploy - Remote Tomcat
Manager` stage. It uses Tomcat's Manager text API (`curl -T ... /manager/text/deploy`).
Requires enabling the `manager-script` role for a user in Tomcat's
`conf/tomcat-users.xml` on the target server.

Comment out whichever option you're not using — don't run both.

---

## 6. Creating the Jenkins Job

1. New Item → Pipeline (or Multibranch Pipeline if using feature branches)
2. Pipeline → Definition: "Pipeline script from SCM"
3. SCM: Git → point to the repo containing this project
4. Script Path: `Jenkinsfile`
5. Save → Build Now

---

## 7. What Each Stage Does (Interview-Ready Explanation)

| Stage | What happens | Why it matters |
|---|---|---|
| Checkout | Pulls source from SCM | Standard first step |
| Build & Unit Test | `mvn clean package`, runs JUnit tests, archives the WAR | Fail fast before wasting time on scan/deploy |
| SonarQube Analysis | Static code analysis (bugs, code smells, coverage, duplication) | Enforces code quality standards |
| Quality Gate | Blocks the pipeline if Sonar thresholds aren't met | Prevents bad code from reaching production |
| Docker Build | Builds the image using the multi-stage Dockerfile | Reproducible, immutable artifact |
| Docker Push | Pushes image to registry, tagged with build number + `latest` | Makes the artifact available for deployment anywhere |
| Deploy | Runs (or updates) the container / pushes WAR to Tomcat | Actual delivery to running environment |

---

## 8. Local Practice Environment (Optional)

If you don't have access to a real Jenkins/SonarQube, spin one up locally:
```bash
cd local-devops-stack
docker compose up -d
```
- Jenkins: `http://localhost:8080`
- SonarQube: `http://localhost:9000` (default login `admin`/`admin`, you'll
  be forced to change it on first login)

---

## 9. Notes / Things to Double-Check Before Running For Real

- This project was built and code-reviewed in a sandboxed environment
  without live access to Maven Central or a Docker daemon, so **run `mvn
  clean package` and `docker build` yourself once** before wiring it into
  Jenkins, just to confirm your local Maven/Docker versions play nicely.
- `tomcat:10.1-jdk17-temurin` requires Jakarta EE 9+ APIs (`jakarta.*`
  packages) — that's why the servlets use `jakarta.servlet.*` imports, not
  the older `javax.servlet.*`. If you swap to an older Tomcat 8/9 base
  image, you'd need to switch back to `javax.*` imports and a matching
  `javax.servlet-api` dependency in `pom.xml`.
