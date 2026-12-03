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
            defaultValue: true,
            description: 'Deploy a successful main-branch image to staging and production.'
        )
        string(
            name: 'CONTROL_HOST',
            defaultValue: '16.171.142.167',
            description: 'Public IPv4 address or DNS name of the Amazon Linux Ansible control node.'
        )
        string(
            name: 'STAGING_PRIVATE_HOST',
            defaultValue: '172.31.0.178',
            description: 'Private IPv4 address of the staging managed node.'
        )
        string(
            name: 'PRODUCTION_PRIVATE_HOST',
            defaultValue: '172.31.14.83',
            description: 'Private IPv4 address of the production managed node.'
        )
        string(
            name: 'STAGING_PUBLIC_HOST',
            defaultValue: '16.16.167.185',
            description: 'Public IPv4 address used by Jenkins to verify staging.'
        )
        string(
            name: 'PRODUCTION_PUBLIC_HOST',
            defaultValue: '16.192.215.177',
            description: 'Public IPv4 address used by Jenkins to verify production.'
        )
        string(
            name: 'EC2_USER',
            defaultValue: 'ec2-user',
            description: 'SSH user for Amazon Linux 2023.'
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

                    env.RELEASE_VERSION =
                        "1.0.${env.BUILD_NUMBER}-${env.SHORT_COMMIT}"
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
                sh './mvnw -B -ntp clean verify'
            }

            post {
                always {
                    junit(
                        allowEmptyResults: true,
                        testResults: 'target/surefire-reports/*.xml,target/failsafe-reports/*.xml'
                    )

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
                    docker rm -f "${SMOKE_CONTAINER}" \
                      >/dev/null 2>&1 || true

                    docker run \
                      --detach \
                      --name "${SMOKE_CONTAINER}" \
                      "${APP_NAME}:${RELEASE_VERSION}"

                    healthy=false

                    for attempt in $(seq 1 30); do
                      health_status=$(docker inspect \
                        --format='{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' \
                        "${SMOKE_CONTAINER}")

                      echo "Smoke-test container status: ${health_status}"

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
                    sh '''
                        docker logs "${SMOKE_CONTAINER}" \
                          > smoke-test.log 2>&1 || true

                        docker rm -f "${SMOKE_CONTAINER}" \
                          >/dev/null 2>&1 || true
                    '''

                    archiveArtifacts(
                        allowEmptyArchive: true,
                        artifacts: 'smoke-test.log'
                    )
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
                          | docker login \
                              --username "${DOCKERHUB_USER}" \
                              --password-stdin

                        docker tag \
                          "${APP_NAME}:${RELEASE_VERSION}" \
                          "${APP_IMAGE}"

                        docker push "${APP_IMAGE}"

                        printf '%s' "${APP_IMAGE}" \
                          > released-image.txt

                        docker logout
                    '''

                    script {
                        env.APP_IMAGE =
                            readFile('released-image.txt').trim()
                    }
                }

                archiveArtifacts(
                    artifacts: 'released-image.txt'
                )
            }
        }

        stage('Validate deployment inputs') {
            when {
                allOf {
                    branch 'main'
                    expression {
                        params.DEPLOY_TO_AWS
                    }
                }
            }

            steps {
                script {
                    if (!params.CONTROL_HOST?.trim()
                            || !params.STAGING_PRIVATE_HOST?.trim()
                            || !params.PRODUCTION_PRIVATE_HOST?.trim()
                            || !params.STAGING_PUBLIC_HOST?.trim()
                            || !params.PRODUCTION_PUBLIC_HOST?.trim()
                            || !params.EC2_USER?.trim()) {
                        error(
                            'Control, managed-node, verification and EC2 user parameters are required.'
                        )
                    }
                }

                sh '''
                    ansible-playbook \
                      --syntax-check \
                      ansible/deploy.yaml
                '''
            }
        }

        stage('Prepare Ansible control node') {
            when {
                allOf {
                    branch 'main'
                    expression {
                        params.DEPLOY_TO_AWS
                    }
                }
            }

            steps {
                withCredentials([
                    file(
                        credentialsId: 'aws-control-known-hosts',
                        variable: 'AWS_CONTROL_KNOWN_HOSTS'
                    ),
                    file(
                        credentialsId: 'aws-managed-known-hosts',
                        variable: 'AWS_MANAGED_KNOWN_HOSTS'
                    )
                ]) {
                    sshagent(
                        credentials: ['aws-ec2-ssh-key']
                    ) {
                        sh '''
                            set -e

                            rm -rf \
                              deployment-bundle \
                              deployment-bundle.tgz

                            mkdir -p deployment-bundle

                            cp -R \
                              ansible \
                              deploy \
                              monitoring \
                              deployment-bundle/

                            cat > deployment-bundle/ansible/inventory.ini <<EOF
[staging]
staging-node ansible_host=${STAGING_PRIVATE_HOST} ansible_user=${EC2_USER}

[production]
production-node ansible_host=${PRODUCTION_PRIVATE_HOST} ansible_user=${EC2_USER}

[webservers:children]
staging
production
EOF

                            tar -czf \
                              deployment-bundle.tgz \
                              deployment-bundle

                            install -d \
                              -m 700 \
                              "${HOME}/.ssh"

                            install \
                              -m 600 \
                              "${AWS_CONTROL_KNOWN_HOSTS}" \
                              "${HOME}/.ssh/known_hosts"

                            ssh \
                              -A \
                              -o BatchMode=yes \
                              "${EC2_USER}@${CONTROL_HOST}" \
                              'bash -se' <<'EOF'
set -e

sudo dnf install -y \
  python3.13 \
  python3.13-pip \
  tar

if [ ! -x "${HOME}/ansible-venv/bin/python" ] \
    || ! "${HOME}/ansible-venv/bin/python" -c \
      'import sys; raise SystemExit(0 if sys.version_info >= (3, 13) else 1)'
then
  echo "Creating Python 3.13 Ansible environment"
  rm -rf "${HOME}/ansible-venv"
  python3.13 -m venv "${HOME}/ansible-venv"
fi

"${HOME}/ansible-venv/bin/pip" \
  install \
  --upgrade \
  pip

"${HOME}/ansible-venv/bin/pip" \
  install \
  --upgrade \
  ansible-core==2.22.1

"${HOME}/ansible-venv/bin/python" --version
"${HOME}/ansible-venv/bin/ansible" --version

mkdir -p "${HOME}/dat6005-deployment"
EOF

                            scp \
                              -o BatchMode=yes \
                              deployment-bundle.tgz \
                              "${EC2_USER}@${CONTROL_HOST}:~/deployment-bundle.tgz"

                            remote_known_hosts="/home/${EC2_USER}/managed-known-hosts.${BUILD_NUMBER}"

                            scp \
                              -o BatchMode=yes \
                              "${AWS_MANAGED_KNOWN_HOSTS}" \
                              "${EC2_USER}@${CONTROL_HOST}:${remote_known_hosts}"

                            ssh \
                              -o BatchMode=yes \
                              "${EC2_USER}@${CONTROL_HOST}" \
                              "rm -rf /home/${EC2_USER}/managed-known-hosts && mv ${remote_known_hosts} /home/${EC2_USER}/managed-known-hosts && chmod 600 /home/${EC2_USER}/managed-known-hosts"

                            ssh \
                              -A \
                              -o BatchMode=yes \
                              "${EC2_USER}@${CONTROL_HOST}" \
                              'bash -se' <<'EOF'
set -e

rm -rf "${HOME}/dat6005-deployment"

mkdir -p \
  "${HOME}/dat6005-deployment" \
  "${HOME}/.ssh"

tar -xzf \
  "${HOME}/deployment-bundle.tgz" \
  -C "${HOME}/dat6005-deployment" \
  --strip-components=1

install \
  -m 600 \
  "${HOME}/managed-known-hosts" \
  "${HOME}/.ssh/known_hosts"

cd "${HOME}/dat6005-deployment"

export ANSIBLE_CONFIG="${HOME}/dat6005-deployment/ansible/ansible.cfg"

"${HOME}/ansible-venv/bin/ansible" --version

"${HOME}/ansible-venv/bin/ansible-playbook" \
  --syntax-check \
  -i ansible/inventory.ini \
  ansible/deploy.yaml

"${HOME}/ansible-venv/bin/ansible" \
  -i ansible/inventory.ini \
  webservers \
  -m ping
EOF
                        '''
                    }
                }
            }
        }

        stage('Deploy staging') {
            when {
                allOf {
                    branch 'main'
                    expression {
                        params.DEPLOY_TO_AWS
                    }
                }
            }

            steps {
                withCredentials([
                    string(
                        credentialsId: 'grafana-admin-password',
                        variable: 'GRAFANA_ADMIN_PASSWORD'
                    ),
                    file(
                        credentialsId: 'aws-control-known-hosts',
                        variable: 'AWS_CONTROL_KNOWN_HOSTS'
                    )
                ]) {
                    sshagent(
                        credentials: ['aws-ec2-ssh-key']
                    ) {
                        sh '''
                            set -e

                            install -d \
                              -m 700 \
                              "${HOME}/.ssh"

                            install \
                              -m 600 \
                              "${AWS_CONTROL_KNOWN_HOSTS}" \
                              "${HOME}/.ssh/known_hosts"

                            printf '%s' "${GRAFANA_ADMIN_PASSWORD}" \
                              | ssh \
                                  -A \
                                  -o BatchMode=yes \
                                  "${EC2_USER}@${CONTROL_HOST}" \
                                  'umask 077; cat > "${HOME}/dat6005-deployment/.grafana-password"'

                            ssh \
                              -A \
                              -o BatchMode=yes \
                              "${EC2_USER}@${CONTROL_HOST}" \
                              "APP_IMAGE='${APP_IMAGE}' bash -se" <<'EOF'
set -e

cd "${HOME}/dat6005-deployment"

export ANSIBLE_CONFIG="${HOME}/dat6005-deployment/ansible/ansible.cfg"
export GRAFANA_ADMIN_PASSWORD="$(cat .grafana-password)"

trap 'rm -f .grafana-password' EXIT

"${HOME}/ansible-venv/bin/ansible-playbook" \
  -i ansible/inventory.ini \
  ansible/deploy.yaml \
  --limit staging \
  -e "app_image=${APP_IMAGE}"
EOF

                            curl \
                              --fail \
                              --silent \
                              "http://${STAGING_PUBLIC_HOST}:8080/q/health/ready" \
                              > staging-health.json
                        '''
                    }
                }

                archiveArtifacts(
                    artifacts: 'staging-health.json'
                )
            }
        }

        stage('Approve production') {
            when {
                allOf {
                    branch 'main'
                    expression {
                        params.DEPLOY_TO_AWS
                    }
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
                    expression {
                        params.DEPLOY_TO_AWS
                    }
                }
            }

            steps {
                withCredentials([
                    string(
                        credentialsId: 'grafana-admin-password',
                        variable: 'GRAFANA_ADMIN_PASSWORD'
                    ),
                    file(
                        credentialsId: 'aws-control-known-hosts',
                        variable: 'AWS_CONTROL_KNOWN_HOSTS'
                    )
                ]) {
                    sshagent(
                        credentials: ['aws-ec2-ssh-key']
                    ) {
                        sh '''
                            set -e

                            install -d \
                              -m 700 \
                              "${HOME}/.ssh"

                            install \
                              -m 600 \
                              "${AWS_CONTROL_KNOWN_HOSTS}" \
                              "${HOME}/.ssh/known_hosts"

                            printf '%s' "${GRAFANA_ADMIN_PASSWORD}" \
                              | ssh \
                                  -A \
                                  -o BatchMode=yes \
                                  "${EC2_USER}@${CONTROL_HOST}" \
                                  'umask 077; cat > "${HOME}/dat6005-deployment/.grafana-password"'

                            ssh \
                              -A \
                              -o BatchMode=yes \
                              "${EC2_USER}@${CONTROL_HOST}" \
                              "APP_IMAGE='${APP_IMAGE}' bash -se" <<'EOF'
set -e

cd "${HOME}/dat6005-deployment"

export ANSIBLE_CONFIG="${HOME}/dat6005-deployment/ansible/ansible.cfg"
export GRAFANA_ADMIN_PASSWORD="$(cat .grafana-password)"

trap 'rm -f .grafana-password' EXIT

"${HOME}/ansible-venv/bin/ansible-playbook" \
  -i ansible/inventory.ini \
  ansible/deploy.yaml \
  --limit production \
  -e "app_image=${APP_IMAGE}"
EOF

                            curl \
                              --fail \
                              --silent \
                              "http://${PRODUCTION_PUBLIC_HOST}:8080/q/health/ready" \
                              > production-health.json
                        '''
                    }
                }

                archiveArtifacts(
                    artifacts: 'production-health.json'
                )
            }
        }
    }

    post {
        always {
            sh '''
                docker rm -f "${SMOKE_CONTAINER}" \
                  >/dev/null 2>&1 || true
            '''

            cleanWs(
                deleteDirs: true,
                disableDeferredWipeout: true,
                notFailBuild: true
            )
        }
    }
}
