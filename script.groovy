
pipeline {
    agent any

    stages {

        stage('Clone Repository') {
            steps {
                echo 'Cloning GitHub Repository'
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
                    ./venv/bin/pip install --upgrade pip
                    ./venv/bin/pip install -r requirements.txt
                    ./venv/bin/pip install gunicorn
                '''
            }
        }

        stage('Stop Previous Application') {
            steps {
                sh '''
                    if [ -f gunicorn.pid ]; then
                        OLD_PID=$(cat gunicorn.pid)

                        if kill -0 "$OLD_PID" 2>/dev/null; then
                            kill "$OLD_PID"
                        fi

                        rm -f gunicorn.pid
                    fi
                '''
            }
        }

        stage('Deploy Using Gunicorn') {
            steps {
                sh '''
                    ./venv/bin/gunicorn \
                        --daemon \
                        --workers 2 \
                        --bind 75.101.182.99:5000 \
                        --access-logfile app-access.log \
                        --error-logfile app-error.log \
                        --pid gunicorn.pid \
                        app:app

                    sleep 3

                    if [ -f gunicorn.pid ] && \
                       kill -0 "$(cat gunicorn.pid)" 2>/dev/null; then
                        echo "Gunicorn started successfully"
                    else
                        echo "Gunicorn failed to start"
                        cat app-error.log
                        exit 1
                    fi
                '''
            }
        }

    }

    post {
        success {
            echo 'Python Application Deployed Successfully!'
        }

        failure {
            echo 'Deployment Failed!'
        }
    }
}
