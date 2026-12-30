
pipeline {
    agent any

    stages {

        stage('Start nginx') {
            steps {
                sh '''
                    sudo systemctl start nginx
                    sudo systemctl enable nginx
                    sudo systemctl status nginx
                '''
            }
        }

         stage('Clone the Repository') {
            steps {
                sh '''
                    git clone https://github.com/atharavmankar/jenkins-script.git
                    cd /var/lib/jenkins/workspace/jenkins-script
                    
                '''
            }
        }


        stage('Move file to /var/www/html') {
            steps {
                sh '''
                    sudo cp -r * /usr/share/nginx/html/
                    sudo chown -R nginx:nginx /usr/share/nginx/html/

                '''
            }
        }

        stage('Setup Successful Deployment') {
            steps {
                echo 'Deployment completed successfully!'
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
