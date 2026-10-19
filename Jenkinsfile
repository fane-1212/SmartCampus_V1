pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
        timestamps()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                bat 'git rev-parse HEAD'
            }
        }

        stage('Build') {
            steps {
                bat 'mvn -B -DskipTests package'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn -B test'
            }
        }
    }
}