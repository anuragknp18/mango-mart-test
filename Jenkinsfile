
pipeline {
    agent any

    tools {
        maven 'Maven3'
        jdk 'JDK21'
    }

    stages {

        stage('Checkout') {
            steps {
                git branch: 'master',
                    url: 'https://github.com/anuragknp18/mango-mart-test.git'
            }
        }

        stage('Build') {
            steps {
                bat 'mvn clean compile'
            }
        }

        stage('Execute Test Cases') {
            steps {
                bat 'mvn test'
            }
        }
    }

    post {
        always {
            junit testResults: '**/target/surefire-reports/*.xml',
                  allowEmptyResults: true
        }

        success {
            echo 'Mango Mart Automation Execution Successful!'
        }

        failure {
            echo 'Mango Mart Automation Execution Failed!'
        }
    }
}
