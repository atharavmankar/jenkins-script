pipeline{
    agent any

    stages{
        stage('Pull'){
            steps{
                git branch: 'main', 
                credentialsId: '923ff7bd-7b77-46a2-8cb2-87aa677b5d8d', 
                url: 'https://github.com/atharavmankar/nodejs-project.git'
                echo 'Pulling'
            }
        }
        stage('Test'){
            steps{
                echo 'Testing...'
            }
        }
        stage('Deploy'){
            steps{
                echo 'Deploying...'
            }
        }
    }
}