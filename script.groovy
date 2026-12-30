
pipeline {
    agent any

    stages {

        stage('Clone') {
            steps {
                echo 'Repository fetched by Jenkins'
                sh 'ls -la'
            }
        }

        stage('Install Dependencies') {
            steps {
                sh '''
                    cd /var/lib/jenkins/workspace/repo-to-deploy/
                    python3 -m venv venv
                    ./venv/bin/pip install -r requirements.txt
                '''
            }
        }

        stage('Test') {
            steps {
                sh '''
                    ./venv/bin/python --version
                    ./venv/bin/pip list
                '''
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    nohup ./venv/bin/python -u app.py \
                    > app.log 2>&1 < /dev/null &
 
                '''
            }
        }
    }

    post {
        success {
            echo 'CI/CD Pipeline Successful!'
        }

        failure {
            echo 'CI/CD Pipeline Failed!'
        }
    }
}
