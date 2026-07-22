pipeline {
    agent any

    tools {
        jdk 'jdk-17'
        maven 'maven-3.9'
    }

    parameters {
        choice(
            name: 'SUITE_NAME',
            choices: ['api-smoke', 'api-crud', 'api-contract', 'api-negative', 'api-regression', 'api-regression-parallel'],
            description: 'Maven profile to execute'
        )
        choice(
            name: 'TARGET_ENVIRONMENT',
            choices: ['local', 'qa', 'stage', 'mock'],
            description: 'Target test environment'
        )
    }

    environment {
        SLOWEST_TEST_LIMIT = '5'
        SLOW_API_REQUEST_LIMIT = '10'
        ENDPOINT_TIMING_LIMIT = '10'
        SLOW_TEST_THRESHOLD_SECONDS = '10'
        SUITE_DURATION_THRESHOLD_SECONDS = '120'
        FAIL_ON_SLOW_TESTS = 'false'
        FAIL_ON_SLOW_SUITE = 'false'

        // Persist the Maven local repository outside the (potentially ephemeral)
        // workspace so dependencies — including Gatling, AspectJ, and Lombok —
        // are cached across builds on the same agent rather than re-downloaded
        // from scratch every run. Uses the agent's home directory, which
        // survives workspace cleanup and works regardless of agent type
        // (persistent VM agent, Docker agent, or Kubernetes pod agent with a
        // mounted persistent volume at this path).
        MAVEN_OPTS = "-Dmaven.repo.local=${JENKINS_HOME ?: env.HOME}/.m2-cache/repository"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Run API Tests') {
            steps {
                withCredentials([
                    string(credentialsId: 'api-base-uri', variable: 'API_BASE_URI'),
                    string(credentialsId: 'api-auth-username', variable: 'API_AUTH_USERNAME'),
                    string(credentialsId: 'api-auth-password', variable: 'API_AUTH_PASSWORD')
                ]) {
                    sh '''
                        mvn clean test -P${SUITE_NAME} -Denv=${TARGET_ENVIRONMENT}
                    '''
                }
            }
        }

        stage('Generate Summary') {
            steps {
                sh '''
                    python3 .github/scripts/surefire_summary.py ${SUITE_NAME} ${TARGET_ENVIRONMENT}
                '''
            }
        }

        stage('Generate Allure Report') {
            steps {
                sh 'mvn allure:report'
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t api-automation-tests .'
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: '''
                target/surefire-reports/**,
                target/api-timing/**,
                target/api-failures/**,
                target/allure-results/**,
                target/site/allure-maven-plugin/**,
                target/extent-reports/**,
                github-step-summary.md
            ''', allowEmptyArchive: true

            junit 'target/surefire-reports/*.xml'
        }
    }
}