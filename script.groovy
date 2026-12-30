
pipeline {
    agent any

    stages {

        stage('Start Nginx') {
            steps {
                sh '''
                    sudo systemctl start nginx
                    sudo systemctl enable nginx
                    sudo systemctl is-active nginx
                '''
            }
        }

        stage('Check Repository') {
            steps {
                sh '''
                    echo "Checking GitHub repository files..."
                    ls -la "$WORKSPACE"
                '''
            }
        }

        stage('Move Files to Nginx Directory') {
            steps {
                sh '''
                    sudo cp -r "$WORKSPACE"/. /usr/share/nginx/html/

                    # Set ownership according to the server OS
                    if id nginx >/dev/null 2>&1; then
                        sudo chown -R nginx:nginx /usr/share/nginx/html/
                    else
                        sudo chown -R www-data:www-data /usr/share/nginx/html/
                    fi
                '''
            }
        }

        stage('Verify Deployment') {
            steps {
                sh '''
                    echo "Checking deployed files..."
                    ls -la /usr/share/nginx/html/

                    echo "Checking Nginx..."
                    sudo systemctl status nginx --no-pager

                    echo "Testing HTTP response..."
                    curl -I http://localhost
                '''
            }
        }
    }

    post {
        success {
            echo 'Nginx application deployed successfully!'
        }

        failure {
            echo 'Deployment failed! Check Jenkins console output.'
        }
    }
}
