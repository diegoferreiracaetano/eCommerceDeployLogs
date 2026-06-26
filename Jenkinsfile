pipeline {
    agent any

    tools {
        jdk 'jdk21'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Test and Coverage') {
            steps {
                sh './gradlew clean test jacocoTestReport jacocoTestCoverageVerification'
            }
            post {
                always {
                    junit 'build/test-results/test/*.xml'
                    jacoco execPattern: 'build/jacoco/test.exec',
                            classPattern: 'build/classes/java/main',
                            sourcePattern: 'src/main/java'
                }
            }
        }

        stage('Build') {
            steps {
                sh './gradlew bootJar'
            }
        }

        stage('Docker Image') {
            steps {
                sh 'docker build -t ecommerce-application:${BUILD_NUMBER} .'
            }
        }
    }
}
