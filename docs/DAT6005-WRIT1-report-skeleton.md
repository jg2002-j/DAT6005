# DAT6005 WRIT1 — DevOps Implementation Report Skeleton

> **Target:** 3,000-word equivalent.  
> **Prose target:** approximately 2,850 words, leaving roughly 150 words/equivalent for captions, tables and diagrams that may count under the brief.  
> Replace every bracketed instruction. Do not submit placeholder text.

## Title page

- Student ID: `ST20313779`
- Module: DAT6005
- Assessment: WRIT1 — DevOps Implementation Report
- Case study: Study Planner API
- Word count: enter the final Microsoft Word count after editing; target 3,000 words
- Submission deadline: Friday 18 December 2026 at 4:00 pm
- Submission filename: `ST20313779 DAT6005 WRIT1.pdf`

Do not include confidential credentials or unnecessary personal information.

## Contents

Generate this automatically in Word after applying heading styles.

## List of figures and tables

Use numbered captions and refer to every figure/table from the main text.

## Recommended main-body evidence set

The implementation plan lists all supporting screenshots. Use a smaller, readable set in the report:

| Suggested figure | Source evidence | Main claim |
|---|---|---|
| Figure 1 — solution/lifecycle architecture | Create from the final three-instance topology | Explains the complete system |
| Figure 2 — repository and commit history | `20-github-repository.png`, `21-github-commit-history.png` | Version-controlled incremental development |
| Figure 3 — Maven tests and coverage | `04-maven-build-success.png`, `05-jacoco-coverage.png` | Automated testing and quality gate |
| Figure 4 — Swagger UI case study | `07-swagger-ui.png`, `08-swagger-execute.png` | Working application functionality |
| Figure 5 — local monitored stack | `11-compose-services.png`, `13-prometheus-target-up.png`, `14-grafana-dashboard.png` | Containerised operation and monitoring |
| Figure 6 — event-driven trigger | `25-github-webhook-200.png`, `27-jenkins-github-trigger.png` | Git push automatically starts Jenkins |
| Figure 7 — CI and released image | `28-jenkins-stage-view.png`, `31-dockerhub-release-tag.png` | Automated build, test and release |
| Figure 8 — AWS topology/security | Create a topology diagram and combine it with `36-control-security-group.png`, `37-managed-security-group.png` | IaaS environments and network controls |
| Figure 9 — Ansible readiness | `41-ansible-version-control-node.png`, `42-ansible-syntax-check.png`, `43-ansible-ping.png` | Control/managed-node configuration |
| Figure 10 — staging deployment | `47-staging-ansible-recap.png`, `48-staging-health.png`, `48-staging-swaggerui.png` | Automated staging and verification |
| Figure 11 — controlled production promotion | `49-production-approval.png`, both `50-same-image-promotion-*.png` files, `51-production-ansible-recap.png` | Continuous delivery and immutable promotion |
| Figure 12 — production operation/monitoring | `52-production-swaggerui.png`, `53-ec2-running-containers.png`, `59-production-prometheus-target-up.png`, `60-production-grafana-dashboard.png` | Deployed functionality and feedback |
| Figure 13 — rollback | `55-previous-image-tag.png`, `57-rollback-ansible-recap.png`, `58-rollback-health-restored.png` | Automated recovery |
| Figure 14 — selected troubleshooting evidence | Select three or four files from `63-challenge-*` through `69-challenge-*` | Critical problem solving |

Combine related screenshots into labelled figures so they remain readable. Place extra evidence in your retained evidence folder, not automatically in an appendix.

Current status: Phases 1–10 are complete. Phase 11 rollback, final production monitoring and report assembly remain.

---

# 1. Introduction — approximately 200 words

## Purpose

Write a concise explanation of:

- what DevOps means;
- why collaboration, automation and feedback matter;
- the report's purpose;
- the chosen implementation;
- what will be evaluated.

Suggested structure:

1. Define DevOps using academic literature.
2. Explain the problem with development/operations silos.
3. State that the report evaluates a complete lifecycle for the Study Planner.
4. Preview Git, Jenkins, Maven, Docker, Ansible, AWS EC2, Prometheus and Grafana.

Critical point:

- Do not define DevOps as only tools or CI/CD.
- Distinguish continuous integration, continuous delivery and continuous deployment.

Possible sources:

- Kim et al., *The DevOps Handbook*.
- Forsgren, Humble and Kim, *Accelerate*.
- Jenkins Pipeline documentation.
- DAT6005 lecture material.

Support the definition and claims with Harvard citations from the books and authoritative technical documentation actually used.

---

# 2. Case-study overview — approximately 250 words

## 2.1 Problem and rationale

Explain:

- students need to track module tasks;
- the application is deliberately small;
- a small scope enables deeper lifecycle automation;
- why Java 21, Maven and Quarkus 3.40 LTS were selected;
- how Swagger UI makes the REST API testable and demonstrable.

## 2.2 Requirements

Include the following user stories in a table:

| ID | User story | Acceptance evidence |
|---|---|---|
| US1 | As a student, I want to create a study task. | Valid POST returns `201`. |
| US2 | As a student, I want to list tasks. | GET returns created tasks. |
| US3 | As a student, I want to complete a task. | PATCH changes completion status. |
| US4 | As a student, I want to delete a task. | DELETE returns `204`. |
| US5 | As a student, I want a summary. | Totals reflect task state. |
| US6 | As an operator, I want health and metrics. | Quarkus health and Prometheus endpoints respond. |
| US7 | As an API user, I want interactive documentation. | Swagger UI documents and invokes the REST operations. |

## 2.3 Architecture

Insert:

- application component diagram;
- lifecycle diagram showing GitHub → Jenkins → Docker Hub → AWS EC2;
- short explanation of staging and production.

Use:

- Figure 1: an application component diagram based on the Quarkus resource, service, health, metrics and Swagger UI;
- Figure 2: the final GitHub → Jenkins → Docker Hub → EC2 control node → staging/production architecture.

---

# 3. DevOps lifecycle implementation — approximately 1,800 words

This is worth 60%. Give it the most evidence and analysis.

## 3.1 Plan — approximately 180 words

Include:

- user stories and acceptance criteria;
- task breakdown;
- implementation order;
- simple timeline or Kanban screenshot;
- risk list.

Risks to discuss:

- cloud cost;
- credential exposure;
- webhook connectivity;
- deployment failure;
- monitoring overhead;
- limited time.

Explain how work was split into small, testable increments.

Evidence:

- a task-board or timeline screenshot captured during planning;
- a completed risks-and-mitigations table using the risks listed above.

## 3.2 Code — approximately 220 words

Explain:

- Java package structure;
- REST endpoints;
- validation;
- in-memory service;
- custom metrics;
- use of VS Code;
- Git repository and commit strategy.

Include only short, relevant excerpts:

- Jakarta REST resource endpoint;
- service method;
- validation record;
- metrics registration.

Critically justify in-memory storage:

- beneficial for a focused DevOps demonstration;
- data loss on restart is a known limitation;
- a persistent database is a future improvement.

Evaluate the API documentation decision:

- Swagger UI improves testability and demonstrability;
- it is included in production mode for coursework evidence;
- a real service should restrict, authenticate or disable public documentation according to its threat model.

Evidence:

- `20-github-repository.png`;
- `21-github-commit-history.png`;
- one short excerpt from `StudyTaskResource` or `StudyTaskService`.

## 3.3 Build — approximately 200 words

Explain:

- Maven Wrapper removes dependence on a global Maven installation;
- Java 21 and Maven Enforcer create a reproducible toolchain;
- Quarkus packaging produces a fast-JAR application directory;
- OpenAPI is generated during the Maven build;
- Jenkins runs Maven automatically;
- multi-stage Docker build separates build and runtime environments;
- Docker layer/cache ordering.

Evaluate:

- reproducibility benefits;
- repeated test execution in Jenkins and Docker builds;
- cost of longer builds;
- benefit of a smaller runtime image.

Evidence:

- `04-maven-build-success.png`;
- `06-quarkus-fast-jar.png`;
- `10-docker-image-build.png` and `12-docker-images.png`.

## 3.4 Test — approximately 250 words

Explain:

- service unit tests;
- plain JUnit service/resource unit tests;
- packaged fast-JAR integration tests using `@QuarkusIntegrationTest` and REST Assured;
- validation test;
- health, metrics, OpenAPI and Swagger UI tests;
- nine automated tests across unit and packaged integration phases;
- JaCoCo line coverage;
- 70% coverage gate;
- Jenkins JUnit publishing;
- container smoke test.

Demonstrate continuous feedback:

1. capture a deliberately failing test/build;
2. explain the cause;
3. fix it;
4. show the successful rerun.

Critically state:

- coverage measures execution, not correctness;
- a small test suite cannot prove all behaviour;
- production tests would need security, resilience and performance coverage.

Evidence:

- `29-jenkins-test-results.png`;
- `05-jacoco-coverage.png`;
- a combined failed/fixed Jenkins figure using `63-challenge-buildkit.png` or `64-challenge-smoke-network.png`;
- a short excerpt from `StudyTaskServiceTest` or `StudyTaskResourceIT`.

## 3.5 Release — approximately 200 words

Explain:

- Jenkins creates a traceable version such as `1.0.12-a1b2c3d4`, combining build 12 and a shortened commit;
- the Maven project version is updated in the workspace;
- Docker image receives the same version;
- image is pushed to Docker Hub;
- Git commit provides source traceability;
- only `main` publishes a release.

Clarify:

- continuous delivery keeps the release ready;
- production still requires approval;
- therefore this is not unrestricted continuous deployment.

Discuss immutable promotion:

- staging and production use the same image tag;
- rebuilding separately would introduce uncertainty.

Evidence:

- `31-dockerhub-release-tag.png`;
- `50-same-image-promotion-staging.png`;
- `50-same-image-promotion-production.png`;
- a completed table recording the actual commit, Jenkins build, image and environments.

## 3.6 Deploy — approximately 300 words

Explain:

- personal AWS account funded by USD 100 student credit;
- Amazon Linux 2023 control, staging and production EC2 instances;
- the first EC2 instance as the Ansible control node and the other two as managed nodes;
- Jenkins SSH credential;
- Ansible inventory/host parameters;
- playbook tasks;
- Docker installation;
- configuration copy;
- image pull;
- Compose update;
- health verification;
- manual production approval.

Explain why AWS account credentials were not embedded in Jenkins: the instances were created through the AWS Console and subsequent deployment used one Jenkins-managed EC2 SSH key with agent forwarding and pinned host keys.

Explain the webhook:

- GitHub push event;
- temporary ngrok endpoint;
- Jenkins build starts automatically.

Evaluate deployment strategy:

- current Compose update resembles recreate/rolling at container level;
- downtime and single-instance limitations;
- compare with blue-green or canary;
- explain why the simpler approach is proportionate.

Evaluate personal-account constraints such as finite student credit, delayed billing data, changing public IP addresses and the need to stop/terminate unused instances.

Include rollback:

- a separate version-controlled `Jenkinsfile.rollback`;
- a dedicated Jenkins rollback job using Pipeline script from SCM;
- validation that the target belongs to `jg2002/dat6005-study-planner` and is not `latest`;
- manual confirmation of the exact rollback image;
- reuse of the production Ansible inventory/playbook with `--limit production`;
- the previous image tag;
- readiness verification and measured recovery time;
- restoration of the preferred release after evidence collection.

Evidence:

- `25-github-webhook-200.png`;
- `43-ansible-ping.png` and `47-staging-ansible-recap.png`;
- `49-production-approval.png`;
- both `50-same-image-promotion-*.png` files and `51-production-ansible-recap.png`;
- `57-rollback-ansible-recap.png` and `58-rollback-health-restored.png`.

## 3.7 Operate — approximately 220 words

Explain:

- Docker restart policy;
- health check;
- container status;
- logs;
- graceful shutdown;
- version identification;
- routine maintenance.

Provide a small operational runbook:

| Situation | Diagnostic command | Response |
|---|---|---|
| Application unavailable | `docker compose ps` | Check health and restart history. |
| Application error | `docker compose logs study-planner` | Identify failure and preserve evidence. |
| Failed new version | Check image and health | Redeploy previous tag. |
| Low disk space | `docker system df` | Remove unused images carefully. |

Critically evaluate:

- automatic restart can mask recurring faults;
- logs are local rather than centralised;
- no high availability;
- SSH and exposed ports require strict firewall rules.

Evidence:

- outstanding `53-ec2-running-containers.png`;
- a short sanitised production container-log excerpt;
- `52-production-swaggerui.png` as evidence that the operational API documentation is available.

## 3.8 Monitor — approximately 230 words

Explain:

- SmallRye Health readiness;
- Prometheus scrape configuration;
- Grafana provisioning;
- HTTP request rate;
- JVM memory;
- task totals;
- target status.

Perform and record a simple experiment:

1. observe the idle baseline;
2. send repeated API requests;
3. create and complete tasks;
4. show metrics changing;
5. stop the application briefly;
6. show Prometheus `up` change;
7. restore service.

Critically evaluate:

- dashboard proves visibility but not a complete observability strategy;
- no alert notification channel;
- seven-day local retention;
- per-VM monitoring is not centralised;
- useful future work includes alerts, central logs and distributed traces.

Evidence:

- `13-prometheus-target-up.png` for the local baseline;
- `14-grafana-dashboard.png` and `15-metrics-after-traffic.png` for local monitoring;
- outstanding `59-production-prometheus-target-up.png`;
- outstanding `60-production-grafana-dashboard.png` and `61-production-metrics-after-traffic.png`;
- optional `62-production-monitoring-recovery.png`.

---

# 4. Challenges and solutions — approximately 300 words

Use a structured table before detailed analysis:

| Challenge | Cause | Investigation | Solution | Evidence/learning |
|---|---|---|---|---|
| Docker engine unavailable initially | Docker Desktop stopped | Client existed but API failed | Start engine and verify server | `02-docker-engine-running.png` supports the resolved state |
| Grafana image could not be pulled | Requested `13.4.0` tag did not exist | Compared Compose output with registry tags | Pin verified `13.3.2` release | Include the sanitised failed/passed pull output if retained |
| Grafana returned an empty response | Host port was mapped to container port 3001 although Grafana listened on 3000 | Compared `docker compose ps` with Grafana logs | Map host 3001 to container 3000 | Optional backfill `70-challenge-grafana-port.png` |
| Jenkins image build failed | BuildKit cache mounts were sent to the legacy builder | Read the Docker error and inspected the Jenkins Docker CLI plugins | Add Buildx and use `docker buildx build --load` | Backfill `63-challenge-buildkit.png` |
| Jenkins smoke test timed out | `localhost` inside Jenkins referred to Jenkins while the application was a sibling container | Compared the successful container ID with repeated failed requests | Poll Docker health and check endpoints through `docker exec` | Backfill `64-challenge-smoke-network.png` |
| GitHub could not initially trigger useful work | A webhook cannot create a Jenkins job | Checked webhook delivery and Jenkins job configuration | Create/scan the Multibranch Pipeline before retesting | `25-github-webhook-200.png` and `27-jenkins-github-trigger.png` |
| AWS stages could not call `sshagent` | The Jenkins SSH Agent plugin was not installed | Jenkins reported that the pipeline DSL method did not exist | Install/enable the SSH Agent plugin | Backfill `65-challenge-ssh-agent-plugin.png` |
| Ansible installation failed | Amazon Linux system Python 3.9 was below the selected Ansible requirement | `pip` listed incompatible Python requirements | Install isolated Python 3.13 and Ansible Core 2.22.1 | Backfill `66-challenge-ansible-python.png`; successful state in `41-ansible-version-control-node.png` |
| Managed host-key upload failed on repeat run | A previous secret-file copy had restrictive permissions | First transfer succeeded; later SCP returned permission denied | Upload to a unique build-number path, then atomically replace and `chmod 600` | Backfill `67-challenge-known-host-permission.png` |
| Control-node SSH suddenly failed | EC2 public IPv4 changed after stop/start while Jenkins retained the old pinned host entry | Compared the old/new public address and SSH verification error | Verify the new fingerprint and update `aws-control-known-hosts` | Backfill `68-challenge-host-key-change.png` |
| Grafana password validation failed | The initial secret `grafana` was fewer than 12 characters | Ansible assertion showed the failed length policy | Generate and store a stronger secret-text credential | Backfill `69-challenge-grafana-password.png` |

Select three or four challenges that cover different parts of the lifecycle. Strong choices are BuildKit, sibling-container networking, Python/Ansible compatibility and repeatable SSH host-key management.

For each selected challenge:

1. describe the observed symptom;
2. show evidence-based diagnosis;
3. explain alternative solutions considered;
4. justify the selected solution;
5. state the verified outcome;
6. explain what was learned.

Do not invent failures or results.

---

# 5. Conclusion and personal reflection — approximately 300 words

## 5.1 Findings

Summarise whether the implementation met each lifecycle goal.

Avoid repeating every tool. Focus on:

- automation and feedback;
- traceability;
- repeatability;
- controlled promotion;
- operational visibility.

## 5.2 Comparison with other approaches

Compare:

- traditional development-to-operations handover;
- Waterfall release batches;
- Agile iteration without integrated operations;
- DevOps as an extension that joins development, delivery and operation.

Do not claim that DevOps replaces Agile; explain how they complement one another.

## 5.3 Personal learning

Use a reflective structure:

- initial understanding;
- most difficult concept;
- action taken;
- changed understanding;
- impact on professional practice.

Connect this with the earlier PRES1 learning, but **do not reuse submitted wording** without authorisation.

## 5.4 Future improvements

Prioritise:

1. persistent database;
2. application authentication;
3. centralised logs and alerts;
4. infrastructure as code for AWS;
5. isolated ephemeral Jenkins agents;
6. vulnerability scanning and software bill of materials;
7. blue-green or canary deployment;
8. Kubernetes only if justified by scale and confirmed module expectations.

End with a clear statement about how the project demonstrated the assessed learning outcomes.

---

# References

Use Cardiff Met Harvard style and verify with Cite Them Right.

Minimum source groups:

- academic DevOps literature;
- official Jenkins documentation;
- official Docker documentation;
- official Quarkus documentation;
- official Ansible documentation;
- official AWS EC2 documentation;
- official Prometheus and Grafana documentation;
- DAT6005 module materials.

Avoid relying mainly on Medium posts or YouTube videos. Use those as supporting learning resources and cite authoritative sources for technical claims.

Reference-format examples to verify against Cite Them Right:

- Jenkins (n.d.) *Pipeline*. Available at: https://www.jenkins.io/doc/book/pipeline/ (Accessed: 1 December 2026).
- Quarkus (n.d.) *Using OpenAPI and Swagger UI*. Available at: https://quarkus.io/guides/openapi-swaggerui/ (Accessed: 1 December 2026).
- Forsgren, N., Humble, J. and Kim, G. (2018) *Accelerate: The science of lean software and DevOps*. Portland, OR: IT Revolution.

---

# Appendices

Appendices do not replace evidence required in the main body.

Possible appendices:

- complete Jenkinsfile;
- complete Ansible playbook;
- selected Docker/Compose configuration;
- test-output detail;
- deployment runbook;
- optional video link;
- AI-use acknowledgement.

## AI-use acknowledgement

Confirm the exact required wording with the module leader. A truthful starting structure is:

> I used GitHub Copilot to support initial research organisation, generation of a case-study scaffold, and structural review. I reviewed, tested and adapted the resulting code and text, verified claims against cited sources, and rewrote the final submission in my own words. I remain responsible for the submitted implementation and analysis.

Do not use this unchanged if it does not accurately describe the final work.

---

# Final first-class checklist

- [ ] Introduction defines DevOps and clearly states report objectives.
- [ ] Case-study requirements and selection rationale are explicit.
- [ ] Every lifecycle stage contains implementation evidence and evaluation.
- [ ] GitHub push triggers Jenkins automatically.
- [ ] Jenkins—not GitHub Actions—performs CI/CD.
- [ ] Tests, coverage, image smoke test and health verification are automated.
- [ ] One versioned image is promoted through staging and production.
- [ ] Ansible deployment and rollback are demonstrated.
- [ ] Monitoring shows both normal operation and failure/recovery.
- [ ] Challenges are genuine and solutions are critically justified.
- [ ] Reflection explains changed understanding and professional impact.
- [ ] Limitations and future improvements are prioritised.
- [ ] All figures are numbered, explained and readable.
- [ ] Secrets and personal/cloud identifiers are redacted.
- [ ] Harvard citations are consistent.
- [ ] Word count is checked.
- [ ] AI use is accurately acknowledged.
- [ ] PDF opens correctly after export.
