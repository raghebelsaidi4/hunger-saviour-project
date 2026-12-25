pipeline {
    agent any

    triggers { pollSCM('H/5 * * * *') }

    stages {
        stage('Test') {
            steps {
                script {
                    def services = ['registry-service', 'api-gateway', 'user-service',
                                    'restaurant-service', 'order-service', 'payment-service']
                    for (service in services) {
                        dir("hunger-saviour-portal-api/${service}") {
                            sh 'bash mvnw -B test'
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
        }
    }
}