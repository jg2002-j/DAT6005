# DAT6005 WRIT1 Personal-Computer Implementation and Evidence Plan

## Outcome

Build and document a small **Study Planner API** through a complete DevOps lifecycle:

`Plan -> Code -> Build -> Test -> Release -> Deploy -> Operate -> Monitor`

The implementation will use:

- Windows 11 VM as the host
- VS Code as the editor
- GitHub for source control and webhook events
- Jenkins for all CI/CD automation
- Maven, Java 21 and Quarkus for the application
- Docker Desktop for containers
- Docker Hub for released images
- Ansible on an Amazon Linux 2023 EC2 control node
- Three Amazon Linux 2023 EC2 instances following Workshop 9
- Prometheus and Grafana for monitoring

There will be **no GitHub Actions workflow** and no separate Ubuntu installation on the Windows VM.

## Why this route fits the first-class criteria

The marking rubric allocates 60% to the lifecycle implementation. This design produces an evidence-backed, automated path from a Git commit to monitored staging and production environments:

1. A GitHub push triggers Jenkins through a webhook.
2. Jenkins checks out the exact commit.
3. Maven compiles the application.
4. JUnit unit and integration tests run automatically.
5. JaCoCo produces a coverage report.
6. Jenkins packages a versioned Java artefact.
7. Jenkins builds and smoke-tests a Docker image.
8. Jenkins pushes a versioned image to Docker Hub.
9. Ansible deploys the image to an AWS EC2 staging instance.
10. Jenkins verifies staging health.
11. A manual approval controls production promotion.
12. Ansible deploys the **same image tag** to production.
13. Prometheus scrapes application metrics.
14. Grafana displays operational evidence.

This provides stronger evidence than isolated screenshots of Git, Docker or Jenkins.

## Target architecture

```text
Developer / VS Code
        |
        | git push
        v
GitHub repository
        |
        | webhook through ngrok
        v
Jenkins container on Docker Desktop
        |
        +--> Maven build, tests and coverage
        +--> Docker image build and smoke test
        +--> Docker Hub versioned image
        |
        +--> SSH --> AWS EC2 Ansible control node
                          |
                          +--> private IP --> staging
                          |                    +--> application
                          |                    +--> Prometheus
                          |                    +--> Grafana
                          |
                          +--> approval --> production
                                               +--> application
                                               +--> Prometheus
                                               +--> Grafana
```

## Existing Windows VM readiness

Already available:

- Windows 11 Enterprise
- 4 logical processors
- 16 GB RAM
- approximately 54 GB free disk space
- Git 2.46
- Java 21
- Python 3.12
- Docker Desktop and Docker Compose
- VS Code
- OpenSSH and curl
- GitHub CLI
- GitHub account with repository/webhook access
- Docker Hub account
- personal AWS account with USD 100 student credit and EC2 access

Still required:

- Maven Wrapper in the project, avoiding a global Maven dependency
- Jenkins container
- custom Jenkins image containing Docker CLI and Ansible
- ngrok
- jq, optional but useful
- three Amazon Linux 2023 EC2 instances

## Confirmed personal-computer values

| Item | Value |
|---|---|
| Windows user | `Admin123` |
| Student ID | `ST20313779` |
| Project directory | `C:\Users\Admin123\Downloads\DAT6005` |
| GitHub repository | `https://github.com/jg2002-j/DAT6005` |
| GitHub username | `jg2002-j` |
| Git commit email | `jai.2002.gandhi@gmail.com` |
| Docker Hub username | `jg2002` |
| Local application image | `jg2002/dat6005-study-planner:local` |
| Jenkins URL | `http://localhost:8081` |
| Application URL | `http://localhost:8080` |
| Swagger UI | `http://localhost:8080/q/swagger-ui/` |
| Prometheus | `http://localhost:9090` |
| Grafana | `http://localhost:3001` because port 3000 is already occupied |
| WRIT1 deadline | Friday 18 December 2026 at 4:00 pm |
| Submission filename | `ST20313779 DAT6005 WRIT1.pdf` |

## Evidence capture standard

Create one evidence directory outside the Git repository:

```powershell
New-Item `
  -ItemType Directory `
  -Force `
  C:\Users\Admin123\Documents\DAT6005-evidence
```

For every screenshot:

1. capture the smallest area that proves the claim;
2. include the command or page heading and its result;
3. use the filename specified in each phase;
4. redact tokens, passwords, private keys, account IDs and public IPs;
5. never show `.env`, Jenkins secret values, ngrok tokens or `.pem` contents;
6. add a numbered caption in the report explaining what the evidence proves;
7. retain original screenshots outside the report in case the marker asks for them.

Use Windows Snipping Tool:

```powershell
Start-Process snippingtool
```

## Phase 1 — Prepare Windows

### 1. Start Docker Desktop

In PowerShell:

```powershell
Start-Process "$env:LOCALAPPDATA\Programs\DockerDesktop\Docker Desktop.exe"
```

Wait until Docker reports that its engine is running:

```powershell
docker version
docker info
docker compose version
```

Capture a screenshot showing successful client/server output without personal paths or account details.

### 2. Configure Git

Use the email associated with the GitHub account:

```powershell
git config --global user.email "jai.2002.gandhi@gmail.com"
git config --global user.name "jg2002-j"
```

Confirm without including the values in the report:

```powershell
git config --global --get user.name
git config --global --get user.email
```

### 3. Install ngrok

Use the current ngrok Windows installer from:

```text
https://ngrok.com/download
```

Check it:

```powershell
ngrok version
```

Do not include the ngrok authentication token in screenshots or source control.

### 4. Install useful VS Code extensions

Install:

- Extension Pack for Java
- Maven for Java
- Quarkus Tools
- Container Tools
- Jenkins Pipeline Linter Connector, optional
- YAML
- GitLens, optional

Record extension names, not account information, in the report.

### Phase 1 evidence to capture

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `01-development-tool-versions.png` | `git --version`, `java -version`, `docker version` and `docker compose version` | Proves the development/build environment |
| `02-docker-engine-running.png` | Successful `docker info` server section | Proves the container runtime is operational |
| `03-vscode-extensions.png` | Installed Java, Quarkus, Container Tools and YAML extensions | Supports the Code/tool-selection discussion |

Do not show the Git email screenshot; the GitHub commit history later provides stronger evidence.

## Phase 2 — Build and run the application

The project is already located at:

```text
C:\Users\Admin123\Downloads\DAT6005
```

Open PowerShell:

```powershell
cd C:\Users\Admin123\Downloads\DAT6005
code .
```

Run the Maven Wrapper:

```powershell
.\mvnw.cmd clean verify
```

Expected evidence:

- successful compilation;
- unit and integration tests;
- Quarkus fast-JAR under `target\quarkus-app`;
- JaCoCo report under `target\jacoco-report`;
- generated OpenAPI documents under `target\openapi`;
- no test failures.

Run the application:

```powershell
.\mvnw.cmd quarkus:dev
```

In a second PowerShell window:

```powershell
curl.exe http://localhost:8080/q/health/ready
curl.exe http://localhost:8080/api/tasks
```

Open the interactive Swagger UI: http://localhost:8080/q/swagger-ui/

The generated OpenAPI document is available from: http://localhost:8080/q/openapi

Create a task:

```powershell
curl.exe -X POST http://localhost:8080/api/tasks `
  -H "Content-Type: application/json" `
  -d '{\"title\":\"Write lifecycle section\",\"module\":\"DAT6005\",\"dueDate\":\"2027-01-31\"}'
```

Stop the application with `Ctrl+C`.

### Phase 2 evidence to capture

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `04-maven-build-success.png` | End of `.\mvnw.cmd -B -ntp clean verify`, including six unit tests, three integration tests, coverage gate and `BUILD SUCCESS` | Build and Test evidence |
| `05-jacoco-coverage.png` | `target\jacoco-report\index.html`, showing total line coverage | Quantifies automated test coverage |
| `06-quarkus-fast-jar.png` | VS Code Explorer showing `target\quarkus-app` and `target\openapi` | Build artefact and generated API evidence |
| `07-swagger-ui.png` | Swagger UI showing the Study Tasks operations | Case-study functionality and API documentation |
| `08-swagger-execute.png` | A successful Swagger UI `POST /api/tasks` response with `201` | Functional evidence |
| `09-quarkus-readiness.png` | Browser or terminal response from `/q/health/ready` | Operate/readiness evidence |

Do not include the whole `target` directory in Git.

## Phase 3 — Test the container and monitoring locally

Create the local environment file:

```powershell
cd C:\Users\Admin123\Downloads\DAT6005
Copy-Item .env.example .env -Force
notepad .env
```

Set:

```text
APP_IMAGE=jg2002/dat6005-study-planner:local
APP_PORT=8080
PROMETHEUS_PORT=9090
GRAFANA_PORT=3001
GRAFANA_ADMIN_USER=admin
GRAFANA_ADMIN_PASSWORD=use-your-existing-unique-local-password
```

Do not commit `.env` or show the password in screenshots.

Build:

```powershell
docker build -t jg2002/dat6005-study-planner:local .
```

Start the application, Prometheus and Grafana:

```powershell
$env:APP_IMAGE="jg2002/dat6005-study-planner:local"
docker compose pull prometheus grafana
docker compose up -d --build --wait
docker compose ps
```

Check:

- application: `http://localhost:8080`
- health: `http://localhost:8080/q/health/ready`
- Swagger UI: `http://localhost:8080/q/swagger-ui/`
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3001`

Port 3001 is used because Windows port 3000 is already occupied. Keep the Compose setting as:

```text
"${GRAFANA_PORT:-3000}:3000"
```

Keep the Compose mapping as `"${GRAFANA_PORT:-3000}:3000"` because Grafana still listens on port 3000 inside its container.

Pull only `prometheus` and `grafana`. A plain `docker compose pull` also attempts to download the locally built `:local` application image from Docker Hub.

Generate traffic:

```powershell
1..10 | ForEach-Object {
    curl.exe http://localhost:8080/api/tasks
}
```

Check Prometheus targets and the provisioned Grafana dashboard.

Stop:

```powershell
docker compose down
```

Evidence:

- Docker image and layers;
- three healthy services;
- working Swagger UI and OpenAPI document;
- Prometheus target marked `UP`;
- Grafana application dashboard;
- application metrics changing after API calls.

### Phase 3 evidence to capture

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `10-docker-image-build.png` | Successful multi-stage `docker build` summary | Containerised Build evidence |
| `11-compose-services.png` | `docker compose ps` showing application healthy plus Prometheus and Grafana running | Operate evidence |
| `12-docker-images.png` | `docker image ls` showing `jg2002/dat6005-study-planner:local` and pinned monitoring images | Release artefact evidence |
| `13-prometheus-target-up.png` | `http://localhost:9090/targets` with `study-planner` marked `UP` | Monitor evidence |
| `14-grafana-dashboard.png` | Provisioned dashboard at `http://localhost:3001` | Monitoring visualisation evidence |
| `15-metrics-after-traffic.png` | Grafana panels after repeated API requests and task creation | Continuous operational feedback |
| `70-challenge-grafana-port.png` | Optional backfill: sanitised terminal evidence showing the original port conflict and corrected `3001:3000` mapping | Genuine challenge/solution evidence |

For the error screenshot, include only the relevant error and corrected `docker compose ps` line.

## Phase 4 — Start Jenkins in Docker

The project contains a custom Jenkins image. It includes:

- Jenkins LTS on Java 21
- Docker CLI
- Docker Buildx
- Python
- Ansible
- a checklist of required Jenkins plugins

Start it:

```powershell
docker compose -f jenkins\compose.yaml up -d --build
docker compose -f jenkins\compose.yaml ps
```

Retrieve the initial password:

```powershell
docker exec dat6005-jenkins `
  cat /var/jenkins_home/secrets/initialAdminPassword
```

Open: http://localhost:8081

Create an administrator account and use the plugins bundled by the custom image.

Do not include the initial password in screenshots.

Select **Install suggested plugins**, then use **Manage Jenkins → Plugins** to ensure every plugin listed in `jenkins/plugins.txt` is installed. Do not disable TLS verification if a corporate certificate blocks the update centre; ask the VM administrator to provide the trusted root certificate.

### Phase 4 evidence to capture

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `17-jenkins-running.png` | Jenkins dashboard at `http://localhost:8081` | CI/CD server evidence |
| `18-jenkins-plugins.png` | Installed Pipeline, GitHub, Credentials Binding, JUnit and SSH Agent plugins | Tool configuration evidence |
| `19-jenkins-build-tools.png` | `docker exec dat6005-jenkins docker buildx version` and `docker exec dat6005-jenkins ansible --version` | Proves BuildKit and Ansible availability |

Never capture the Jenkins initial password.

## Phase 5 — Create the GitHub repository

The repository already exists:

```text
https://github.com/jg2002-j/DAT6005
```

Confirm the existing local repository points to it:

```powershell
cd C:\Users\Admin123\Downloads\DAT6005

git remote set-url origin https://github.com/jg2002-j/DAT6005.git
git remote -v
git status
```

For each new change:

```powershell
git remote -v
git status
git add -A
git commit -m "describe: the completed change"
git push
```

Make further lifecycle work as small commits, for example:

```text
test: add service and API integration tests
build: add multi-stage Docker image
ci: add Jenkins pipeline
deploy: add Ansible staging and production playbook
monitor: provision Prometheus and Grafana
docs: document rollback and operational checks
```

This produces better evidence than committing the completed system once.

### Phase 5 evidence to capture

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `20-github-repository.png` | GitHub repository file tree including `Jenkinsfile`, `Dockerfile`, `ansible`, `monitoring` and `pom.xml` | Code/configuration evidence |
| `21-github-commit-history.png` | Several meaningful commit messages | Version-control and incremental-development evidence |
| `22-git-log.png` | `git log --oneline --decorate -10` | Source traceability evidence |

## Phase 6 — Configure Jenkins credentials

Create these Jenkins credentials under **Manage Jenkins → Credentials**:

| ID | Type | Purpose |
|---|---|---|
| `github-credentials` | Username/token | Checkout if the repository is private |
| `dockerhub-credentials` | Username/password or access token | Push images |
| `aws-ec2-ssh-key` | SSH username with private key | Ansible deployment |
| `aws-control-known-hosts` | Secret file | Pin the control node public SSH key |
| `aws-managed-known-hosts` | Secret file | Pin staging/production private SSH keys |
| `grafana-admin-password` | Secret text | Configure Grafana without committing a password |

Never commit these values.

Create a Multibranch Pipeline or Pipeline-from-SCM job pointing to the GitHub repository and `Jenkinsfile`.

### Phase 6 evidence to capture

Capture:

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `23-jenkins-credential-ids.png` | Credentials page showing IDs and kinds only | Demonstrates secure credential management |
| `24-multibranch-configuration.png` | Repository URL and `Jenkinsfile` script path, with token fields excluded | Pipeline-as-code configuration |

Never open or display credential values.

## Phase 7 — Configure the GitHub webhook

Start ngrok:

```powershell
ngrok http 8081
```

Retrieve the current HTTPS forwarding address automatically:

```powershell
$ngrokUrl = (
    Invoke-RestMethod http://localhost:4040/api/tunnels
).tunnels |
    Where-Object proto -eq "https" |
    Select-Object -First 1 -ExpandProperty public_url

$webhookUrl = "$ngrokUrl/github-webhook/"
$webhookUrl
$webhookUrl | Set-Clipboard
```

In GitHub:

1. Open repository **Settings**.
2. Open **Webhooks**.
3. Add:

```text
Paste the value copied into `$webhookUrl`.
```

4. Select `application/json`.
5. Select push events.
6. Save.

Trigger it with a small documentation commit and capture:

- GitHub webhook delivery result;
- automatic Jenkins build start;
- commit identifier in Jenkins.

The ngrok hostname changes when a free tunnel restarts. Copy the current HTTPS hostname from the ngrok terminal each time and update the GitHub webhook.

### Phase 7 evidence to capture

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `25-github-webhook-200.png` | GitHub **Recent Deliveries**, green tick and HTTP 200 | Event-driven automation evidence |
| `26-ngrok-webhook.png` | Optional backfill: `http://localhost:4040` showing `POST /github-webhook/` and 200 | Additional webhook-forwarding evidence |
| `27-jenkins-github-trigger.png` | Jenkins build cause showing GitHub push | Continuous integration trigger |
| `28-jenkins-stage-view.png` | Green Checkout, Build/Test, Build image, Smoke test and Publish stages | End-to-end CI/release evidence |
| `29-jenkins-test-results.png` | Jenkins JUnit results: six unit plus three integration tests | Automated-test evidence |
| `30-jenkins-coverage-artifact.png` | Archived JaCoCo report or its index opened from Jenkins | Quality-gate evidence |
| `31-dockerhub-release-tag.png` | Docker Hub `jg2002/dat6005-study-planner` showing a version such as `1.0.12-a1b2c3d4` | Automated release evidence |
| `63-challenge-buildkit.png` | Optional only if the failed build log remains available | Genuine challenge/solution evidence |
| `64-challenge-smoke-network.png` | Optional only if the failed build log remains available | Container-networking learning |

## Phase 8 — Create the Workshop 9 AWS environment

This phase follows the supplied Workshop 9 architecture:

```text
Local Jenkins
      |
      | SSH with agent forwarding
      v
dat6005-control
Amazon Linux 2023 Ansible control node
      |
      | Ansible over EC2 private addresses
      +------------------------+
      v                        v
dat6005-staging          dat6005-production
managed node             managed node
```

### 1. Protect the personal AWS account and credits

Your USD 100 credit is not a hard spending limit.

1. Select **Europe (London), `eu-west-2`**, and use it for all assignment resources.
2. Enable multi-factor authentication for the AWS root user.
3. Avoid using the root user for normal work.
4. Open **Billing and Cost Management → Budgets**.
5. Create a monthly cost budget with email alerts, for example at USD 10, 25 and 50.
6. Check **Billing → Credits** to confirm the credit expiry date and eligible services.

AWS Budgets can report costs after a delay. Stop instances as soon as evidence gathering finishes.

### 2. Create one EC2 key pair

In **EC2 → Network & Security → Key pairs**:

1. Select **Create key pair**.
2. Name it `dat6005`.
3. Select RSA and `.pem`.
4. Download it once.
5. Move it to:

```text
C:\Users\Admin123\.ssh\dat6005.pem
```

Restrict access:

```powershell
icacls "$env:USERPROFILE\.ssh\dat6005.pem" /inheritance:r
icacls "$env:USERPROFILE\.ssh\dat6005.pem" /grant:r "$env:USERNAME:R"
```

All three instances must use this same key pair so Jenkins can forward one SSH identity through the control node, as demonstrated in Workshop 9.

Never commit, email or screenshot the private key.

### 3. Create two security groups

Keep all three instances in the same VPC so the control node can reach the managed nodes through private IPv4 addresses.

Create `dat6005-control-sg`:

| Port | Purpose | Source |
|---:|---|---|
| 22 | Jenkins/administrator SSH | **My IP** only |

Create `dat6005-managed-sg`:

| Port | Purpose | Source |
|---:|---|---|
| 22 | Ansible SSH | `dat6005-control-sg` |
| 8080 | Quarkus and Swagger UI | **My IP** only |
| 9090 | Prometheus | **My IP** only |
| 3000 | Grafana | **My IP** only |

Do not use `0.0.0.0/0`. Leave the default outbound access enabled so instances can obtain packages and Docker images.

If your home/public IP changes, update the **My IP** rules.

### 4. Launch three Amazon Linux 2023 instances

In **EC2 → Instances → Launch instances**, launch:

| Name | Workshop role | Suggested size | Security group |
|---|---|---|---|
| `dat6005-control` | Ansible control node (`webserver2`) | `t3.micro` | `dat6005-control-sg` |
| `dat6005-staging` | Managed node 1 (`webserver3`) | `t3.small` | `dat6005-managed-sg` |
| `dat6005-production` | Managed node 2 (`webserver4`) | `t3.small` | `dat6005-managed-sg` |

For each instance:

1. Select the AWS-provided **Amazon Linux 2023 AMI**.
2. Select the same VPC and a public subnet.
3. Enable automatic public IPv4 assignment.
4. Select `dat6005-key`.
5. Use approximately 12–20 GB gp3 storage.
6. Select the appropriate security group from the table.
7. Launch and wait for both status checks to pass.

If `t3.small` is unsuitable for the credit or region, select another x86_64 type with at least 2 GB RAM for the two monitored managed nodes. Do not select an ARM/Graviton type because the provided Compose plugin download is x86_64.

Immediately store the addresses in the current PowerShell session. The commands prompt you for the values because AWS assigns them only after launch:

```powershell
$key = "$env:USERPROFILE\.ssh\dat6005.pem"
$controlPrivate= "172.31.47.34"
$stagingPrivate = "172.31.0.178"
$productionPrivate = "172.31.14.83"
$controlPublic = "16.171.142.167"
$stagingPublic = "16.16.167.185"
$productionPublic = "16.192.215.177"
```

The SSH username for Amazon Linux 2023 is:

```text
ec2-user
```

### 5. Verify SSH access and host fingerprints

For every instance:

1. Select the instance.
2. Open **Actions → Monitor and troubleshoot → Get system log**.
3. Find its SSH host-key fingerprints.
4. Connect once through its public address and compare the displayed fingerprint.

```powershell
ssh -i $key "ec2-user@$controlPublic"
ssh -i $key "ec2-user@$stagingPublic"
ssh -i $key "ec2-user@$productionPublic"
```

Reject the connection if the fingerprint does not match.

### 6. Create the control-node known-hosts file

After verifying the control node:

```powershell
ssh-keyscan -H $controlPublic |
    Set-Content -Encoding ascii `
      "$env:USERPROFILE\.ssh\dat6005-control-known-hosts"
```

### 7. Create the managed-node known-hosts file

SSH to the control node:

```powershell
ssh -i $key "ec2-user@$controlPublic"
```

From PowerShell, ask the control node to scan the two private addresses:

```powershell
ssh -i $key "ec2-user@$controlPublic" `
  "ssh-keyscan -H $stagingPrivate $productionPrivate > ~/dat6005-managed-known-hosts && ssh-keygen -lf ~/dat6005-managed-known-hosts"
```

Compare those fingerprints with the managed-node fingerprints already verified from the EC2 system logs.

Return to PowerShell and download the file:

```powershell
scp -i $key `
  "ec2-user@$controlPublic`:~/dat6005-managed-known-hosts" `
  "$env:USERPROFILE\.ssh\dat6005-managed-known-hosts"
```

### 8. Add the AWS credentials to Jenkins

In **Manage Jenkins → Credentials → System → Global credentials**, add:

| ID | Kind | Value |
|---|---|---|
| `aws-ec2-ssh-key` | SSH Username with private key | Username `ec2-user`; paste every line of `dat6005.pem` |
| `aws-control-known-hosts` | Secret file | Upload `dat6005-control-known-hosts` |
| `aws-managed-known-hosts` | Secret file | Upload `dat6005-managed-known-hosts` |

Do not add your AWS console password, access key or credit information to Jenkins. After the instances exist, deployment uses SSH.

Public IPv4 addresses can change after stopping and starting instances. Private addresses normally remain associated while an instance is stopped, but always verify all addresses before deploying. Regenerate the affected known-hosts credentials if an instance is replaced or its host key changes.

### Phase 8 evidence to capture

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `34-aws-budget.png` | AWS Budget configured against the USD 100 credit; redact account number and email | Cost/risk management |
| `35-ec2-three-instance-topology.png` | EC2 instance table showing the three names, Amazon Linux, types, Running and 2/2 checks | Cloud architecture evidence |
| `36-control-security-group.png` | Control SG with SSH from My IP only | Security evidence |
| `37-managed-security-group.png` | Managed SG with SSH from control SG and ports 8080/9090/3000 from My IP | Network-separation evidence |
| `38-ec2-instance-details.png` | One instance detail page showing AMI, instance type, VPC and subnet; redact addresses/account ID | IaaS configuration evidence |
| `39-ssh-fingerprint-verification.png` | Sanitised terminal comparison/accepted connection without displaying key material | Secure remote-access evidence |
| `40-aws-jenkins-credential-ids.png` | Jenkins IDs `aws-ec2-ssh-key`, `aws-control-known-hosts`, `aws-managed-known-hosts` | Secure deployment credentials |

Do not include the `.pem` content, full public addresses, AWS account number or billing email.

## Phase 9 — Prepare the Workshop 9 Ansible deployment

The supplied Jenkinsfile now follows the Workshop 9 roles:

1. Jenkins connects to `dat6005-control` through its public address.
2. Jenkins forwards the `aws-ec2-ssh-key` SSH agent instead of copying the private key.
3. Jenkins installs Python and Ansible in a virtual environment on the control node.
4. Jenkins copies `ansible/`, `deploy/` and `monitoring/` to the control node.
5. Jenkins writes an inventory using the staging and production **private** addresses.
6. The control node runs `ansible --version`.
7. The control node runs `ansible-playbook --syntax-check`.
8. The control node runs the Ansible `ping` module against both managed nodes.
9. Ansible installs Docker and the pinned Compose plugin on Amazon Linux 2023.
10. Ansible deploys the versioned Docker Hub image and monitoring stack.

The Docker Hub application repository must be public so both managed nodes can pull the versioned release without storing another registry credential.

No real IP address or key is committed to Git; Jenkins creates the inventory from build parameters.

Use these Jenkins parameters:

- `CONTROL_HOST` — control node public IPv4;
- `STAGING_PRIVATE_HOST` — staging private IPv4;
- `PRODUCTION_PRIVATE_HOST` — production private IPv4;
- `STAGING_PUBLIC_HOST` — staging public IPv4 for post-deployment verification;
- `PRODUCTION_PUBLIC_HOST` — production public IPv4;
- `EC2_USER` — `ec2-user`.

Stop all three instances when not gathering evidence. Terminate them and delete unused volumes/security groups after submission.

### Phase 9 evidence to capture

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `41-ansible-version-control-node.png` | Jenkins log showing Ansible installed and its version on `dat6005-control` | Identifies the control node/tool |
| `42-ansible-syntax-check.png` | Successful `ansible-playbook --syntax-check` | Configuration-as-code validation |
| `43-ansible-ping.png` | Both staging and production returning `SUCCESS`/`pong` | Proves control-to-managed connectivity |
| `44-ansible-inventory-redacted.png` | Inventory structure with addresses redacted, showing staging/production groups | Explains managed-node targeting |
| `45-amazon-linux-docker-install.png` | Ansible task recap showing Docker/Compose setup succeeded | Automated configuration management |

Prefer Jenkins console sections with task names and recap rather than screenshots of long unstructured logs.

## Phase 10 — Run the Jenkins lifecycle

The supplied `Jenkinsfile` will:

1. checkout;
2. compile and test with the Maven Wrapper;
3. record JUnit results;
4. archive coverage and the JAR;
5. build the Docker image;
6. smoke-test the image;
7. tag and push the image to Docker Hub;
8. deploy to staging with Ansible;
9. verify staging;
10. request production approval;
11. deploy the same tag to production;
12. verify production;
13. archive deployment evidence.

Only `main` should publish and deploy. Pull-request/feature builds should stop after verification and image build.

In Jenkins, select **Build with Parameters** and supply:

```text
DEPLOY_TO_AWS=true
CONTROL_HOST=the value in $controlPublic
STAGING_PRIVATE_HOST=the value in $stagingPrivate
PRODUCTION_PRIVATE_HOST=the value in $productionPrivate
STAGING_PUBLIC_HOST=the value in $stagingPublic
PRODUCTION_PUBLIC_HOST=the value in $productionPublic
EC2_USER=ec2-user
```

After the updated Jenkinsfile is first indexed, Jenkins may need one build before the new parameter names appear.

Use PowerShell to display the five current addresses for copying:

```powershell
[PSCustomObject]@{
    CONTROL_HOST = $controlPublic
    STAGING_PRIVATE_HOST = $stagingPrivate
    PRODUCTION_PRIVATE_HOST = $productionPrivate
    STAGING_PUBLIC_HOST = $stagingPublic
    PRODUCTION_PUBLIC_HOST = $productionPublic
}
```

### Phase 10 evidence to capture

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `46-complete-jenkins-stage-view.png` | Captured: full green pipeline from Checkout through production | Complete lifecycle integration |
| `47-staging-ansible-recap.png` | Captured: staging play recap with `failed=0` | Automated staging deployment |
| `48-staging-health.png` | Captured: staging readiness result | Post-deployment verification |
| `48-staging-swaggerui.png` | Captured: staging Swagger UI | Staging functionality |
| `49-production-approval.png` | Captured: Jenkins waiting at **Approve production** | Continuous delivery versus deployment |
| `50-same-image-promotion-staging.png` | Captured: staging image tag | First half of immutable promotion evidence |
| `50-same-image-promotion-production.png` | Captured: production image tag | Confirms the same release was promoted |
| `51-production-ansible-recap.png` | Captured: production play recap with `failed=0` | Production deployment evidence |
| `52-production-swaggerui.png` | Captured: production Swagger UI | Operational application evidence |
| `53-ec2-running-containers.png` | Captured: sanitised `docker ps` on production | Operate-stage evidence |

## Phase 11 — Demonstrate release and rollback

Phase 11 restores production to a previous **known-good** Docker image using Jenkins and the same Ansible playbook. Do not deploy deliberately broken code.

### 1. Confirm the rollback pipeline file

The Git repository must contain:

```text
C:\Users\Admin123\Downloads\DAT6005\Jenkinsfile.rollback
```

Check:

```powershell
cd C:\Users\Admin123\Downloads\DAT6005
Test-Path .\Jenkinsfile.rollback
```

Expected:

```text
True
```

If it has not been committed:

```powershell
git add Jenkinsfile.rollback
git commit -m "deploy: add controlled production rollback pipeline"
git push
```

### 2. Create the Jenkins rollback job

Open `http://localhost:8081`:

1. Select **New Item**.
2. Name it `DAT6005-Rollback`.
3. Select **Pipeline** and then **OK**.
4. Under **Pipeline**, set:

| Field | Value |
|---|---|
| Definition | Pipeline script from SCM |
| SCM | Git |
| Repository URL | `https://github.com/jg2002-j/DAT6005.git` |
| Credentials | `github-credentials` if required |
| Branch Specifier | `*/main` |
| Script Path | `Jenkinsfile.rollback` |
| Lightweight checkout | Enabled |

5. Save.
6. Run **Build Now** once if Jenkins needs to discover the parameters. This registration build may fail because its parameters are empty.
7. Return to the job and confirm **Build with Parameters** is available.

### 3. Select the previous known-good image

Open:

```text
https://hub.docker.com/r/jg2002/dat6005-study-planner/tags
```

Choose:

- the image currently deployed to production;
- an earlier successful, versioned image for rollback.

Release tags use the Jenkins build number and commit:

```text
1.0.12-a1b2c3d4
```

The example means Jenkins build 12 from commit `a1b2c3d4`. Do not use `latest` or `local`.

### 4. Record the current production image and health

In PowerShell:

```powershell
$key = "$env:USERPROFILE\.ssh\dat6005.pem"
$controlPublic = Read-Host "Control public IPv4"
$productionPrivate = Read-Host "Production private IPv4"
$productionPublic = Read-Host "Production public IPv4"

ssh `
  -i $key `
  -J "ec2-user@$controlPublic" `
  "ec2-user@$productionPrivate"
```

On production:

```bash
sudo docker inspect \
  dat6005-study-planner \
  --format '{{.Config.Image}}'

curl --fail http://localhost:8080/q/health/ready
exit
```

Record the current image exactly.

### 5. Start the rollback timer

```powershell
$rollbackStart = Get-Date
$rollbackStart
```

### 6. Run the rollback

Open:

```text
DAT6005-Rollback → Build with Parameters
```

Enter:

| Parameter | Value |
|---|---|
| `CONTROL_HOST` | Current control public IPv4 |
| `PRODUCTION_PUBLIC_HOST` | Current production public IPv4 |
| `ROLLBACK_IMAGE` | Full previous image, such as `jg2002/dat6005-study-planner:1.0.19-a1b2c3d4` |
| `EC2_USER` | `ec2-user` |

Select **Build**. At the confirmation prompt, carefully verify the target image and select **Rollback**.

The rollback job:

1. reuses `aws-ec2-ssh-key`, `aws-control-known-hosts` and `grafana-admin-password`;
2. connects to the existing Ansible control node;
3. runs the same playbook with `--limit production`;
4. passes the previous image as `app_image`;
5. waits for Quarkus readiness;
6. archives `rollback-image.txt` and `rollback-health.json`.

### 7. Record the completion time

```powershell
$rollbackEnd = Get-Date
$rollbackDuration = $rollbackEnd - $rollbackStart

$rollbackEnd
$rollbackDuration
```

### 8. Verify the restored image

Reconnect to production:

```powershell
ssh `
  -i $key `
  -J "ec2-user@$controlPublic" `
  "ec2-user@$productionPrivate"
```

Run:

```bash
sudo docker inspect \
  dat6005-study-planner \
  --format '{{.Config.Image}}'

curl --fail http://localhost:8080/q/health/ready
exit
```

The image must match `ROLLBACK_IMAGE` and readiness must return `UP`.

Open Swagger UI:

```powershell
Start-Process "http://${productionPublic}:8080/q/swagger-ui/"
```

### 9. Return production to the preferred release

After recording rollback evidence, use the rollback job again with the newer known-good image, or rerun the normal parameterised deployment pipeline. Verify readiness once more. Record which image remains deployed when evidence gathering finishes.

### Phase 11 evidence to capture

| Filename | Capture | WRIT1 purpose |
|---|---|---|
| `58-rollback.png` | Captured rollback evidence | Automated recovery |
| `54-version-traceability-table.png` | Optional: create from the actual commit, Jenkins build, image and environments | End-to-end traceability |
| `55-previous-image-tag.png` | Optional if not visible in `58`: Docker Hub previous tag | Identifies the recovery artefact |
| `56-rollback-approval.png` | Optional if not visible in `58`: exact rollback confirmation | Controlled recovery |
| `57-rollback-ansible-recap.png` | Optional if not visible in `58`: play recap with `failed=0` | Detailed automation evidence |

Use a controlled rollback between two known-good versions. Do not deliberately introduce a security or data-loss failure.

## Phase 12 — Complete production operation and monitoring evidence

Phase 10 proves deployment, but the report also needs clear **Operate** and **Monitor** evidence.

### 1. Capture the production container state

Connect through the control node:

```powershell
ssh `
  -i $key `
  -J "ec2-user@$controlPublic" `
  "ec2-user@$productionPrivate"
```

On production:

```bash
sudo docker ps

sudo docker compose \
  -f /opt/dat6005-study-planner/compose.yaml \
  ps
```

Capture the application, Prometheus and Grafana containers. Exit:

```bash
exit
```

Save:

```text
53-ec2-running-containers.png
```

### 2. Capture production Prometheus

```powershell
Start-Process "http://${productionPublic}:9090/targets"
```

Capture the `study-planner` target as `UP`:

```text
59-production-prometheus-target-up.png
```

### 3. Generate production traffic

```powershell
1..20 | ForEach-Object {
    curl.exe "http://${productionPublic}:8080/api/tasks"
}
```

Create and complete a task through production Swagger UI so the custom task metrics change.

### 4. Capture production Grafana

Open:

```powershell
Start-Process "http://${productionPublic}:3000"
```

Log in with:

- username: `admin`;
- password: the value stored in Jenkins as `grafana-admin-password`.

Capture:

```text
60-production-grafana-dashboard.png
61-production-metrics-after-traffic.png
```

These prove operational feedback from the deployed cloud environment rather than only local monitoring.

### 5. Optional controlled monitoring interruption

Only if time permits, stop the application container briefly on production, observe Prometheus `up` change, then immediately restart it:

```bash
sudo docker stop dat6005-study-planner
sudo docker start dat6005-study-planner
```

Verify readiness after restart. Save a combined failure/recovery figure:

```text
62-production-monitoring-recovery.png
```

Do not perform this while a rollback or deployment build is running.

## Phase 13 — Audit and organise the evidence

### Evidence already captured through Phase 10

The following files are recorded as available under:

```text
C:\Users\Admin123\Downloads\DAT6005\docs\evidence
```

| Area | Captured files |
|---|---|
| Development environment | `01-development-tool-versions-docker.png`, `01-development-tool-versions.png`, `02-docker-engine-running.png`, `03-vscode-extensions.png` |
| Maven/Quarkus | `04-maven-build-success.png`, `05-jacoco-coverage.png`, `06-quarkus-dev-startup.png`, `06-quarkus-fast-jar.png`, `07-swagger-ui.png`, `08-swagger-execute.png`, `09-quarkus-readiness.png` |
| Local containers/monitoring | `10-docker-image-build.png`, `11-compose-services.png`, `12-docker-images.png`, `13-promotheus-target-up.png`, `14-grafana-dashboard.png`, `15-metrics-after-traffic.png` |
| Jenkins setup | `17-jenkins-docker-compose.png`, `17-jenkins-running.png`, `18-jenkins-plugins.png`, `19-jenkins-build-tools.png`, `23-jenkins-credential-ids.png`, `24-multibranch-configuration.png` |
| GitHub/CI/release | `20-github-repository.png`, `21-github-commit-history.png`, `25-github-webhook-200.png`, `27-jenkins-github-trigger.png`, `28-jenkins-stage-view.png`, `29-jenkins-test-results.png`, `30-jenkins-coverage-artifact.png`, `31-dockerhub-release-tag.png` |
| AWS/Ansible | `36-control-security-group.png`, `37-managed-security-group.png`, `40-aws-jenkins-credentials-ids.png`, `41-ansible-version-control-node.png`, `42-ansible-syntax-check.png`, `43-ansible-ping.png`, `45-amazon-linux-docker-install.png` |
| Staging/production | `46-complete-jenkins-stage-view.png`, `47-staging-ansible-recap.png`, `48-staging-health.png`, `48-staging-swaggerui.png`, `49-production-approval.png`, `50-same-image-promotion-production.png`, `50-same-image-promotion-staging.png`, `51-production-ansible-recap.png`, `52-production-swaggerui.png` |
| Production operation/recovery | `53-ec2-running-containers.png`, `58-rollback.png`, `59-production-prometheus-target-up.png`, `60-production-grafana-dashboard.png` |

Correct the Prometheus filename typo:

```powershell
Rename-Item `
  C:\Users\Admin123\Downloads\DAT6005\docs\evidence\13-promotheus-target-up.png `
  13-prometheus-target-up.png
```

### Optional additional evidence

The essential lifecycle is already evidenced. Optional additions are:

- `54`–`57` only if `58-rollback.png` does not clearly show the selected version and successful result;
- `61-production-metrics-after-traffic.png` if a traffic change is visible;
- `62-production-monitoring-recovery.png` if the safe stop/restart experiment was performed.

Useful but non-essential evidence not currently listed as captured:

| Filename | Why it may help |
|---|---|
| `22-git-log.png` | A concise terminal view of commit traceability |
| `26-ngrok-webhook.png` | Additional proof of ngrok forwarding; `25` and `27` already prove the trigger |
| `35-ec2-three-instance-topology.png` | EC2 table showing control, staging and production together |
| `38-ec2-instance-details.png` | AMI, instance type, VPC and subnet configuration |
| `39-ssh-fingerprint-verification.png` | Secure host-identity verification |
| `44-ansible-inventory-redacted.png` | Staging/production inventory grouping |

Only backfill these if they strengthen a report figure. They are not all required because equivalent evidence already exists.

### Optional challenge evidence from Jenkins history

Failure screenshots were not retained and are not required. If old Jenkins builds remain available, optionally capture:

| Filename | Search text | Challenge |
|---|---|---|
| `63-challenge-buildkit.png` | `the --mount option requires BuildKit` | Missing Buildx |
| `64-challenge-smoke-network.png` | repeated `localhost:18080/q/health/ready` | Container-local networking |
| `65-challenge-ssh-agent-plugin.png` | `No such DSL method 'sshagent'` | Missing Jenkins plugin |
| `66-challenge-ansible-python.png` | `Requires-Python >=3.11` and later `Python 3.13.18` | Runtime compatibility |
| `67-challenge-known-host-permission.png` | `managed-known-hosts: Permission denied` | Repeatability/idempotency |
| `68-challenge-host-key-change.png` | `Host key verification failed` | EC2 public-IP/known-host update |
| `69-challenge-grafana-password.png` | `length >= 12` | Secret validation |

Do not delay the report if these logs are unavailable. Discuss three or four challenges accurately and support the successful fixes using:

- `19-jenkins-build-tools.png` and `46-complete-jenkins-stage-view.png` for Buildx;
- `46-complete-jenkins-stage-view.png` for the corrected smoke test;
- `18-jenkins-plugins.png` for SSH Agent;
- `41-ansible-version-control-node.png` for Python/Ansible compatibility;
- `40-aws-jenkins-credentials-ids.png` and `43-ansible-ping.png` for SSH/host-key management;
- `14-grafana-dashboard.png` and `60-production-grafana-dashboard.png` for the corrected Grafana configuration.

### Evidence handling rules

Redact:

- tokens;
- passwords;
- private keys;
- public IPs if required by university policy;
- ngrok authentication details;
- personal account information.

Create an evidence index:

| Figure number | Screenshot filename | Lifecycle stage | What it proves | Included in report? |
|---|---|---|---|---|
| Figure 1 | `20-github-repository.png` | Code | Version-controlled project structure | Yes |
| Figure 2 | `28-jenkins-stage-view.png` | Build/Test/Release | Successful automated CI | Yes |
| ... | ... | ... | ... | ... |

Do not place every screenshot in the report. Select the clearest evidence for each criterion and retain the rest as supporting evidence.

## Phase 14 — Write, validate and submit WRIT1

1. Use `DAT6005-WRIT1-report-skeleton.md`.
2. Keep the 60% lifecycle section as the largest section.
3. Convert screenshot groups into labelled figures rather than pasting full-screen images.
4. Refer to every figure in the prose and explain what it proves.
5. Write the challenges section using observed evidence, diagnosis, solution and learning.
6. Include the rollback duration and the exact immutable image relationship.
7. Add Harvard citations and the AI-use acknowledgement.
8. Apply the brief's formatting:
   - Arial 12 pt;
   - 1.5 line spacing;
   - justified body text;
   - page numbers;
   - numbered figure/table captions;
   - automatic contents and lists of figures/tables.
9. Check the final word count against the 3,000-word requirement.
10. Export as:

```text
ST20313779 DAT6005 WRIT1.pdf
```

11. Reopen the PDF and inspect every page, figure and hyperlink.
12. Confirm no screenshot exposes:
    - AWS account ID;
    - full public/private IP addresses if redaction is required;
    - tokens, passwords or key contents;
    - ngrok authentication data;
    - Jenkins credential values.
13. Submit by Friday 18 December 2026 at 4:00 pm.

### AWS cost cleanup

After all evidence is safely stored:

1. In **EC2 → Instances**, select all three DAT6005 instances.
2. Select **Instance state → Stop instance** if you may need another short evidence session.
3. After the report is final, select **Instance state → Terminate instance**.
4. Open **EC2 → Volumes** and delete any unattached DAT6005 EBS volumes that were not configured for delete-on-termination.
5. Release any Elastic IPs if any were created.
6. Delete the two DAT6005 security groups after all attached instances/network interfaces are gone.
7. Retain the local `.pem` only until the assessment no longer needs the instances, then archive or destroy it securely.
8. Check **Billing and Cost Management** to confirm no unexpected resources remain.

## Current status and remaining sequence

Completed:

1. local Java/Quarkus build, tests, coverage and Swagger UI;
2. Docker image and local monitored Compose stack;
3. GitHub repository, meaningful commits and webhook;
4. Jenkins CI, Buildx image build, container smoke test and Docker Hub release;
5. three-instance AWS topology and security groups;
6. Ansible control-node setup and managed-node connectivity;
7. staging deployment, health verification and Swagger UI;
8. manual production approval and production deployment;
9. immutable image promotion evidence.

Remaining:

1. optionally capture metrics-after-traffic or extra rollback detail if useful;
2. build the report evidence index and combined figures;
3. write and critically edit the report;
4. verify references, word count, AI acknowledgement and PDF;
5. submit;
6. stop/terminate AWS resources after preserving evidence.

## Important limitations to discuss critically

- The Jenkins controller also acts as the build agent for this coursework. A production design should use separate ephemeral agents.
- The application deliberately uses in-memory data to keep the case study focused on delivery rather than database administration.
- ngrok provides a convenient temporary webhook endpoint but is not a production ingress solution.
- Three EC2 instances consume the personal USD 100 credit and require budgets, stopping and termination discipline.
- Manual production approval slows flow but is proportionate for a coursework production simulation.
- Prometheus and Grafana on each small VM are appropriate for demonstration but would normally be centralised.
- Docker Hub is suitable for coursework but an organisation may use a private registry with image scanning and signing.
- Kubernetes is not used because Docker and Ansible are sufficient to demonstrate the required lifecycle; confirm this interpretation with the lecturer.

## Lecturer confirmations still required

Confirm:

1. whether Kubernetes is mandatory or merely one acceptable deployment option;
2. whether the Workshop 9 three-instance topology satisfies the WRIT1 cloud-server expectation;
3. whether the optional deployment video should be linked or uploaded separately;
4. whether the marker needs access to the GitHub repository;
5. whether public IP addresses should be redacted.
