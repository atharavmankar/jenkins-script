
pipeline {
    agent any

    stages {

        stage('Clone') {
            steps {
                echo 'Repository cloned successfully'
                sh 'pwd'
                sh 'ls -la'
            }
        }

        stage('Create Virtual Environment') {
            steps {
                sh '''
                    python3 -m venv venv
                '''
            }
        }

        stage('Install Dependencies') {
            steps {
                sh '''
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
                    nohup ./venv/bin/python -u app.py > app.log 2>&1 < /dev/null &
                    echo $! > app.pid
                    sleep 2

                    if kill -0 $(cat app.pid); then
                        echo "Application running successfully"
                    else
                        echo "Application failed"
                        cat app.log
                        exit 1
                    fi
                '''
            }
        }
    }

    post {
        success {
            echo 'Deployment Successful!'
        }

        failure {
            echo 'Deployment Failed!'
        }
    }
}
