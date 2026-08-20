pipeline {
    agent any

    tools {
        maven 'mymaven'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
    }

    environment {
        APP_NAME = 'devops-demo'
        APP_VERSION = '1.0.0'
        WAR_FILE = 'target/devops-demo.war'

        // Change these to your environment.
        NEXUS_URL = 'http://YOUR-NEXUS-IP:8081'
        TOMCAT_URL = 'http://YOUR-TOMCAT-IP:8080'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Unit Test') {
            steps {
                sh 'mvn -B clean test package'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('YOUR-SONAR-CONFIG-NAME') {
                    sh '''
                        mvn -B verify sonar:sonar                           -Dsonar.projectKey=${APP_NAME}
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Publish to Nexus') {
            steps {
                // Create a Jenkins username/password credential named nexus-creds.
                // Maven uses these values to authenticate to Nexus.
                withCredentials([usernamePassword(
                    credentialsId: 'nexus-creds',
                    usernameVariable: 'NEXUS_USER',
                    passwordVariable: 'NEXUS_PASS'
                )]) {
                    sh '''
                        mkdir -p ~/.m2
                        cat > ~/.m2/settings.xml <<EOF
<settings>
  <servers>
    <server>
      <id>nexus-releases</id>
      <username>${NEXUS_USER}</username>
      <password>${NEXUS_PASS}</password>
    </server>
  </servers>
</settings>
EOF
                        mvn -B deploy -DskipTests
                    '''
                }
            }
        }

        stage('Deploy to Tomcat') {
            steps {
                // Create Jenkins username/password credential named tomcat-creds.
                withCredentials([usernamePassword(
                    credentialsId: 'tomcat-creds',
                    usernameVariable: 'TOMCAT_USER',
                    passwordVariable: 'TOMCAT_PASS'
                )]) {
                    sh '''
                        curl --fail --upload-file "${WAR_FILE}"                           "http://${TOMCAT_USER}:${TOMCAT_PASS}@${TOMCAT_URL#http://}/manager/text/deploy?path=/${APP_NAME}&update=true"
                    '''
                }
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    curl --fail --retry 10 --retry-delay 3                       "${TOMCAT_URL}/${APP_NAME}/health"
                '''
            }
        }
    }

    post {
        success {
            echo 'CI/CD completed successfully.'
        }
        failure {
            echo 'Pipeline failed. Check the failed stage and console log.'
        }
        always {
            archiveArtifacts artifacts: 'target/*.war', fingerprint: true
        }
    }
}
