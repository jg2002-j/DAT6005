# DAT6005 WRIT1 Personal-Computer Implementation Plan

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
- Ansible inside the Jenkins container for deployment
- Two AWS Academy EC2 Ubuntu instances for staging and production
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
        +--> Ansible --> AWS EC2 staging
        |                    |
        |                    +--> application
        |                    +--> Prometheus
        |                    +--> Grafana
        |
        +--> approval --> Ansible --> AWS EC2 production
                                      |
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
- AWS Academy Learner Lab with EC2 access

Still required:

- Maven Wrapper in the project, avoiding a global Maven dependency
- Jenkins container
- custom Jenkins image containing Docker CLI and Ansible
- ngrok
- jq, optional but useful
- Git email configuration
- AWS EC2 staging and production instances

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
git config --global user.email "YOUR_GITHUB_EMAIL"
git config --global user.name "YOUR_NAME"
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

## Phase 2 — Put the application on the personal computer

Copy the generated `dat6005-study-planner` directory onto the personal computer.

Open PowerShell in the parent directory:

```powershell
cd PATH\TO\dat6005-study-planner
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

Open the interactive Swagger UI:

```text
http://localhost:8080/q/swagger-ui/
```

The generated OpenAPI document is available from:

```text
http://localhost:8080/q/openapi
```

Create a task:

```powershell
curl.exe -X POST http://localhost:8080/api/tasks `
  -H "Content-Type: application/json" `
  -d '{\"title\":\"Write lifecycle section\",\"module\":\"DAT6005\",\"dueDate\":\"2027-01-31\"}'
```

Stop the application with `Ctrl+C`.

## Phase 3 — Test the container and monitoring locally

Build:

```powershell
docker build -t YOUR_DOCKERHUB_USERNAME/dat6005-study-planner:local .
```

Start the application, Prometheus and Grafana:

```powershell
$env:APP_IMAGE="YOUR_DOCKERHUB_USERNAME/dat6005-study-planner:local"
docker compose pull prometheus grafana
docker compose up -d --build --wait
docker compose ps
```

Check:

- application: `http://localhost:8080`
- health: `http://localhost:8080/q/health/ready`
- Swagger UI: `http://localhost:8080/q/swagger-ui/`
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`

The development-only Grafana credentials are defined in `.env.example`. Copy that file to `.env` and change the password before starting the stack.

If Windows port 3000 is already used, change only this `.env` entry:

```text
GRAFANA_PORT=3001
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

Open:

```text
http://localhost:8081
```

Create an administrator account and use the plugins bundled by the custom image.

Do not include the initial password in screenshots.

Select **Install suggested plugins**, then use **Manage Jenkins → Plugins** to ensure every plugin listed in `jenkins/plugins.txt` is installed. Do not disable TLS verification if a corporate certificate blocks the update centre; ask the VM administrator to provide the trusted root certificate.

## Phase 5 — Create the GitHub repository

Create a new repository, for example:

```text
dat6005-study-planner
```

From the project:

```powershell
git init
git add .
git commit -m "feat: create study planner API"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/dat6005-study-planner.git
git push -u origin main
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

## Phase 6 — Configure Jenkins credentials

Create these Jenkins credentials under **Manage Jenkins → Credentials**:

| ID | Type | Purpose |
|---|---|---|
| `github-credentials` | Username/token | Checkout if the repository is private |
| `dockerhub-credentials` | Username/password or access token | Push images |
| `aws-ec2-ssh-key` | SSH username with private key | Ansible deployment |
| `aws-known-hosts` | Secret file | Pin verified EC2 SSH host keys |
| `grafana-admin-password` | Secret text | Configure Grafana without committing a password |

Never commit these values.

Create a Multibranch Pipeline or Pipeline-from-SCM job pointing to the GitHub repository and `Jenkinsfile`.

## Phase 7 — Configure the GitHub webhook

Start ngrok:

```powershell
ngrok http 8081
```

Copy the temporary HTTPS forwarding address.

In GitHub:

1. Open repository **Settings**.
2. Open **Webhooks**.
3. Add:

```text
https://YOUR_NGROK_HOST/github-webhook/
```

4. Select `application/json`.
5. Select push events.
6. Save.

Trigger it with a small documentation commit and capture:

- GitHub webhook delivery result;
- automatic Jenkins build start;
- commit identifier in Jenkins.

## Phase 8 — Create AWS Academy environments

Create two supported Ubuntu LTS EC2 instances:

- `dat6005-staging`
- `dat6005-production`

Suggested size for the application, Prometheus and Grafana:

- 2 vCPU
- at least 2 GB RAM, preferably 4 GB if the Learner Lab budget permits
- 20 GB gp3 disk

Use the same assignment-only EC2 key pair and security group for both instances.

### 1. Start AWS Academy Learner Lab

1. Open the university AWS Academy course.
2. Open **Learner Lab**.
3. Select **Start Lab**.
4. Wait for the status indicator to turn green.
5. Select **AWS** to open the AWS Management Console.
6. Note the active AWS region and remaining lab budget.

AWS Academy credentials are temporary. This design does not place them in Jenkins because deployment uses SSH after the EC2 instances are created.

### 2. Create an EC2 key pair

In the AWS Console:

1. Open **EC2**.
2. Open **Network & Security → Key pairs**.
3. Select **Create key pair**.
4. Name it `dat6005-key`.
5. Select RSA and `.pem`.
6. Download the file once.
7. Move it to:

```text
C:\Users\Admin123\.ssh\dat6005-key.pem
```

Restrict its Windows permissions:

```powershell
icacls "$env:USERPROFILE\.ssh\dat6005-key.pem" /inheritance:r
icacls "$env:USERPROFILE\.ssh\dat6005-key.pem" /grant:r "$env:USERNAME:R"
```

Never commit, email or screenshot the private key.

### 3. Create a security group

Create `dat6005-security-group` with inbound rules restricted to **My IP**:

| Port | Purpose | Source |
|---:|---|---|
| 22 | SSH/Ansible | Your current public IP only |
| 8080 | Application | Your current public IP only |
| 9090 | Prometheus | Your current public IP only |
| 3000 | Grafana | Your current public IP only |

Do not use `0.0.0.0/0`. Jenkins does not need an inbound rule because it remains on the Windows VM.

### 4. Launch staging and production

For each instance:

1. Open **EC2 → Instances → Launch instances**.
2. Use the names `dat6005-staging` and `dat6005-production`.
3. Select a current **Ubuntu Server LTS** AMI.
4. Choose an allowed instance type with at least 2 GB RAM. Use 4 GB if the lab budget permits.
5. Select `dat6005-key`.
6. Select `dat6005-security-group`.
7. Configure approximately 20 GB gp3 storage.
8. Ensure a public IPv4 address will be assigned.
9. Review the summary and launch.
10. Wait for **Running** and both status checks to pass.

Record:

- staging public IPv4 address;
- production public IPv4 address;
- SSH username `ubuntu`;
- instance IDs and image/instance type for the report.

### 5. Verify SSH host identities

For each instance, use **Actions → Monitor and troubleshoot → Get system log** and locate the SSH host-key fingerprints.

Connect from PowerShell:

```powershell
ssh -i "$env:USERPROFILE\.ssh\dat6005-key.pem" ubuntu@STAGING_PUBLIC_IP
ssh -i "$env:USERPROFILE\.ssh\dat6005-key.pem" ubuntu@PRODUCTION_PUBLIC_IP
```

Compare the presented fingerprint with the EC2 system log before accepting it.

After verification, create a dedicated known-hosts file:

```powershell
$staging = "STAGING_PUBLIC_IP"
$production = "PRODUCTION_PUBLIC_IP"

ssh-keyscan -H $staging |
    Set-Content -Encoding ascii "$env:USERPROFILE\.ssh\dat6005-known-hosts"

ssh-keyscan -H $production |
    Add-Content -Encoding ascii "$env:USERPROFILE\.ssh\dat6005-known-hosts"
```

### 6. Add AWS deployment credentials to Jenkins

Add:

| ID | Jenkins kind | Value |
|---|---|---|
| `aws-ec2-ssh-key` | SSH Username with private key | Username `ubuntu`; paste `dat6005-key.pem` |
| `aws-known-hosts` | Secret file | Upload `dat6005-known-hosts` |

Do not commit real IPs or private keys. Supply them as Jenkins parameters or credentials.

AWS Academy public IP addresses can change after stopping and restarting an instance. If that happens, update the Jenkins parameters and regenerate the known-hosts file.

Stop instances when not gathering evidence and terminate them after the assessment to protect the Learner Lab budget.

## Phase 9 — Prepare AWS EC2 instances

The Jenkins container is the **Ansible control node**. The two EC2 instances are the **managed nodes**, matching the week-nine concepts without paying for a separate controller instance.

The supplied playbook will:

1. install Docker Engine and the Compose plugin;
2. create an application directory;
3. copy Compose, Prometheus and Grafana configuration;
4. pull the versioned application image from its public Docker Hub repository;
5. pull the exact Jenkins release tag;
6. start or update the stack;
7. wait for the health endpoint.

The Jenkins pipeline first runs the Ansible `ping` module to prove SSH/Python connectivity, then executes `ansible-playbook --syntax-check` and the deployment playbook. These commands provide direct week-nine evidence.

The starter assumes the Docker Hub application repository is public so EC2 can pull it without storing registry credentials on the managed nodes. If the repository is private, add a securely managed registry-login task rather than putting a token in the playbook.

Use Jenkins parameters:

- `STAGING_HOST`
- `PRODUCTION_HOST`
- `EC2_USER` with the default `ubuntu`

No IP address or key should appear in the Git repository.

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
STAGING_HOST=<staging public IPv4>
PRODUCTION_HOST=<production public IPv4>
EC2_USER=ubuntu
```

After the updated Jenkinsfile is first indexed, Jenkins may need one build before the new parameter names appear.

## Phase 11 — Demonstrate release and rollback

Release tags use the Jenkins build number and Git commit:

```text
1.0.<BUILD_NUMBER>-<SHORT_COMMIT>
```

Record the image tag used in staging and production.

To demonstrate rollback:

1. identify the previous successful image tag;
2. rerun the deployment with that tag;
3. verify health;
4. record the recovery steps and time.

This is stronger than describing rollback theoretically.

## Phase 12 — Collect report evidence

Capture evidence as the work progresses:

| Lifecycle stage | Evidence |
|---|---|
| Plan | user stories, architecture, task board and timeline |
| Code | API screenshots, important code excerpts, commit history |
| Build | Maven/Jenkins build logs and packaged JAR |
| Test | test code, JUnit result, JaCoCo report and failed-test example |
| Release | Docker image tags and Docker Hub repository |
| Deploy | Ansible output, staging approval and production deployment |
| Operate | health checks, container state and operational commands |
| Monitor | Prometheus target, metrics query and Grafana dashboard |
| Feedback | GitHub webhook and Jenkins build association |
| Recovery | rollback evidence and recovery time |

Redact:

- tokens;
- passwords;
- private keys;
- public IPs if required by university policy;
- ngrok authentication details;
- personal account information.

## Suggested implementation sequence

1. Run and test the Java application locally.
2. Commit the baseline application.
3. Add and commit tests.
4. Add and commit Docker support.
5. Add and commit local monitoring.
6. Start Jenkins.
7. Add and commit the Jenkinsfile.
8. Configure the GitHub webhook.
9. Create AWS EC2 staging and production instances.
10. Add and commit Ansible deployment.
11. Run the complete pipeline.
12. Demonstrate a failure and correction.
13. Demonstrate rollback.
14. Write the report from collected evidence.

## Important limitations to discuss critically

- The Jenkins controller also acts as the build agent for this coursework. A production design should use separate ephemeral agents.
- The application deliberately uses in-memory data to keep the case study focused on delivery rather than database administration.
- ngrok provides a convenient temporary webhook endpoint but is not a production ingress solution.
- Two EC2 instances consume the Learner Lab budget and require careful security-group configuration.
- Manual production approval slows flow but is proportionate for a coursework production simulation.
- Prometheus and Grafana on each small VM are appropriate for demonstration but would normally be centralised.
- Docker Hub is suitable for coursework but an organisation may use a private registry with image scanning and signing.
- Kubernetes is not used because Docker and Ansible are sufficient to demonstrate the required lifecycle; confirm this interpretation with the lecturer.

## Lecturer confirmations still required

Confirm:

1. whether Kubernetes is mandatory or merely one acceptable deployment option;
2. whether two AWS EC2 instances satisfy “different servers in Cloud”;
3. whether the optional deployment video should be linked or uploaded separately;
4. whether the marker needs access to the GitHub repository;
5. whether public IP addresses should be redacted.
