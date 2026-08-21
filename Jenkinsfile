// =========================================================================
// Jenkinsfile - Ecommerce App CI/CD Pipeline
//
// Flow: Checkout -> Build & Unit Test -> SonarQube Scan -> Quality Gate
//       -> Docker Build -> Push to Registry -> Deploy (Tomcat container)
//
// PRE-REQUISITES (configure once in Jenkins before running):
//   1. Plugins installed: Pipeline, Git, Docker Pipeline, SonarQube Scanner,
//      Credentials Binding, JUnit
//   2. Manage Jenkins -> Tools -> add a Maven installation named "Maven3"
//   3. Manage Jenkins -> System -> SonarQube Servers -> add server named
//      "SonarServer" with its URL, and a token credential
//   4. Credentials store must contain:
//        - "docker-hub-creds"  (Username/Password) -> your registry login
//        - "sonar-token"       (Secret text)         -> SonarQube token (if
//          not already wired via SonarQube Servers config)
//   5. The Jenkins agent must have: Docker installed & running,
//      network access to your registry and to the deploy target
// =========================================================================

pipeline {

    agent any

    tools {
        maven 'Maven3'   // Name must match Manage Jenkins -> Tools -> Maven config
    }

    environment {
        // ---- Adjust these for your environment ----
        DOCKER_REGISTRY   = "docker.io/yourdockerhubusername"   // or your Nexus/ECR/Harbor URL
        IMAGE_NAME        = "ecommerce-app"
        IMAGE_TAG         = "${env.BUILD_NUMBER}"
        FULL_IMAGE        = "${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"
        CONTAINER_NAME    = "ecommerce-app-container"
        DEPLOY_PORT       = "8081"   // host port mapped to Tomcat's 8080 in the container
    }

    options {
        timestamps()
        timeout(time: 45, unit: 'MINUTES')
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '15'))
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Unit Test') {
            steps {
                sh 'mvn -B clean package'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
                    archiveArtifacts artifacts: 'target/*.war', fingerprint: true
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                // 'SonarServer' must match the name configured under
                // Manage Jenkins -> System -> SonarQube servers
                withSonarQubeEnv('SonarServer') {
                    sh 'mvn -B sonar:sonar'
                }
            }
        }

        stage('Quality Gate') {
            steps {
                // Pauses the pipeline (via webhook callback from SonarQube)
                // and fails the build if the quality gate is not passed.
                // Requires a webhook configured in SonarQube pointing back
                // to <jenkins-url>/sonarqube-webhook/
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh "docker build -t ${FULL_IMAGE} ."
                sh "docker tag ${FULL_IMAGE} ${DOCKER_REGISTRY}/${IMAGE_NAME}:latest"
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(
                        credentialsId: 'docker-hub-creds',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS')]) {
                    sh '''
                        echo "$DOCKER_PASS" | docker login "$DOCKER_REGISTRY" -u "$DOCKER_USER" --password-stdin
                        docker push "$FULL_IMAGE"
                        docker push "$DOCKER_REGISTRY/$IMAGE_NAME:latest"
                    '''
                }
            }
        }

        // ---------------------------------------------------------------
        // DEPLOY OPTION A (default, active below): run the image as a
        // container - Tomcat lives INSIDE the image, this is the
        // recommended modern approach.
        // ---------------------------------------------------------------
        stage('Deploy - Docker Container') {
            steps {
                sh '''
                    docker rm -f ${CONTAINER_NAME} || true
                    docker run -d \
                        --name ${CONTAINER_NAME} \
                        -p ${DEPLOY_PORT}:8080 \
                        --restart unless-stopped \
                        ${FULL_IMAGE}
                '''
            }
        }

        // ---------------------------------------------------------------
        // DEPLOY OPTION B (alternative): deploy the WAR straight to an
        // EXTERNAL, already-running Tomcat server (no Docker at deploy
        // time), using the Tomcat Manager text API. Use this if you have
        // a traditional standalone Tomcat / app server instead of
        // containerizing Tomcat itself. Requires:
        //   - Tomcat's tomcat-users.xml grants a user the "manager-script" role
        //   - A "tomcat-creds" Username/Password credential in Jenkins
        // Uncomment to use INSTEAD of the stage above.
        // ---------------------------------------------------------------
        /*
        stage('Deploy - Remote Tomcat Manager') {
            steps {
                withCredentials([usernamePassword(
                        credentialsId: 'tomcat-creds',
                        usernameVariable: 'TOMCAT_USER',
                        passwordVariable: 'TOMCAT_PASS')]) {
                    sh '''
                        curl -u $TOMCAT_USER:$TOMCAT_PASS \
                          -T target/ecommerce-app.war \
                          "http://<tomcat-host>:8080/manager/text/deploy?path=/ecommerce&update=true"
                    '''
                }
            }
        }
        */
    }

    post {
        success {
            echo "Build #${env.BUILD_NUMBER} succeeded. Deployed ${FULL_IMAGE} -> http://<host>:${DEPLOY_PORT}/"
        }
        failure {
            echo "Build #${env.BUILD_NUMBER} failed. Check console output above."
        }
        always {
            sh 'docker logout ${DOCKER_REGISTRY} || true'
            cleanWs()
        }
    }
}
