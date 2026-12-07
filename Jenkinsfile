pipeline {
    agent any

    tools {
        maven 'maven-3.9'
        jdk 'jdk-21'
        nodejs 'node-22'
    }

    environment {
        REGISTRY = 'registry.example.local'
        TAG = "${env.BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Compilation') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Tests') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Packaging') {
            parallel {
                stage('Backend') {
                    steps {
                        sh 'mvn -B package -DskipTests'
                    }
                }
                stage('Frontend') {
                    steps {
                        dir('frontend') {
                            sh 'npm ci && npm run build'
                        }
                    }
                }
            }
        }

        stage('Images Docker') {
            steps {
                sh 'docker compose build'
            }
        }

        stage('Publication') {
            when { branch 'main' }
            steps {
                withCredentials([usernamePassword(credentialsId: 'registry', usernameVariable: 'USER', passwordVariable: 'PASSWORD')]) {
                    sh '''
                        echo "$PASSWORD" | docker login $REGISTRY -u "$USER" --password-stdin
                        for s in config-service discovery-service gateway-service beneficiary-service transfer-service chat-bot-service frontend; do
                            docker tag examen-sd-enset-$s $REGISTRY/$s:$TAG
                            docker push $REGISTRY/$s:$TAG
                        done
                    '''
                }
            }
        }

        stage('Déploiement') {
            when { branch 'main' }
            steps {
                sh 'docker compose up -d'
            }
        }
    }
}
