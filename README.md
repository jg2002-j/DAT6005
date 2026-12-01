# DAT6005 Study Planner

A deliberately small Java application for demonstrating a complete DevOps lifecycle in DAT6005 WRIT1.

## Case-study problem

Students need a simple way to record module tasks and see whether study work is outstanding. The application exposes a REST API that stores tasks in memory and provides health and monitoring endpoints.

The small scope leaves enough assignment time to implement and critically evaluate CI/CD, deployment and monitoring rather than spending most of the work on application features.

## User stories

- As a student, I want to create a study task with a module and due date.
- As a student, I want to list my tasks.
- As a student, I want to mark a task complete.
- As a student, I want to delete a task.
- As a student, I want a completion summary.
- As an operator, I want health and metrics endpoints so that I can detect failure.
- As a developer, I want each change built and tested automatically.
- As a release owner, I want one versioned image promoted through staging and production.

## Technology

- Java 21
- Maven 3.9.16 through Maven Wrapper
- Quarkus 3.40 LTS
- Jakarta REST, CDI and Bean Validation
- JUnit unit tests and packaged fast-JAR integration tests with REST Assured
- JaCoCo with a 70% line-coverage gate
- SmallRye OpenAPI and Swagger UI
- SmallRye Health and Micrometer
- Docker and Docker Compose
- Jenkins Pipeline
- Docker Hub
- Ansible
- three Amazon Linux 2023 EC2 instances in a personal AWS account
- Prometheus and Grafana

## API

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/tasks` | Create a task |
| `GET` | `/api/tasks` | List tasks |
| `GET` | `/api/tasks/{id}` | Get one task |
| `PATCH` | `/api/tasks/{id}/complete` | Mark a task complete |
| `DELETE` | `/api/tasks/{id}` | Delete a task |
| `GET` | `/api/tasks/summary` | Return completion totals |
| `GET` | `/q/health/ready` | Readiness health |
| `GET` | `/q/metrics` | Prometheus metrics |
| `GET` | `/q/openapi` | Generated OpenAPI document |
| `GET` | `/q/swagger-ui/` | Interactive Swagger UI |

Example request:

```json
{
  "title": "Write lifecycle section",
  "module": "DAT6005",
  "dueDate": "2027-01-31"
}
```

## Build on Windows

No global Maven installation is required:

```powershell
.\mvnw.cmd clean verify
```

Outputs:

- Quarkus fast-JAR: `target\quarkus-app\quarkus-run.jar`
- JUnit reports: `target\surefire-reports`
- coverage report: `target\jacoco-report\index.html`
- generated API specifications: `target\openapi`

Run:

```powershell
.\mvnw.cmd quarkus:dev
```

Test:

```powershell
curl.exe http://localhost:8080/q/health/ready
curl.exe http://localhost:8080/api/tasks
```

Open Swagger UI at http://localhost:8080/q/swagger-ui/.

## Run the local monitored stack

Create local environment settings:

```powershell
Copy-Item .env.example .env
```

Edit `.env` and replace the Grafana password and Docker Hub placeholder.

Start:

```powershell
docker compose pull prometheus grafana
docker compose up -d --build --wait
docker compose ps
```

Open:

- application health: http://localhost:8080/q/health/ready
- Swagger UI: http://localhost:8080/q/swagger-ui/
- Prometheus targets: http://localhost:9090/targets
- Grafana: http://localhost:3000

If host port 3000 is already occupied, set `GRAFANA_PORT=3001` in `.env`. Do not change the container side of the Compose mapping: it must remain `"${GRAFANA_PORT:-3000}:3000"`.

Pull only the two external monitoring services. A plain `docker compose pull` also attempts to download the locally built application image from Docker Hub.

Stop:

```powershell
docker compose down
```

Use `docker compose down --volumes` only when intentionally deleting monitoring history.

## Jenkins

Start the custom Jenkins container:

```powershell
docker compose -f jenkins\compose.yaml up -d --build
```

The custom image includes Docker Buildx because the application Dockerfile uses BuildKit cache mounts. After changing `jenkins/Dockerfile`, recreate Jenkins with the command above; its named volume preserves Jenkins jobs and credentials.

Jenkins itself runs in a container and launches the application as a sibling through the mounted Docker socket. The smoke test therefore uses `docker inspect` and `docker exec`; `localhost` inside Jenkins would refer to Jenkins rather than the sibling application container.

Open http://localhost:8081 and follow `jenkins/README.md`.

The pipeline:

1. checks out the Git commit;
2. creates a release version such as `1.0.12-a1b2c3d4`;
3. runs Maven build, tests and coverage gate;
4. archives JUnit, coverage and JAR evidence;
5. builds and smoke-tests a Docker image using Docker health plus in-container endpoint checks;
6. pushes the main-branch release to Docker Hub;
7. deploys staging with Ansible;
8. checks staging health;
9. waits for production approval;
10. deploys the same image tag to production;
11. checks production health.

GitHub is used only for source control and webhooks. No GitHub Actions workflow is included.

## AWS EC2 deployment

The deployment follows the Workshop 9 topology:

```text
Jenkins → public SSH → Amazon Linux Ansible control node
                          ├── private SSH → staging
                          └── private SSH → production
```

`GRAFANA_ADMIN_PASSWORD` must be supplied as an environment variable. Jenkins supplies it from a secret-text credential.

The Jenkins pipeline installs Ansible on the control node, generates an inventory from build parameters, forwards the EC2 SSH identity, validates connectivity and runs the playbook. The playbook installs Docker and Compose on the two managed nodes, applies the versioned `jg2002/dat6005-study-planner` image and verifies health.

The Docker Hub repository must be public for the managed nodes to pull it without another stored credential.

## Monitoring

The application exports:

- Quarkus HTTP/JVM/process metrics;
- `study_tasks_created_total`;
- `study_tasks_completed_total`;
- `study_tasks_current`.

Prometheus scrapes the application every 15 seconds. Grafana automatically provisions its data source and the **DAT6005 Study Planner** dashboard.

## Rollback

On the Ansible control node, redeploy a previous successful image tag:

```bash
cd ~/dat6005-deployment
read -r -s -p "Grafana administrator password: " GRAFANA_ADMIN_PASSWORD
export GRAFANA_ADMIN_PASSWORD
echo

read -r -p "Previous Docker Hub image tag: " previous_tag

ansible-playbook \
  -i ansible/inventory.ini \
  ansible/deploy.yaml \
  --limit production \
  -e "app_image=jg2002/dat6005-study-planner:${previous_tag}"
```

Record the previous tag, rollback start time, health-restoration time and result.

## Important limitations

- Data is in memory and resets when the application restarts.
- Jenkins uses its controller as the build agent for coursework simplicity.
- Jenkins is given access to the Docker socket, which is powerful and should be more tightly isolated in production.
- Prometheus and Grafana are deployed per environment rather than centrally.
- AWS EC2 infrastructure is created manually; infrastructure as code would be a valuable future improvement.
- Swagger UI is deliberately included in the production-mode image for assessment evidence; a real service should assess whether it must be authenticated or disabled externally.
- Authentication is outside this small case study's scope.

These are intentional trade-offs to discuss in the report rather than hide.

## Evidence safety

Never commit or capture:

- passwords or tokens;
- private SSH keys;
- `.env`;
- real `inventory.ini`;
- Jenkins initial password;
- ngrok token;
- cloud credentials.

Use Jenkins Credentials and redact personal/cloud identifiers in screenshots.
