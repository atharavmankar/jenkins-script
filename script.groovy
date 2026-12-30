
pipeline {
    agent any

    stages {

        stage('Clone') {
            steps {
                echo 'Repository fetched by Jenkins'
                ls -la
            }
        }

        stage('Install Dependencies') {
            steps {
                
                    cd /var/lib/jenkins/workspace/repo-to-deploy/
                    python3 -m venv venv
                    ./venv/bin/pip install -r requirements.txt
                
            }
        }

        stage('Test') {
            steps {
                
                    cd /var/lib/jenkins/workspace/repo-to-deploy/
                    ./venv/bin/python --version
                    ./venv/bin/pip list
                
            }
        }

        stage('Deploy') {
            steps {
                
                    nohup ./venv/bin/python -u app.py \
                    > app.log 2>&1 < /dev/null &
 
               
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
