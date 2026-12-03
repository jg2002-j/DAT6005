# DAT6005 WRIT1 AI Review and Planning Guide

## Purpose

Use this guide on the Windows development computer to review and finalise:

```text
C:\Users\Admin123\Downloads\DAT6005-WRIT1-report-skeleton.md
```

against:

1. the actual WRIT1 assessment brief and marking rubric;
2. the embedded DAT6005 course summary in this guide;
3. the current code and configuration in:

   ```text
   C:\Users\Admin123\Downloads\DAT6005
   ```

4. the captured evidence in:

   ```text
   C:\Users\Admin123\Downloads\DAT6005\docs\evidence
   ```

The goal is to create an accurate, evidence-backed writing plan. Do not fabricate implementation details, test results, deployment outcomes, metrics, challenges or personal reflection.

The student will provide the WRIT1 brief. The reviewing AI does **not** need the lecture/workshop files separately; this guide contains the course-content digest required for alignment. The supplied brief remains authoritative. If this guide and the brief conflict, follow the brief and report the discrepancy.

## Required AI behaviour

The reviewing AI must:

- inspect the actual files before making claims;
- distinguish observed facts from interpretation and suggested future work;
- use repository evidence and screenshots together;
- prioritise the assessment rubric rather than describing every tool equally;
- identify unsupported or contradictory claims;
- preserve the student's genuine voice and experience;
- mark any missing personal reflection for the student to complete;
- avoid exposing credentials, private keys, tokens, account IDs or unredacted IP addresses;
- never claim that a stage succeeded solely because configuration exists;
- never invent failure evidence that was not retained;
- treat generated text as a planning/drafting aid that the student must rewrite and understand.

Do not:

- replace Jenkins with GitHub Actions;
- suggest that Docker Hub publication is itself production deployment;
- describe continuous delivery and continuous deployment as identical;
- claim Kubernetes was implemented;
- claim persistent storage, authentication, high availability or centralised logging was implemented;
- claim failure screenshots exist when they do not;
- modify or delete AWS resources without explicit user approval;
- run the production or rollback pipelines without explicit approval.

---

# 1. Assessment requirements to verify

Read the brief supplied by the student:

```text
DAT6005 Main WRIT1.docx
```

Do not finalise the plan until the actual brief has been read. Reconfirm every weight, deliverable and submission instruction against it.

## Deliverable

- Individual **DevOps Implementation Report**
- Assessment ID: **WRIT1**
- Weight: **75%**
- Length: **3,000-word equivalent**
- Submission: PDF through Moodle/Turnitin
- Filename:

  ```text
  ST20313779 DAT6005 WRIT1.pdf
  ```

- Deadline: Friday 18 December 2026 at 4:00 pm
- Formatting:
  - Arial 12 pt;
  - 1.5 line spacing;
  - justified body text;
  - pagination;
  - coherent numbered figures/tables;
  - accurate language and referencing.

The reference list and appendices are excluded from the stated word count, but appendix material normally does not earn marks in place of main-body analysis. Figures, tables, captions and citations may contribute to the word-equivalent count.

## Learning outcomes

The report should demonstrate:

1. discussion of DevOps and its challenges;
2. evaluation of development approaches including configuration, continuous and integrated development;
3. evaluation and application of CI/CD configuration and industry-standard tools.

## Mark allocation

| Criterion | Weight | First-class focus |
|---|---:|---|
| Introduction | 7% | Concise, accurate DevOps overview, relevance and report objectives |
| Case-study overview | 8% | Comprehensive requirements/functionality, strong rationale and relevant visuals |
| Complete lifecycle | 60% | Integrated Plan–Code–Build–Test–Release–Deploy–Operate–Monitor pipeline with strong evidence and feedback |
| Challenges and solutions | 10% | Critical diagnosis and effective, justified solutions |
| Conclusion/reflection | 10% | Findings, methodology comparison, genuine learning and future application |
| Writing/references | 5% | Clear structure, accurate formatting and consistent Harvard references |

The lifecycle section must receive the greatest space and strongest evidence.

---

# 2. Course-content alignment

This section summarises the supplied module materials. Use it to align the report with taught content. It is not a substitute for authoritative technical references where current vendor behaviour matters.

## 2.1 Module framing and lifecycle

The module presents DevOps as collaboration between development and operations across the software lifecycle. Its emphasis is not merely installing tools; it is:

- shared responsibility;
- automation of repeatable work;
- shorter feedback cycles;
- frequent integration;
- consistent environments;
- reliable delivery;
- monitoring and continuous improvement.

The implementation report is organised around:

```text
Plan → Code → Build → Test → Release → Deploy → Operate → Monitor
```

The report should show how evidence flows between stages:

- requirements guide code;
- commits trigger automation;
- builds produce artefacts;
- tests/quality gates provide feedback;
- a versioned release is promoted;
- deployment is verified;
- operational metrics and recovery inform future work.

Common DevOps benefits discussed by the module:

- faster delivery;
- reduced manual error;
- repeatability;
- improved collaboration;
- earlier defect detection;
- traceability;
- easier recovery.

Common challenges:

- cultural silos;
- tool complexity;
- skills/training;
- legacy systems;
- security and credential handling;
- automation maintenance;
- balancing speed with control;
- cloud cost and operational complexity.

## 2.2 Week 1 — DevOps foundations and first Git workflow

Materials:

- `Module overview and Introduction to DevOps.pptx`
- `DevOps defined.docx`
- `Workshop1.docx`

Taught content:

- meaning and purpose of DevOps;
- development/operations collaboration;
- automation, feedback and continuous improvement;
- lifecycle/tool categories;
- version control as a DevOps foundation;
- high-level CI/CD introduction;
- Git, Jenkins, Docker, Kubernetes and Ansible as examples of tools serving different lifecycle roles.

Workshop practice:

- initialise a Git repository;
- configure Git identity;
- stage files;
- create meaningful commits;
- inspect history;
- connect a local repository to GitHub;
- push;
- create a feature branch;
- support independent changes.

Report connection:

- introduction should define DevOps culturally and technically;
- Code section should explain why version control enables traceability and automation;
- do not present Git as only online storage.

## 2.3 Week 2 — Git collaboration and integration

Materials:

- `week2.pptx`
- `worshop2.docx`

Taught content:

- repository, working tree, staging area and commit history;
- `status`, `diff` and `log`;
- branches and switching;
- merging;
- merge conflicts;
- remote repositories;
- clone, fetch, pull and push;
- team collaboration and review.

Report connection:

- explain small incremental commits and GitHub history;
- connect the Git commit to the Jenkins build and Docker tag;
- discuss branches as useful isolation with possible delayed-integration risk.

## 2.4 Week 3 — Docker fundamentals and Dockerfile

Materials:

- `week3.pptx`
- `Docker cheat sheet.docx`
- `workshop3 2627.docx`

Taught content:

- containerisation;
- image versus running container;
- Docker client, daemon and registry;
- Docker Hub;
- common image/container commands;
- ports;
- networks;
- volumes;
- Dockerfile as a repeatable image recipe;
- container use within CI/CD.

Provided-resource concepts:

- each Dockerfile instruction creates a layer;
- unchanged layers may be reused from the build cache;
- stable dependency instructions should normally precede frequently changing source;
- `.dockerignore` reduces context and accidental inclusion;
- image names contain registry/namespace/repository/tag;
- multi-stage builds separate build tooling from runtime content;
- smaller runtime images improve transfer speed and reduce attack surface;
- run as a non-root user where practical;
- do not pass secrets through Dockerfile `ARG`/layers.

Report connection:

- Build section should explain the multi-stage Maven/Quarkus Dockerfile;
- evaluate BuildKit cache mounts and non-root runtime;
- distinguish image creation from container operation.

## 2.5 Week 4 — Docker Compose and multi-container systems

Materials:

- `week3Ext Dcoker Compose.pptx`
- `Workshop_4 2627.odt`
- `Key benefits of Docker Compose.docx`

Workshop scenario:

- PHP/Apache application;
- MySQL database;
- Compose services;
- service-to-service networking;
- bind mounts;
- named volumes;
- persistent data;
- database testing.

Taught Compose model:

- services;
- networks;
- volumes;
- configuration;
- secrets;
- YAML;
- one shared application definition.

Current terminology:

- use `compose.yaml`;
- use `docker compose` (space);
- legacy `docker-compose` and versioned 2.x/3.x file formats should not be presented as current best practice;
- Compose is suitable for development, automated tests and single-host deployment;
- multi-host orchestration is a different concern.

Report connection:

- explain the local application/Prometheus/Grafana stack;
- explain the AWS per-host stack;
- evaluate persistence and networking;
- acknowledge that application data is in memory even though monitoring uses volumes.

## 2.6 Week 5 — Jenkins concepts and CI/CD automation

Materials:

- `week5 .pptx`
- `workshop52627_.odt`

Taught content:

- Jenkins controller and agents;
- jobs and workspaces;
- plugins;
- freestyle versus pipeline jobs;
- build/test/deploy automation;
- Jenkins in Docker;
- Jenkins interaction with Git and Docker;
- repeatable feedback.

Report connection:

- explain why Jenkins was selected;
- identify that coursework runs builds on the controller for simplicity;
- critically propose isolated/ephemeral agents as future work;
- describe plugins only where they affected behaviour, such as SSH Agent.

## 2.7 Week 6 — Jenkinsfile and pipeline-as-code

Materials:

- `week6.pptx`

Taught content:

- Jenkinsfile stored with source;
- Declarative Pipeline;
- `pipeline`, `agent`, `stages`, `stage`, `steps`;
- SCM checkout;
- build/test/deploy stage sequencing;
- Docker agents/execution concepts;
- GitHub webhook integration;
- troubleshooting pipeline failures.

Official Jenkins guidance:

- a Jenkinsfile should be version controlled;
- Declarative Pipeline is the preferred structured default;
- stages create visible feedback;
- credentials should be injected from Jenkins Credentials, not committed.

Report connection:

- pipeline-as-code should be central to Build/Test/Release/Deploy;
- mention versioned `Jenkinsfile` and separate `Jenkinsfile.rollback`;
- use stage evidence, not only configuration screenshots.

## 2.8 Week 7 — Event-driven CI and image publication

Materials:

- `week72627.pptx`
- `Worshop2627.docx`

Taught workflow:

```text
Developer push
→ GitHub webhook
→ ngrok tunnel
→ Jenkins Pipeline from SCM
→ Docker build
→ run/test
→ cleanup
→ Docker Hub publication
```

Workshop configuration:

- Pipeline script from SCM;
- public repository may use no checkout credential;
- `Jenkinsfile` path;
- GitHub hook trigger;
- ngrok public HTTPS endpoint ending `/github-webhook/`;
- automatic build after push;
- cleanup after success/failure;
- Docker Hub credentials protected in Jenkins.

Important distinction:

- Docker Hub publication is a release/delivery output;
- it is **not** cloud deployment;
- the report should show the transition from Week 7 release to Week 8 deployment.

Implementation mapping:

- GitHub webhook and ngrok trigger local Jenkins;
- Jenkins performs Maven tests, Buildx image build, smoke tests and Docker Hub push;
- `released-image.txt` preserves the exact tag.

## 2.9 Week 8 — Cloud deployment and AWS EC2

Materials:

- `week82627.pptx`

Taught content:

- deployment means making tested software available in a target environment;
- cloud deployment includes runtime, configuration, networking and verification;
- IaaS, PaaS and SaaS;
- AWS EC2 as IaaS;
- VM versus container;
- EC2 instance, AMI, instance type, region/AZ, EBS and key pair;
- public/private IP addresses;
- security groups;
- SSH;
- environment progression: development, testing, staging, production;
- promote the same image, changing configuration rather than rebuilding source;
- Docker Hub → EC2 pull/run;
- health verification and rollback planning.

CI/CD distinction:

- continuous integration: frequent integration/build/test;
- continuous delivery: verified release ready for controlled production;
- continuous deployment: accepted changes automatically enter production;
- production approval means the implementation is continuous delivery, not unrestricted continuous deployment.

Deployment strategies:

- **Recreate** — stop old, start new; simple but downtime possible;
- **Rolling** — gradually replace instances;
- **Blue–green** — maintain two environments and switch traffic;
- **Canary** — expose a small traffic proportion first;
- provided supplementary reading also describes shadow deployment, where mirrored traffic reaches a new version without affecting users.

Report connection:

- current single-instance Compose replacement is closest to recreate;
- compare it critically with alternatives;
- do not claim high availability.

## 2.10 Week 9 — Ansible deployment automation

Materials:

- `week9.pptx`
- `Workshop92627.docx`

Taught Ansible concepts:

- open-source, agentless automation;
- control node;
- managed nodes;
- SSH connectivity;
- inventory describes **where** automation runs;
- YAML playbook describes **what** state/tasks are applied;
- modules for packages/services/commands/files;
- `become: true` for administrative work;
- repeatable configuration;
- scalability across multiple servers.

Taught commands:

```text
ansible-playbook -i inventory.ini deploy.yml
ansible-playbook --check playbook.yml
ansible-playbook --syntax-check playbook.yml
```

Workshop prerequisites/topology:

- existing tested Docker Hub image;
- Jenkins Pipeline with Git and SSH Agent plugins;
- three Amazon Linux 2023 EC2 instances;
- same EC2 key pair;
- SSH username `ec2-user`;
- private key stored once in Jenkins;
- public IP may change after stop/start;
- SSH 22 restricted appropriately;
- application port exposed only to authorised sources.

Workshop Task 1:

- Jenkins connects directly to one EC2 instance;
- installs/enables Docker;
- pulls image;
- removes old container;
- starts new container;
- verifies running containers.

Workshop Task 2:

```text
Jenkins
  → public SSH → webserver2/control node
  → private SSH → webserver3 and webserver4/managed nodes
```

- control node installs Ansible;
- inventory uses managed-node private IPs;
- one playbook applies the same image/configuration to both nodes;
- Jenkins uses SSH agent forwarding;
- same EC2 key pair is used;
- Jenkins copies inventory/playbook and runs automation remotely.

Final implementation mapping:

- `dat6005-control` corresponds to `webserver2`;
- `dat6005-staging` corresponds to managed node 1;
- `dat6005-production` corresponds to managed node 2;
- the implementation extends the workshop by separating staging/production groups, adding approval, Quarkus health, Prometheus/Grafana and rollback.

## 2.11 Course security and operational principles

The course materials repeatedly require:

- credentials in Jenkins Credentials, not Jenkinsfile;
- private keys never uploaded to GitHub;
- ngrok token omitted from screenshots;
- secret files/configuration excluded from source control;
- SSH limited to trusted sources/security groups;
- database ports not unnecessarily exposed;
- versioned image tags;
- post-deployment checks;
- rollback planning;
- verification of current EC2 public addresses after restart.

The final report should connect these controls to actual implementation evidence.

## 2.12 Provided-resource synthesis and currentness

The supplied public resources reinforce:

- DevOps culture and feedback;
- CI/CD commit-to-deployment flow;
- Dockerfile/layers/cache/multi-stage builds;
- image build/tag/push;
- Compose model and benefits;
- Jenkins Pipeline;
- continuous delivery versus deployment;
- Ansible inventory/playbooks;
- deployment strategies.

Source hierarchy for the report:

1. academic literature for DevOps claims;
2. official vendor/project documentation for technical claims;
3. DAT6005 materials for taught workflow;
4. videos/blogs as secondary explanations.

Currentness warnings:

- old tutorials may use `docker-compose`; use `docker compose`;
- .NET 6 examples are end-of-support and irrelevant to this Java case study;
- old Jenkins 2.0/Freestyle tutorials should not override current Pipeline guidance;
- 2018 Jenkins-to-AKS material is conceptual only;
- old CentOS 7 cloud examples are unsupported;
- current implementation uses Amazon Linux 2023;
- Kubernetes was not implemented and should remain future/alternative discussion only.

## 2.13 Course-to-report mapping

| Course area | Report location | Implementation/evidence |
|---|---|---|
| DevOps culture/lifecycle | Introduction/conclusion | Overall argument and reflection |
| Git/GitHub | Code | Repository/history/webhook evidence |
| Docker/Dockerfile | Build | Multi-stage non-root image |
| Compose | Build/Operate | App + Prometheus + Grafana |
| Jenkinsfile | Build/Test/Release/Deploy | Stage view and code |
| Webhook/ngrok | Release/feedback | GitHub delivery and triggered build |
| Docker Hub | Release | Versioned image tag |
| EC2/security groups | Deploy | Three-instance AWS topology |
| Ansible | Deploy | Version, syntax, ping and play recaps |
| Staging/production | Deploy | Approval and same-image promotion |
| Health/monitoring | Operate/Monitor | Readiness, Prometheus and Grafana |
| Rollback | Deploy/Operate | Rollback job and evidence |

---

# 3. Current implementation summary to verify

Do not copy this section into the report without checking every fact in the repository.

## Confirmed identity and locations

| Item | Value |
|---|---|
| Student ID | `ST20313779` |
| Windows project path | `C:\Users\Admin123\Downloads\DAT6005` |
| GitHub repository | `https://github.com/jg2002-j/DAT6005` |
| GitHub username | `jg2002-j` |
| Git commit email | `jai.2002.gandhi@gmail.com` |
| Docker Hub repository | `jg2002/dat6005-study-planner` |
| Local Jenkins | `http://localhost:8081` |
| Local application | `http://localhost:8080` |
| Local Swagger UI | `http://localhost:8080/q/swagger-ui/` |
| Local Prometheus | `http://localhost:9090` |
| Local Grafana | `http://localhost:3001` |

## Application

Expected implementation:

- Java 21;
- Maven Wrapper;
- Quarkus 3.40 LTS line;
- Jakarta REST API;
- CDI service;
- Bean Validation;
- in-memory task data;
- SmallRye Health;
- Micrometer/Prometheus;
- SmallRye OpenAPI and Swagger UI;
- Quarkus fast-JAR.

Expected REST operations:

- create task;
- list tasks;
- get task;
- complete task;
- delete task;
- summary.

Expected operational endpoints:

- `/q/health/ready`;
- `/q/metrics`;
- `/q/openapi`;
- `/q/swagger-ui/`.

## Tests

Expected:

- six ordinary JVM unit tests;
- three packaged fast-JAR integration tests;
- Maven Surefire and Failsafe results;
- REST Assured;
- JaCoCo;
- 70% line-coverage gate.

Do not assume the current coverage percentage. Read the current JaCoCo report or rerun the build.

## CI/CD

Expected:

- GitHub source control;
- GitHub webhook through ngrok;
- Jenkins Multibranch Pipeline;
- root `Jenkinsfile`;
- Buildx container build;
- in-container smoke tests;
- Docker Hub version such as:

  ```text
  1.0.<Jenkins build>-<short commit>
  ```

- automatic CI/release for `main`;
- cloud deployment only when `DEPLOY_TO_AWS=true`;
- staging deployment;
- manual production approval;
- production deployment of the same image;
- separate `Jenkinsfile.rollback`.

## Cloud

Expected:

- personal AWS account funded by student credit;
- one Amazon Linux 2023 Ansible control node;
- one staging managed node;
- one production managed node;
- security-group separation;
- one EC2 key pair stored in Jenkins;
- pinned known-host files;
- private IPs for Ansible managed-node access;
- public addresses for Jenkins health verification/browser evidence.

## Monitoring

Expected:

- Prometheus;
- Grafana;
- Quarkus/JVM/HTTP metrics;
- custom task metrics;
- production Prometheus target evidence;
- production Grafana dashboard evidence.

## Recovery

Expected:

- separate Jenkins rollback job;
- explicit versioned rollback image;
- manual rollback confirmation;
- same Ansible playbook limited to production;
- readiness verification after rollback.

---

# 4. Repository inspection procedure

Start from:

```powershell
cd C:\Users\Admin123\Downloads\DAT6005
```

## 4.1 Inspect repository state and history

Run:

```powershell
git status
git remote -v
git log --oneline --decorate -20
git branch --show-current
```

Check:

- repository URL is correct;
- branch is `main` for release/deployment evidence;
- meaningful commits exist;
- generated targets, `.env`, keys and credentials are not committed.

Inspect:

```text
.gitignore
.dockerignore
```

## 4.2 Inspect Maven/Quarkus configuration

Read:

```text
pom.xml
.mvn\wrapper\maven-wrapper.properties
src\main\resources\application.properties
```

Verify:

- Java 21;
- actual Quarkus version;
- test dependencies;
- Surefire/Failsafe;
- JaCoCo report and threshold;
- OpenAPI, Swagger UI, health and metrics extensions;
- Maven Wrapper version/checksum.

## 4.3 Inspect application code

Read every source file under:

```text
src\main\java
```

Record:

- class responsibility;
- REST paths/methods/status codes;
- validation;
- in-memory state;
- custom metrics;
- exception handling;
- OpenAPI annotations.

Use exact symbol/file references in planning notes. Do not paste large code sections into the report.

## 4.4 Inspect tests

Read:

```text
src\test\java
```

Verify:

- number of unit tests;
- number of integration tests;
- exact behaviours asserted;
- health/metrics/OpenAPI/Swagger coverage;
- packaged fast-JAR integration-test strategy.

## 4.5 Validate the build

With the student's permission, run:

```powershell
.\mvnw.cmd -B -ntp clean verify
```

Confirm:

- `BUILD SUCCESS`;
- unit/failsafe counts;
- coverage gate;
- `target\quarkus-app`;
- `target\jacoco-report`;
- `target\openapi`.

Do not report old test counts or coverage if the current run differs.

## 4.6 Inspect containerisation

Read:

```text
Dockerfile
compose.yaml
.env.example
monitoring\prometheus.yml
monitoring\grafana
```

Verify:

- multi-stage build;
- Maven/BuildKit cache mounts;
- non-root runtime user;
- fast-JAR copy layout;
- health check;
- pinned Prometheus/Grafana images;
- host/container port mapping;
- volumes/networks;
- Prometheus target path;
- Grafana provisioning/dashboard queries.

Run only safe local validation:

```powershell
docker compose config
```

Do not expose `.env`.

## 4.7 Inspect Jenkins pipelines

Read:

```text
Jenkinsfile
Jenkinsfile.rollback
jenkins\Dockerfile
jenkins\compose.yaml
jenkins\plugins.txt
```

Map every stage:

- checkout;
- version;
- Maven build/test;
- image build;
- smoke test;
- Docker Hub release;
- deployment validation;
- control-node preparation;
- staging;
- approval;
- production;
- rollback.

Verify credential IDs referenced by code match the evidence/configuration:

- `dockerhub-credentials`;
- `grafana-admin-password`;
- `aws-ec2-ssh-key`;
- `aws-control-known-hosts`;
- `aws-managed-known-hosts`.

Do not ask to view secret values.

## 4.8 Inspect Ansible and AWS deployment configuration

Read:

```text
ansible\ansible.cfg
ansible\inventory.example.ini
ansible\deploy.yaml
deploy\compose.aws.yaml
```

Verify:

- Amazon Linux uses `ec2-user`;
- Docker installation uses `dnf`;
- Docker service is enabled;
- Compose plugin is pinned;
- deployment directories/configuration are created;
- Grafana password is supplied without logging;
- exact image is pulled;
- Compose is applied;
- readiness is polled;
- staging/production are separately limitable;
- private IP inventory is generated at runtime.

## 4.9 Do not rerun cloud deployment automatically

The AI may inspect Jenkins console output supplied by the student, but must not:

- start parameterised deployment;
- approve production;
- run rollback;
- stop/start/terminate EC2;
- change security groups;
- update credentials;

without explicit permission.

---

# 5. Evidence audit

Inventory the actual PNG files under:

```text
C:\Users\Admin123\Downloads\DAT6005\docs\evidence
```

Open each candidate image. Do not rely only on its filename.

## Captured evidence groups

Expected captured groups include:

- tool versions and Docker engine;
- VS Code extensions;
- Maven build, coverage and Quarkus outputs;
- Swagger UI and API execution;
- local Docker/Prometheus/Grafana;
- Jenkins configuration/plugins/credentials;
- GitHub repository/history/webhook;
- Jenkins stages/tests/coverage;
- Docker Hub release;
- AWS security groups;
- Ansible version/syntax/ping;
- staging deployment/health/Swagger;
- production approval/promotion/deployment/Swagger;
- running EC2 containers;
- rollback;
- production Prometheus;
- production Grafana.

Recently added:

```text
53-ec2-running-containers.png
58-rollback.png
59-production-prometheus-target-up.png
60-production-grafana-dashboard.png
```

## Evidence rules

For each selected screenshot, record:

| Field | Required information |
|---|---|
| Filename | Exact filename |
| Lifecycle stage | Plan, Code, Build, Test, Release, Deploy, Operate, Monitor or Recovery |
| Claim | What the image proves |
| Limit | What it does not prove |
| Report location | Section/subsection |
| Figure composition | Standalone or combined panel |
| Redaction | Required sensitive fields |

## Recommended main-body figures

Use approximately 13 combined figures:

1. solution/lifecycle architecture;
2. Swagger UI and API execution;
3. repository and commit history;
4. Maven/Jenkins tests and JaCoCo;
5. local Compose/Grafana metrics;
6. webhook-triggered Jenkins pipeline;
7. Docker Hub release and traceability;
8. AWS/security/Ansible architecture;
9. staging deployment and verification;
10. production approval and immutable promotion;
11. production Swagger and running containers;
12. production Prometheus/Grafana;
13. rollback/recovery.

Do not use every screenshot. Keep the rest as supporting evidence.

## Failure evidence

The student could not retain all failure screenshots. This does not prevent critical challenge analysis.

Support fixes using successful evidence:

- Buildx: Jenkins tools and successful stage view;
- smoke-test networking: successful full pipeline plus Jenkinsfile logic;
- SSH Agent plugin: installed-plugin evidence;
- Python/Ansible: control-node Ansible version;
- SSH/host keys: Jenkins credential IDs and Ansible ping;
- Grafana: working local and production dashboards.

Do not claim a failure screenshot exists.

---

# 6. Claim-verification matrix

Before updating the skeleton, create a working matrix:

| Planned report claim | Code/config evidence | Runtime/screenshot evidence | Course/academic source | Status |
|---|---|---|---|---|
| GitHub push automatically triggers Jenkins | Jenkins job/config cannot prove external delivery alone | Webhook 200 + Jenkins push cause | Week 7 | Verified/not verified |
| Nine automated tests run | Test source + Maven config | Maven/Jenkins test result | Brief testing requirement | Verified/not verified |
| Coverage gate blocks weak builds | `pom.xml` JaCoCo rule | Coverage report/build log | Quality-gate discussion | Verified/not verified |
| Same image reaches staging and production | Jenkinsfile uses `APP_IMAGE` | Two promotion screenshots | Week 8 | Verified/not verified |
| Ansible manages two private nodes | Inventory generation/playbook | Ansible ping/recaps | Week 9 | Verified/not verified |
| Production is monitored | Prometheus/Grafana config | Production target/dashboard | Operate/Monitor criterion | Verified/not verified |
| Rollback restores an earlier version | Rollback Jenkinsfile | `58-rollback.png` | Recovery requirement | Verified/not verified |

Any unsupported claim must be removed, qualified or marked as future work.

---

# 7. How to finalise the report skeleton

Update:

```text
DAT6005-WRIT1-report-skeleton.md
```

Do not replace it with a generic report.

## Section 1 — Introduction

Check that it plans:

- academically sourced DevOps definition;
- shared responsibility, automation and feedback;
- purpose and scope;
- lifecycle argument;
- CI/delivery/deployment distinction.

No screenshot is needed.

## Section 2 — Case study

Check:

- problem and rationale are proportionate;
- functional/non-functional requirements match actual code;
- Quarkus/Java/Maven choices are justified;
- limitations are acknowledged;
- architecture matches actual components.

Evidence:

- architecture diagram;
- Swagger UI/API execution.

## Section 3.1 — Plan

Ensure it covers:

- user stories;
- incremental task order;
- dependencies;
- risks and controls;
- AWS cost/security planning.

## Section 3.2 — Code

Ensure code claims match symbols.

Use:

- repository/commit evidence;
- one or two short code excerpts;
- explanation of Git exclusions and secret handling.

## Section 3.3 — Build

Verify:

- Maven Wrapper and Java versions;
- fast-JAR output;
- OpenAPI generation;
- multi-stage Dockerfile;
- BuildKit cache and non-root runtime.

## Section 3.4 — Test

Verify current counts and coverage.

Explain:

- ordinary unit tests;
- packaged integration tests;
- JaCoCo gate;
- Jenkins JUnit publishing;
- Docker smoke test;
- limitations.

## Section 3.5 — Release

Verify:

- actual release-tag format;
- Docker Hub evidence;
- commit/build/image traceability;
- only `main` publishes;
- same image is reused.

## Section 3.6 — Deploy

Ensure the plan covers:

- three EC2 roles;
- security groups/private networking;
- pinned host identities;
- Ansible control-node setup;
- dynamic inventory;
- staging;
- production approval;
- identical image promotion;
- deployment strategy limitations;
- rollback.

## Section 3.7 — Operate

Use:

- `52-production-swaggerui.png`;
- `53-ec2-running-containers.png`.

Discuss:

- restart policy;
- health;
- logs;
- image identification;
- in-memory data limitation;
- no high availability.

## Section 3.8 — Monitor

Use:

- `59-production-prometheus-target-up.png`;
- `60-production-grafana-dashboard.png`.

Discuss:

- scrape path/rate;
- custom metrics;
- dashboard;
- lack of alerts/central logs;
- future observability.

## Section 4 — Challenges

Do not list every error.

Select three or four varied challenges:

1. BuildKit/Buildx;
2. Jenkins sibling-container networking;
3. Amazon Linux Python/Ansible compatibility;
4. repeatable SSH/known-host management.

For each:

```text
symptom → diagnosis → alternatives → chosen fix → verified outcome → learning
```

Use successful corrective evidence where failure screenshots are unavailable.

## Section 5 — Conclusion/reflection

Require genuine student input for:

- changed understanding;
- most difficult concept;
- professional impact;
- future priorities.

Do not invent first-person experience.

---

# 8. Referencing review

Prefer:

- academic DevOps books/research;
- official Jenkins documentation;
- official Docker documentation;
- official Quarkus documentation;
- official Ansible documentation;
- official AWS EC2/Amazon Linux documentation;
- official Prometheus and Grafana documentation;
- DAT6005 lecture/workshop materials.

Use videos/blogs only as secondary learning resources.

Check:

- every externally sourced definition/claim has a citation;
- every reference is actually cited;
- access dates are consistent;
- Harvard style is consistent;
- diagrams adapted from sources are attributed;
- vendor documentation is not presented as academic research.

---

# 9. Academic-integrity and AI review

The brief places WRIT1 in the **AI acknowledged** category.

The final document must:

- be rewritten and understood by the student;
- acknowledge AI support truthfully;
- cite underlying sources rather than treating AI as factual authority;
- avoid fabricated tests, screenshots, results or reflection;
- contain only claims the student can explain in an interview.

Suggested acknowledgement must be edited to remain truthful:

> I used GitHub Copilot to support initial research organisation, generation and review of a case-study scaffold, troubleshooting, and structural review of the report plan. I inspected, tested and adapted the implementation, verified technical claims against cited sources and retained evidence, and rewrote the final submission in my own words. I remain responsible for the submitted implementation and analysis.

---

# 10. Required AI output

After review, provide:

## A. Verification summary

- what was inspected;
- commands run;
- tests/build result;
- evidence opened;
- any brief, code or evidence item unavailable.

## B. Claim issues

For every problem:

| Severity | Skeleton section | Unsupported/inaccurate claim | Evidence | Required change |
|---|---|---|---|---|

Use:

- **Critical** — fabricated/contradicted or exposes secrets;
- **High** — important rubric claim unsupported;
- **Medium** — incomplete analysis/evidence;
- **Low** — wording/formatting improvement.

## C. Updated writing plan

Update the skeleton with:

- paragraph-level instructions;
- verified code/config facts;
- selected figure names and locations;
- critical-evaluation prompts;
- word budget;
- reference needs;
- explicit personal-reflection prompts.

## D. Outstanding student actions

List only genuine gaps, such as:

- missing source;
- missing figure composition;
- reflection requiring personal wording;
- reference formatting;
- final Word/PDF formatting.

## E. Final rubric coverage matrix

| Rubric criterion | Planned sections | Evidence | Remaining risk |
|---|---|---|---|

---

# 11. Final quality checks

Before declaring the plan final, verify:

- all rubric areas are explicitly covered;
- lifecycle receives approximately 60% of the depth;
- every selected figure is readable and referenced;
- screenshots do not expose secrets;
- code claims match current files;
- test counts and coverage match current reports;
- Jenkins, not GitHub Actions, performs CI/CD;
- delivery/deployment terminology is correct;
- rollback uses a versioned previous image;
- challenges are genuine;
- reflection remains for the student;
- planned prose leaves space for captions/tables within 3,000 words;
- title page contains `ST20313779`;
- deadline is Friday 18 December 2026 at 4:00 pm;
- submission filename is `ST20313779 DAT6005 WRIT1.pdf`;
- AI use is acknowledged;
- final output is a PDF checked after export.
