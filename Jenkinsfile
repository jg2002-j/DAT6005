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
            name: 'DEPLOY_TO_AWS',
            defaultValue: false,
            description: 'Deploy a successful main-branch image to staging and production.'
        )
        string(
            name: 'STAGING_HOST',
            defaultValue: '',
            description: 'Public IPv4 address or DNS name of the AWS EC2 staging instance.'
        )
        string(
            name: 'PRODUCTION_HOST',
            defaultValue: '',
            description: 'Public IPv4 address or DNS name of the AWS EC2 production instance.'
        )
        string(
            name: 'EC2_USER',
            defaultValue: 'ubuntu',
            description: 'SSH user for the selected Ubuntu EC2 AMI.'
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
                    docker buildx version
                    docker buildx inspect --bootstrap
                    docker buildx build \
                      --load \
                      --progress=plain \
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
                      "${APP_NAME}:${RELEASE_VERSION}"

                    healthy=false
                    for attempt in $(seq 1 30); do
                      health_status=$(docker inspect \
                        --format='{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' \
                        "${SMOKE_CONTAINER}")

                      if [ "${health_status}" = "healthy" ]; then
                        healthy=true
                        break
                      fi

                      if [ "${health_status}" = "exited" ] \
                          || [ "${health_status}" = "dead" ]; then
                        docker logs "${SMOKE_CONTAINER}"
                        exit 1
                      fi

                      sleep 2
                    done

                    test "${healthy}" = true
                    docker exec "${SMOKE_CONTAINER}" \
                      wget --quiet --output-document=- \
                      http://localhost:8080/q/health/ready \
                      | grep --quiet '"status"'
                    docker exec "${SMOKE_CONTAINER}" \
                      wget --quiet --output-document=- \
                      http://localhost:8080/api/tasks
                    docker exec "${SMOKE_CONTAINER}" \
                      wget --quiet --output-document=- \
                      http://localhost:8080/q/openapi \
                      | grep --quiet '/api/tasks'
                    docker exec "${SMOKE_CONTAINER}" \
                      wget --quiet --output-document=- \
                      http://localhost:8080/q/swagger-ui/ \
                      | grep --quiet 'OpenAPI UI'
                    docker exec "${SMOKE_CONTAINER}" \
                      wget --quiet --output-document=- \
                      http://localhost:8080/q/metrics \
                      | grep --quiet '^study_tasks_current'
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
                    expression { params.DEPLOY_TO_AWS }
                }
            }
            steps {
                script {
                    if (!params.STAGING_HOST?.trim()
                            || !params.PRODUCTION_HOST?.trim()
                            || !params.EC2_USER?.trim()) {
                        error('AWS EC2 host and user parameters are required for deployment.')
                    }
                }
                sh 'ansible-playbook --syntax-check ansible/deploy.yaml'
            }
        }

        stage('Deploy staging') {
            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY_TO_AWS }
                }
            }
            steps {
                withCredentials([
                    string(
                        credentialsId: 'grafana-admin-password',
                        variable: 'GRAFANA_ADMIN_PASSWORD'
                    ),
                    file(
                        credentialsId: 'aws-known-hosts',
                        variable: 'AWS_KNOWN_HOSTS'
                    )
                ]) {
                    sshagent(credentials: ['aws-ec2-ssh-key']) {
                        sh '''
                            install -d -m 700 "${HOME}/.ssh"
                            install -m 600 "${AWS_KNOWN_HOSTS}" "${HOME}/.ssh/known_hosts"
                            ansible \
                              -i "${STAGING_HOST}," \
                              all \
                              -m ping \
                              -e "ansible_user=${EC2_USER}"
                            ansible-playbook \
                              -i "${STAGING_HOST}," \
                              ansible/deploy.yaml \
                              -e "ansible_user=${EC2_USER}" \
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
                    expression { params.DEPLOY_TO_AWS }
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
                    expression { params.DEPLOY_TO_AWS }
                }
            }
            steps {
                withCredentials([
                    string(
                        credentialsId: 'grafana-admin-password',
                        variable: 'GRAFANA_ADMIN_PASSWORD'
                    ),
                    file(
                        credentialsId: 'aws-known-hosts',
                        variable: 'AWS_KNOWN_HOSTS'
                    )
                ]) {
                    sshagent(credentials: ['aws-ec2-ssh-key']) {
                        sh '''
                            install -d -m 700 "${HOME}/.ssh"
                            install -m 600 "${AWS_KNOWN_HOSTS}" "${HOME}/.ssh/known_hosts"
                            ansible \
                              -i "${PRODUCTION_HOST}," \
                              all \
                              -m ping \
                              -e "ansible_user=${EC2_USER}"
                            ansible-playbook \
                              -i "${PRODUCTION_HOST}," \
                              ansible/deploy.yaml \
                              -e "ansible_user=${EC2_USER}" \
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
