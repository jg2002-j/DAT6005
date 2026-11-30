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
- Two Azure Linux VMs for staging and production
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
9. Ansible deploys the image to an Azure staging VM.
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
        +--> Ansible --> Azure staging VM
        |                    |
        |                    +--> application
        |                    +--> Prometheus
        |                    +--> Grafana
        |
        +--> approval --> Ansible --> Azure production VM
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
- Azure account with VM permissions

Still required:

- Maven Wrapper in the project, avoiding a global Maven dependency
- Jenkins container
- custom Jenkins image containing Docker CLI and Ansible
- ngrok
- jq, optional but useful
- Git email configuration
- Azure staging and production Linux VMs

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
| `azure-vm-ssh-key` | SSH username with private key | Ansible deployment |
| `azure-known-hosts` | Secret file | Pin verified Azure VM SSH host keys |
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
https://proactive-magnetism-barbecue.ngrok-free.dev/github-webhook/
```

4. Select `application/json`.
5. Select push events.
6. Save.

Trigger it with a small documentation commit and capture:

- GitHub webhook delivery result;
- automatic Jenkins build start;
- commit identifier in Jenkins.

## Phase 8 — Create Azure environments

Create two supported Ubuntu LTS VMs:

- `dat6005-staging`
- `dat6005-production`

Suggested minimum for the full application/monitoring stack:

- 2 vCPU
- 4 GB RAM
- 20–30 GB disk

Use the same SSH key pair for the assignment environments, stored securely.

### Azure Portal steps

1. Open `https://portal.azure.com`.
2. Create a resource group named `rg-dat6005-devops`.
3. Select **Create a resource → Virtual machine**.
4. Choose the assignment subscription and the new resource group.
5. Name the first VM `dat6005-staging`.
6. Choose the nearest permitted Azure region.
7. Select a current supported **Ubuntu Server LTS** image.
8. Select a size with approximately 2 vCPU and 4 GB RAM.
9. Choose **SSH public key** authentication.
10. Set the username to `azureuser`.
11. Generate a new key pair or use an existing assignment-only key.
12. Allow inbound SSH only at creation time.
13. Review the estimated cost before creating the VM.
14. Download and securely store the private key if Azure generated it.
15. Repeat the process for `dat6005-production`, using the same username/key.
16. Record each VM's public IP without committing it to Git.

Keep the private key under the Windows user's `.ssh` directory, restrict access to the account, and add it to Jenkins as an SSH credential. Never copy it into the project.

Connect manually to each VM once and verify the presented host-key fingerprint before accepting it. Add the resulting Windows `known_hosts` file to Jenkins as the `azure-known-hosts` secret-file credential. The pipeline uses that file instead of automatically trusting an unverified key.

### Restrict network access

For each VM:

1. Open **Networking → Network settings**.
2. Restrict SSH port 22 to **My IP address**.
3. Add TCP rules for 8080, 9090 and 3000.
4. Restrict each rule to **My IP address**.
5. Use different priorities and clear descriptions.
6. Remove rules when the assignment demonstration is complete.

Network Security Group rules:

| Port | Purpose | Source |
|---:|---|---|
| 22 | SSH/Ansible | Your current public IP only |
| 8080 | Application | Your current public IP only |
| 9090 | Prometheus | Your current public IP only |
| 3000 | Grafana | Your current public IP only |

Do not expose Jenkins from the Azure VMs.

Record:

- staging public IP;
- production public IP;
- SSH username.

Do not commit real IPs or private keys. Supply them as Jenkins parameters or credentials.

Stop/deallocate VMs whenever they are not required to control cost.

## Phase 9 — Prepare Azure VMs

The Ansible playbook will:

1. install Docker Engine and the Compose plugin;
2. create an application directory;
3. copy Compose, Prometheus and Grafana configuration;
4. log in to Docker Hub when required;
5. pull the exact Jenkins release tag;
6. start or update the stack;
7. wait for the health endpoint.

Test connectivity from Jenkins before deploying.

Use Jenkins parameters:

- `STAGING_HOST`
- `PRODUCTION_HOST`
- `AZURE_VM_USER`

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
9. Create Azure staging and production VMs.
10. Add and commit Ansible deployment.
11. Run the complete pipeline.
12. Demonstrate a failure and correction.
13. Demonstrate rollback.
14. Write the report from collected evidence.

## Important limitations to discuss critically

- The Jenkins controller also acts as the build agent for this coursework. A production design should use separate ephemeral agents.
- The application deliberately uses in-memory data to keep the case study focused on delivery rather than database administration.
- ngrok provides a convenient temporary webhook endpoint but is not a production ingress solution.
- Two public cloud VMs incur cost and require careful firewall configuration.
- Manual production approval slows flow but is proportionate for a coursework production simulation.
- Prometheus and Grafana on each small VM are appropriate for demonstration but would normally be centralised.
- Docker Hub is suitable for coursework but an organisation may use a private registry with image scanning and signing.
- Kubernetes is not used because Docker and Ansible are sufficient to demonstrate the required lifecycle; confirm this interpretation with the lecturer.

## Lecturer confirmations still required

Confirm:

1. whether Kubernetes is mandatory or merely one acceptable deployment option;
2. whether two Azure VMs satisfy “different servers in Cloud”;
3. whether the optional deployment video should be linked or uploaded separately;
4. whether the marker needs access to the GitHub repository;
5. whether public IP addresses should be redacted.
