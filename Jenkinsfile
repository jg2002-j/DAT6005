pipeline {
    agent any

    options {
        buildDiscarder(logRotator(numToKeepStr: '20'))
        disableConcurrentBuilds()
        timestamps()
        timeout(time: 45, unit: 'MINUTES')
    }

    parameters {
        booleanParam(
            name: 'DEPLOY_TO_AZURE',
            defaultValue: false,
            description: 'Deploy a successful main-branch image to staging and production.'
        )
        string(
            name: 'STAGING_HOST',
            defaultValue: '',
            description: 'Public IP or DNS name of the Azure staging VM.'
        )
        string(
            name: 'PRODUCTION_HOST',
            defaultValue: '',
            description: 'Public IP or DNS name of the Azure production VM.'
        )
        string(
            name: 'AZURE_VM_USER',
            defaultValue: 'azureuser',
            description: 'SSH user configured when the Azure VMs were created.'
        )
    }

    environment {
        ANSIBLE_CONFIG = 'ansible/ansible.cfg'
        APP_NAME = 'dat6005-study-planner'
        SMOKE_CONTAINER = 'dat6005-study-planner-smoke'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                script {
                    env.SHORT_COMMIT = sh(
                        script: 'git rev-parse --short=8 HEAD',
                        returnStdout: true
                    ).trim()
                    env.RELEASE_VERSION = "1.0.${env.BUILD_NUMBER}-${env.SHORT_COMMIT}"
                }
            }
        }

        stage('Set release version') {
            steps {
                sh '''
                    chmod +x mvnw
                    ./mvnw -B versions:set \
                      -DnewVersion="${RELEASE_VERSION}" \
                      -DgenerateBackupPoms=false
                '''
            }
        }

        stage('Build and test') {
            steps {
                sh './mvnw -B clean verify'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                    archiveArtifacts(
                        allowEmptyArchive: true,
                        artifacts: 'target/jacoco-report/**,target/openapi/**,target/*.jar,target/quarkus-app/quarkus-run.jar'
                    )
                }
            }
        }

        stage('Build image') {
            steps {
                sh '''
                    docker build \
                      --build-arg APP_VERSION="${RELEASE_VERSION}" \
                      --tag "${APP_NAME}:${RELEASE_VERSION}" \
                      .
                '''
            }
        }

        stage('Smoke test image') {
            steps {
                sh '''
                    docker rm -f "${SMOKE_CONTAINER}" >/dev/null 2>&1 || true
                    docker run --detach \
                      --name "${SMOKE_CONTAINER}" \
                      --publish 18080:8080 \
                      "${APP_NAME}:${RELEASE_VERSION}"

                    healthy=false
                    for attempt in $(seq 1 30); do
                      if curl --fail --silent \
                        http://localhost:18080/q/health/ready \
                        | grep --quiet '"status":"UP"'; then
                        healthy=true
                        break
                      fi
                      sleep 2
                    done

                    test "${healthy}" = true
                    curl --fail --silent http://localhost:18080/api/tasks
                    curl --fail --silent http://localhost:18080/q/openapi \
                      | grep --quiet '/api/tasks'
                    curl --fail --silent http://localhost:18080/q/swagger-ui/ \
                      | grep --quiet 'OpenAPI UI'
                '''
            }
            post {
                always {
                    sh 'docker logs "${SMOKE_CONTAINER}" > smoke-test.log 2>&1 || true'
                    sh 'docker rm -f "${SMOKE_CONTAINER}" >/dev/null 2>&1 || true'
                    archiveArtifacts allowEmptyArchive: true, artifacts: 'smoke-test.log'
                }
            }
        }

        stage('Publish release') {
            when {
                branch 'main'
            }
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USER',
                        passwordVariable: 'DOCKERHUB_TOKEN'
                    )
                ]) {
                    sh '''
                        export APP_IMAGE="${DOCKERHUB_USER}/${APP_NAME}:${RELEASE_VERSION}"
                        echo "${DOCKERHUB_TOKEN}" \
                          | docker login --username "${DOCKERHUB_USER}" --password-stdin
                        docker tag "${APP_NAME}:${RELEASE_VERSION}" "${APP_IMAGE}"
                        docker push "${APP_IMAGE}"
                        printf '%s' "${APP_IMAGE}" > released-image.txt
                        docker logout
                    '''
                    script {
                        env.APP_IMAGE = readFile('released-image.txt').trim()
                    }
                }
                archiveArtifacts artifacts: 'released-image.txt'
            }
        }

        stage('Validate deployment inputs') {
            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY_TO_AZURE }
                }
            }
            steps {
                script {
                    if (!params.STAGING_HOST?.trim()
                            || !params.PRODUCTION_HOST?.trim()
                            || !params.AZURE_VM_USER?.trim()) {
                        error('Azure host and user parameters are required for deployment.')
                    }
                }
                sh 'ansible-playbook --syntax-check ansible/deploy.yaml'
            }
        }

        stage('Deploy staging') {
            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY_TO_AZURE }
                }
            }
            steps {
                withCredentials([
                    string(
                        credentialsId: 'grafana-admin-password',
                        variable: 'GRAFANA_ADMIN_PASSWORD'
                    ),
                    file(
                        credentialsId: 'azure-known-hosts',
                        variable: 'AZURE_KNOWN_HOSTS'
                    )
                ]) {
                    sshagent(credentials: ['azure-vm-ssh-key']) {
                        sh '''
                            install -d -m 700 "${HOME}/.ssh"
                            install -m 600 "${AZURE_KNOWN_HOSTS}" "${HOME}/.ssh/known_hosts"
                            ansible-playbook \
                              -i "${STAGING_HOST}," \
                              ansible/deploy.yaml \
                              -e "ansible_user=${AZURE_VM_USER}" \
                              -e "app_image=${APP_IMAGE}"
                            curl --fail --silent \
                              "http://${STAGING_HOST}:8080/q/health/ready" \
                              > staging-health.json
                        '''
                    }
                }
                archiveArtifacts artifacts: 'staging-health.json'
            }
        }

        stage('Approve production') {
            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY_TO_AZURE }
                }
            }
            steps {
                input(
                    message: "Promote ${env.APP_IMAGE} to production?",
                    ok: 'Promote'
                )
            }
        }

        stage('Deploy production') {
            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY_TO_AZURE }
                }
            }
            steps {
                withCredentials([
                    string(
                        credentialsId: 'grafana-admin-password',
                        variable: 'GRAFANA_ADMIN_PASSWORD'
                    ),
                    file(
                        credentialsId: 'azure-known-hosts',
                        variable: 'AZURE_KNOWN_HOSTS'
                    )
                ]) {
                    sshagent(credentials: ['azure-vm-ssh-key']) {
                        sh '''
                            install -d -m 700 "${HOME}/.ssh"
                            install -m 600 "${AZURE_KNOWN_HOSTS}" "${HOME}/.ssh/known_hosts"
                            ansible-playbook \
                              -i "${PRODUCTION_HOST}," \
                              ansible/deploy.yaml \
                              -e "ansible_user=${AZURE_VM_USER}" \
                              -e "app_image=${APP_IMAGE}"
                            curl --fail --silent \
                              "http://${PRODUCTION_HOST}:8080/q/health/ready" \
                              > production-health.json
                        '''
                    }
                }
                archiveArtifacts artifacts: 'production-health.json'
            }
        }
    }

    post {
        always {
            sh 'docker rm -f "${SMOKE_CONTAINER}" >/dev/null 2>&1 || true'
            cleanWs(
                deleteDirs: true,
                disableDeferredWipeout: true,
                notFailBuild: true
            )
        }
    }
}
