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
- Submission deadline: Friday, 18 December 2026, 4:00 PM
- Submission filename: `ST20313779 DAT6005 WRIT1.pdf`

Do not include confidential credentials or unnecessary personal information.

## Contents

Generate this automatically in Word after applying heading styles.

## List of figures and tables

Use numbered captions and refer to every figure/table from the main text.

## Recommended main-body evidence set

The implementation plan lists all supporting screenshots. Use the smaller set below in the report and retain all other screenshots as supporting evidence.

| Suggested figure | Source evidence | Main claim |
|---|---|---|
| Figure 1 — solution/lifecycle architecture | Create from the final GitHub/Jenkins/Docker Hub/three-EC2 topology | Explains the complete system |
| Figure 2 — case-study API | Combine `07-swagger-ui.png` and `08-swagger-execute.png` | Working functionality and generated API documentation |
| Figure 3 — source control | Combine `20-github-repository.png` and `21-github-commit-history.png` | Version-controlled incremental development |
| Figure 4 — automated tests and coverage | Combine `04-maven-build-success.png`, `05-jacoco-coverage.png` and `29-jenkins-test-results.png` | Local and CI quality evidence |
| Figure 5 — local container operation | Combine `11-compose-services.png`, `14-grafana-dashboard.png` and `15-metrics-after-traffic.png` | Containerisation and local feedback |
| Figure 6 — event-driven CI | Combine `25-github-webhook-200.png`, `27-jenkins-github-trigger.png` and `28-jenkins-stage-view.png` | Git push automatically starts Jenkins |
| Figure 7 — released artefact | `31-dockerhub-release-tag.png` plus a small traceability table | Versioned Docker Hub release and commit/build traceability |
| Figure 8 — AWS and Ansible architecture | Create a topology diagram and combine `36-control-security-group.png`, `37-managed-security-group.png` and `43-ansible-ping.png` | IaaS security and control/managed-node connectivity; retain operational identifiers if useful and permitted for this confidential submission |
| Figure 9 — staging deployment | Combine `47-staging-ansible-recap.png`, `48-staging-health.png` and `48-staging-swaggerui.png` | Automated staging and verification |
| Figure 10 — controlled production promotion | Combine `49-production-approval.png`, both `50-same-image-promotion-*.png` files and `51-production-ansible-recap.png` | Continuous delivery and promotion of the same versioned image tag; do not call the tag immutable unless digest-based identity is also verified |
| Figure 11 — production operation | Combine `52-production-swaggerui.png` and `53-ec2-running-containers.png` | Deployed functionality and running services |
| Figure 12 — production monitoring | Combine `59-production-prometheus-target-up.png` and `60-production-grafana-dashboard.png` | Cloud health and operational feedback |
| Figure 13 — rollback and recovery | `58-rollback.png`; add the archived rollback image/health result and elapsed-time data only if actually available | A successful rollback pipeline is evidenced; the screenshot alone does not establish recovery duration or show the health response |

Combine related screenshots into labelled figures so they remain readable. Place extra evidence in your retained evidence folder, not automatically in an appendix.

Because the report is a confidential coursework submission, operational hostnames, IP addresses, security-group details and instance identifiers may remain where they help explain the implementation and are permitted by university policy. Do not include passwords, tokens, private keys, secret-text values or other credential values in screenshots or code excerpts; credential IDs alone are acceptable. Avoid including unnecessary account details, and check composites for accidental credential exposure.

Current status: implementation, production monitoring and a successful rollback run have evidence. The report, figure composition, references, final filename, Word/PDF formatting and final validation remain.

## Final report argument

The report should make one connected argument:

> A small Quarkus API was moved through a traceable DevOps lifecycle in which GitHub events triggered Jenkins, automated tests and coverage gates created quality feedback, Docker produced a versioned artefact, Ansible promoted the same versioned image tag through AWS staging and production, and Prometheus/Grafana plus rollback provided operational feedback and recovery.

Do not describe a Docker Hub tag as technically immutable: the pipeline reuses the same versioned tag, but the repository does not enforce digest-pinned promotion or prevent a tag from being overwritten.

Each section should advance that argument rather than describe tools independently.

## Section-by-section writing map

| Section | Approximate words | Paragraph sequence | Main evidence |
|---|---:|---|---|
| 1. Introduction | 200 | DevOps definition → collaboration/feedback → report aim and scope | No screenshot required |
| 2. Case study | 250 | Student problem → functional/non-functional requirements → technology/scope rationale | Figures 1–2 |
| 3.1 Plan | 180 | User stories → task sequence → risks/controls | User-story and risk tables |
| 3.2 Code | 220 | Architecture/package structure → REST/validation/metrics → Git workflow → limitations | Figure 3 and short code excerpts |
| 3.3 Build | 200 | Maven Wrapper/toolchain → Quarkus fast-JAR/OpenAPI → multi-stage Docker/BuildKit | Build portion of Figure 4 and selected Dockerfile excerpt |
| 3.4 Test | 250 | Unit tests → packaged integration tests → coverage gate → Jenkins/container smoke test → limitations | Figure 4 |
| 3.5 Release | 200 | Jenkins version → Docker Hub tag → commit/image traceability → delivery versus deployment | Figures 6–7 |
| 3.6 Deploy | 300 | AWS topology/security → Ansible preparation → staging → approval → production → rollback | Figures 8–10 and 13 |
| 3.7 Operate | 220 | Container restart/health/logs → runbook → production state → operational limitations | Figure 11 |
| 3.8 Monitor | 230 | Prometheus target/metrics → Grafana dashboard → traffic experiment → limitations/improvements | Figure 12 |
| 4. Challenges | 300 | Compact challenge table → three or four deeper cause/solution/learning analyses | Refer to successful corrective evidence; failure screenshots are not required |
| 5. Conclusion/reflection | 300 | Lifecycle findings → methodology comparison → personal learning → prioritised improvements | No new evidence |

This totals approximately 2,850 words, leaving space for captions, tables and diagrams within the 3,000-word-equivalent limit.

---

# 1. Introduction — approximately 200 words

## Purpose

Write two concise paragraphs.

**Paragraph 1 — concept and relevance**

- Define DevOps as a cultural and technical approach joining development and operations.
- Explain shared responsibility, automation, frequent integration and rapid feedback.
- State that DevOps aims to improve delivery speed and reliability rather than merely adding tools.
- Support these claims with academic literature rather than YouTube/blog definitions.

**Paragraph 2 — report aim and argument**

- State that the report evaluates implementation of the complete lifecycle for the Study Planner API.
- Name GitHub, Jenkins, Maven, Quarkus, Docker, Docker Hub, AWS EC2, Ansible, Prometheus and Grafana once.
- Explain that the evaluation focuses on automation, traceability, controlled promotion, operational feedback, recovery and limitations.
- End with a sentence previewing the report structure.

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

Write one paragraph covering:

- the problem: students need to create, review, complete and delete module tasks;
- why an API was appropriate for repeatable automated tests and container deployment;
- why the deliberately small in-memory scope allowed more effort on CI/CD, cloud delivery and monitoring;
- Java 21 as the LTS runtime used by the build;
- Maven Wrapper, which downloads Maven 3.9.16, for builds without a global Maven installation;
- Quarkus 3.40.1.2 for Jakarta REST, fast-JAR packaging, health, metrics and OpenAPI; do not call this version LTS without checking an authoritative Quarkus source;
- Swagger UI for interactive demonstration and evidence.

End by acknowledging that in-memory persistence and absent authentication are intentional limitations, not production recommendations.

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

After the table, add a short paragraph identifying non-functional requirements:

- automated repeatable builds;
- at least 70% line coverage;
- versioned container images;
- health verification after deployment;
- credentials outside source control;
- monitoring and rollback.

## 2.3 Architecture

Insert Figure 1 and explain it in one paragraph:

- GitHub stores source and emits push events;
- ngrok forwards webhooks to local Jenkins;
- Jenkins builds/tests/releases;
- Docker Hub stores the versioned image;
- Jenkins reaches an Amazon Linux control node;
- Ansible uses private IPs to manage staging and production;
- Prometheus and Grafana run beside the application on each managed node.

Then insert Figure 2 and briefly describe the user-facing REST operations and generated Swagger UI.

Use Figure 1 for the end-to-end lifecycle architecture (GitHub/webhook → Jenkins → Docker Hub → Ansible control node → staging/production, with monitoring). Use Figure 2 for the API itself by combining the Swagger UI and API-execution screenshots. If a separate component diagram is useful, label it as a new figure and update all numbering consistently.

---

# 3. DevOps lifecycle implementation — approximately 1,800 words

This is worth 60%. Give it the most evidence and analysis.

## 3.1 Plan — approximately 180 words

Write two paragraphs.

**Paragraph 1 — incremental plan**

- Refer back to the user stories and acceptance criteria.
- Explain the implementation order: application → tests → Docker → local monitoring → Jenkins/webhook → Docker Hub → AWS/Ansible → production monitoring → rollback.
- Explain that each increment produced verifiable evidence before the next dependency was introduced.

**Paragraph 2 — risks and controls**

- credential exposure;
- webhook connectivity;
- deployment failure;
- host-key and network configuration;
- monitoring overhead;
- limited time.

Present these in a compact risk table with likelihood/impact/control. Prioritise technical risks and mitigations: restricted security groups, Jenkins Credentials, pinned host keys, webhook reachability, deployment failure, manual production approval and a versioned rollback image. The evidence folder contains no task-board/timeline screenshot, so use a concise plan table or a clearly labelled retrospective timeline rather than implying a contemporaneous task-board capture exists.

Evidence:

- a completed risks-and-mitigations table using the risks listed above;
- optionally, a concise timeline reconstructed from the implementation plan and Git history, explicitly labelled retrospective if it was not recorded contemporaneously.

## 3.2 Code — approximately 220 words

Write three short paragraphs.

**Paragraph 1 — application structure**

- Describe `StudyTaskResource`, `StudyTaskService`, request/response records and exception mapper.
- Explain Jakarta REST, CDI and Bean Validation responsibilities.
- Mention SmallRye OpenAPI annotations and generated Swagger UI.

**Paragraph 2 — operational code**

- Explain `/q/health/ready`, `/q/metrics` and the custom task counters/gauge.
- Include one short code excerpt showing either metric registration or a representative REST endpoint.

**Paragraph 3 — source control and scope**

- Explain VS Code use, the GitHub repository and incremental commit history using Figure 3.
- Explain why real values such as credentials, `.env`, private keys and runtime inventory were excluded from Git.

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

Write two paragraphs.

**Paragraph 1 — Maven/Quarkus build**

- Explain that the Maven Wrapper downloads Maven 3.9.16 (the wrapper scripts are version 3.3.4), Java 21 is enforced, and `clean verify` runs the build and tests.
- Explain Quarkus fast-JAR output and generated OpenAPI artefacts.
- State that the same command runs locally and in Jenkins.

**Paragraph 2 — container build**

- Explain the multi-stage Dockerfile: Maven build stage and non-root Java runtime stage.
- Explain BuildKit dependency caching and `docker buildx build --load`.
- Explain why the image label includes the release version.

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

Write three paragraphs.

**Paragraph 1 — test layers**

- Explain six plain JUnit service/resource unit tests and three packaged fast-JAR integration tests using `@QuarkusIntegrationTest` and REST Assured.
- The clean verification run on 3 December 2026 passed all nine tests; current JaCoCo output is 94.52% line coverage (69/73 lines) and 80% branch coverage (8/10 branches), against the 70% line gate.
- Distinguish the suites: unit tests cover service/resource behaviour, summary and not-found mapping; packaged integration tests cover the HTTP lifecycle, validation, health, metrics, OpenAPI and Swagger UI.

**Paragraph 2 — automated evidence**

- Explain JaCoCo, the 70% line-coverage gate and the current measured coverage. The older `05-jacoco-coverage.png` rounds line coverage to 95%; use the exact report value or capture a fresh view if showing the exact percentage.
- Explain Jenkins JUnit publishing and archived reports.
- Explain the image smoke test using Docker health plus `docker exec` endpoint checks.

**Paragraph 3 — evaluation**

- Coverage measures execution, not correctness.
- Nine tests are proportionate to the case study but do not cover security, load, resilience or persistent data.
- Explain why failed builds stop release/deployment.

Evidence:

- The existing Jenkins dashboard evidence shows a six-test trend, while the current local verification run reports nine tests; check the detail in `29-jenkins-test-results.png` and capture a fresh Jenkins result if it does not include the Failsafe suite.
- `05-jacoco-coverage.png`;
- `46-complete-jenkins-stage-view.png` for the successful pipeline;
- current Surefire and Failsafe reports (`target/surefire-reports` and `target/failsafe-reports`) or a fresh Jenkins result capture that visibly includes both suites;
- a short excerpt from `StudyTaskServiceTest` or `StudyTaskResourceIT`.

## 3.5 Release — approximately 200 words

Write two paragraphs.

**Paragraph 1 — traceable release**

- Explain the `1.0.<Jenkins build>-<short commit>` version format.
- Explain how Jenkins updates the Maven workspace version, tags the image and publishes it to `jg2002/dat6005-study-planner`.
- Use Figure 7 and a small traceability table containing commit, build and image.
- State that only `main` publishes.

**Paragraph 2 — delivery model**

- Distinguish continuous integration, continuous delivery and continuous deployment.
- Explain that the release is available automatically, staging deployment is automated, and production requires approval.
- Explain why staging and production receive the same versioned image tag rather than separate rebuilds. State that this demonstrates tag-level promotion; note that a tag is mutable and the pipeline does not pin the deployment by image digest.
- Evaluate Docker Hub as suitable for coursework but less controlled than a private scanned/signed registry.

Evidence:

- `31-dockerhub-release-tag.png`;
- `50-same-image-promotion-staging.png`;
- `50-same-image-promotion-production.png`;
- a completed table recording the actual commit, Jenkins build, image and environments.

## 3.6 Deploy — approximately 300 words

Write four compact paragraphs.

**Paragraph 1 — AWS architecture and security**

- Explain the three Amazon Linux 2023 EC2 roles.
- Identify control, staging and production roles.
- Describe the security-group rules as shown in the evidence, after verifying the actual source ranges; do not claim access is restricted to authorised IPs unless the screenshots/configuration support that claim.
- Refer to Figure 8.

**Paragraph 2 — Ansible preparation**

- Explain Jenkins Credentials, SSH-agent forwarding and pinned known-host files.
- State why AWS account credentials were not embedded in Jenkins.
- Explain the dynamic inventory using managed-node private IPs.
- Explain Python 3.13/Ansible Core on the control node, syntax check and Ansible ping.

**Paragraph 3 — promotion**

- Explain playbook tasks: Docker/Compose installation, configuration transfer, image pull, Compose update and readiness check.
- Use Figure 9 for staging.
- Explain the production input gate and same-tag promotion using Figure 10; do not claim cryptographic or registry-enforced immutability.
- Characterise the current single-container update as a recreate-style deployment with possible downtime; contrast it briefly with rolling, blue-green and canary approaches.

**Paragraph 4 — rollback and constraints**

- Explain the version-controlled `Jenkinsfile.rollback` and dedicated Pipeline-from-SCM job.
- Explain that rollback rejects `latest`, requires a versioned image and confirmation, reuses the playbook with `--limit production`, and performs an external readiness request.
- Refer to Figure 13. The existing screenshot shows a successful rollback stage and target tag, but does not show the archived health body or elapsed recovery time. Include those results only after checking the actual Jenkins artifacts/logs; otherwise omit recovery-duration claims.
- Evaluate changing public IPs and pinned-host maintenance, private-network connectivity, single-instance environments, possible downtime during recreation, and the lack of high availability.

Evidence:

- `25-github-webhook-200.png`;
- `43-ansible-ping.png` and `47-staging-ansible-recap.png`;
- `49-production-approval.png`;
- both `50-same-image-promotion-*.png` files and `51-production-ansible-recap.png`;
- `58-rollback.png`.

## 3.7 Operate — approximately 220 words

Write two paragraphs plus the compact runbook.

**Paragraph 1 — operational controls**

- Explain `restart: unless-stopped`, Docker health, Quarkus readiness and graceful shutdown.
- Use Figure 11 to show the production Swagger UI and three running containers. The public host address may remain if it helps verify deployment and university policy permits it; ensure no credentials are visible.
- Explain how `docker inspect` identifies the deployed image and how Compose/log commands support diagnosis.

**Paragraph 2 — evaluation**

- Explain that automatic restart can mask repeated faults.
- Explain that logs are local, there is no load balancer/high availability and data is in memory.
- Explain the effect of container recreation on task data.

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

- `53-ec2-running-containers.png`;
- a short sanitised production container-log excerpt;
- `52-production-swaggerui.png` as evidence that the operational API documentation is available.

## 3.8 Monitor — approximately 230 words

Write two paragraphs.

**Paragraph 1 — monitoring implementation**

- Explain Prometheus scraping `/q/metrics` every 15 seconds.
- Explain the provisioned Grafana data source/dashboard.
- Identify target status, HTTP request rate, JVM memory and custom task metrics.
- Use Figure 12 to show the production target and dashboard. The public host address and other operational identifiers may remain if useful and permitted for this confidential submission; ensure no credentials are visible.
- Explain that local evidence first validated the design before cloud deployment.

**Paragraph 2 — evaluation**

- Explain that dashboards provide visibility but not automatic remediation.
- State that no alert channel or central log aggregation was implemented.
- Discuss seven-day retention and duplicated per-environment monitoring.
- Propose alerts, centralised logs/traces and service-level objectives as future work.
- If the optional stop/restart experiment was not performed, do not claim that it was.

Evidence:

- `13-prometheus-target-up.png` for the local baseline;
- `14-grafana-dashboard.png` and `15-metrics-after-traffic.png` for local monitoring;
- `59-production-prometheus-target-up.png`;
- `60-production-grafana-dashboard.png`;
- optional `61-production-metrics-after-traffic.png` if collected;
- optional `62-production-monitoring-recovery.png`.

---

# 4. Challenges and solutions — approximately 300 words

Use only challenges that the student personally confirms occurred. The current successful configuration and screenshots can support the chosen fixes/outcomes, but do not independently establish that each earlier failure happened. No failure screenshots are present in the evidence folder; do not imply otherwise.

Use a structured table before detailed analysis:

| Challenge | Cause | Investigation | Solution | Evidence/learning |
|---|---|---|---|---|
| Docker engine unavailable initially | Docker Desktop stopped | Client existed but API failed | Start engine and verify server | `02-docker-engine-running.png` supports the resolved state |
| Grafana image could not be pulled | Requested `13.4.0` tag did not exist | Compared Compose output with registry tags | Pin verified `13.3.2` release | Include the sanitised failed/passed pull output if retained |
| Grafana returned an empty response | Host port was mapped to container port 3001 although Grafana listened on 3000 | Compared `docker compose ps` with Grafana logs | Map host 3001 to container 3000 | Optional backfill `70-challenge-grafana-port.png` |
| Jenkins image build failed | BuildKit cache mounts were sent to the legacy builder | Read the Docker error and inspected the Jenkins Docker CLI plugins | Add Buildx and use `docker buildx build --load` | Successful fix supported by `19-jenkins-build-tools.png` and `46-complete-jenkins-stage-view.png` |
| Jenkins smoke test timed out | `localhost` inside Jenkins referred to Jenkins while the application was a sibling container | Compared the successful container ID with repeated failed requests | Poll Docker health and check endpoints through `docker exec` | Successful pipeline in `46-complete-jenkins-stage-view.png` |
| GitHub could not initially trigger useful work | A webhook cannot create a Jenkins job | Checked webhook delivery and Jenkins job configuration | Create/scan the Multibranch Pipeline before retesting | `25-github-webhook-200.png` and `27-jenkins-github-trigger.png` |
| AWS stages could not call `sshagent` | The Jenkins SSH Agent plugin was not installed | Jenkins reported that the pipeline DSL method did not exist | Install/enable the SSH Agent plugin | Installed plugin shown in `18-jenkins-plugins.png` |
| Ansible installation failed | Amazon Linux system Python 3.9 was below the selected Ansible requirement | `pip` listed incompatible Python requirements | Install isolated Python 3.13 and Ansible Core 2.22.1 | Successful version in `41-ansible-version-control-node.png` |
| Managed host-key upload failed on repeat run | A previous secret-file copy had restrictive permissions | First transfer succeeded; later SCP returned permission denied | Upload to a unique build-number path, then atomically replace and `chmod 600` | Successful credentials/connectivity in `40-aws-jenkins-credentials-ids.png` and `43-ansible-ping.png` |
| Control-node SSH suddenly failed | EC2 public IPv4 changed after stop/start while Jenkins retained the old pinned host entry | Compared the old/new public address and SSH verification error | Verify the new fingerprint and update `aws-control-known-hosts` | Successful subsequent deployment in Figures 9–10 |
| Grafana password validation failed | The initial secret did not meet the minimum-length policy | Ansible assertion showed the failed length policy | Replace it with a compliant secret-text credential | Working dashboards in `14-grafana-dashboard.png` and `60-production-grafana-dashboard.png` |

Select three or four challenges that cover different parts of the lifecycle. Strong choices are BuildKit, sibling-container networking, Python/Ansible compatibility and repeatable SSH host-key management.

For each selected challenge:

1. describe the observed symptom;
2. show evidence-based diagnosis;
3. explain alternative solutions considered;
4. justify the selected solution;
5. state the verified outcome;
6. explain what was learned.

Failure screenshots are not required. Use the exact console messages described in your implementation notes, current successful evidence and small Jenkinsfile/Dockerfile excerpts to substantiate the analysis. Do not invent failures or results.

Recommended 300-word structure:

1. one sentence introducing troubleshooting as iterative feedback;
2. a compact table naming four challenges, causes and fixes;
3. one paragraph analysing BuildKit and container networking;
4. one paragraph analysing Python/Ansible and repeatable SSH/host-key management;
5. one concluding sentence explaining how the fixes improved reliability and idempotence.

---

# 5. Conclusion and personal reflection — approximately 300 words

## 5.1 Findings

Write one paragraph that answers whether the project met the lifecycle objective:

- Git/GitHub provided source traceability;
- Jenkins automated build, test and release;
- one versioned image was promoted through staging and production;
- Ansible automated repeatable configuration/deployment;
- health, Prometheus and Grafana provided operational feedback;
- rollback demonstrated recovery.

Avoid listing every command.

## 5.2 Comparison with other approaches

Write one paragraph comparing:

- traditional development-to-operations handover and large Waterfall release batches;
- Agile iteration without integrated operations;
- DevOps as an extension that connects development, delivery and operation.

Do not claim that DevOps replaces Agile; explain how they complement one another.

## 5.3 Personal learning

Write one genuine reflective paragraph:

- initial understanding;
- most difficult concept;
- action taken;
- changed understanding;
- impact on professional practice.

Connect this with the earlier PRES1 learning, but **do not reuse submitted wording** without authorisation.

## 5.4 Future improvements

Write one prioritised paragraph rather than an unranked wish list. Recommended order:

1. persistent database and authentication because current data/security limitations affect the application directly;
2. infrastructure as code and isolated ephemeral Jenkins agents to improve repeatability and separation;
3. vulnerability scanning, software bill of materials, central logs and alerts;
4. blue-green/canary or Kubernetes only when scale and availability justify the complexity.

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

Reference-format examples to verify against Cite Them Right; replace each placeholder with the date the source was actually accessed:

- Jenkins (n.d.) *Pipeline*. Available at: https://www.jenkins.io/doc/book/pipeline/ (Accessed: [actual access date]).
- Quarkus (n.d.) *Using OpenAPI and Swagger UI*. Available at: https://quarkus.io/guides/openapi-swaggerui/ (Accessed: [actual access date]).
- Forsgren, N., Humble, J. and Kim, G. (2018) *Accelerate: The science of lean software and DevOps*. Portland, OR: IT Revolution.

Use the supplied reading list to find quotations/references.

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

## AI-use acknowledgement

Write an acknowledgement that describes AI support as help organising ideas, proofchecking code and writing and help finding solutions to problems when stuck. Do not claim AI has done anything else.

---

# Final first-class checklist

- [ ] Introduction defines DevOps and clearly states report objectives.
- [ ] Case-study requirements and selection rationale are explicit.
- [ ] Every lifecycle stage contains implementation evidence and evaluation.
- [ ] GitHub push triggers Jenkins automatically.
- [ ] Jenkins—not GitHub Actions—performs CI/CD.
- [ ] Tests, coverage, image smoke test and health verification are automated.
- [ ] The same versioned image tag is promoted through staging and production; do not call the tag immutable without digest-level evidence.
- [ ] Ansible deployment and rollback are demonstrated.
- [ ] Monitoring evidence accurately shows the observed operational state; do not imply a failure/recovery monitoring experiment unless it was performed and captured.
- [ ] Challenges are genuine and solutions are critically justified.
- [ ] Reflection explains changed understanding and professional impact.
- [ ] Limitations and future improvements are prioritised.
- [ ] All figures are numbered, explained and readable.
- [ ] No passwords, tokens, private keys or secret credential values appear in screenshots or excerpts; operational identifiers are included only where useful and permitted for the confidential submission.
- [ ] Harvard citations are consistent.
- [ ] Word count is checked.
- [ ] AI use is accurately acknowledged.
- [ ] PDF opens correctly after export.

## Final rubric coverage matrix

| Brief criterion | Planned sections | Evidence | Remaining risk |
|---|---|---|---|
| Introduction — 7% | 1 | Academic DevOps sources; no screenshot needed | Cite credible sources and keep the definition concise and accurate. |
| Case-study overview — 8% | 2 | Figures 1–2; verified API and requirements | Create the lifecycle diagram; ensure rationale and requirements match the implementation. |
| DevOps cycle — 60% | 3.1–3.8 | Figures 3–13; Jenkinsfile, tests, Compose, Ansible and monitoring configuration | Refresh Jenkins test evidence to show all nine tests; explain tag mutability and actual operational limits. |
| Challenges and solutions — 10% | 4 | Corrective configuration, successful stage evidence and student-confirmed experience | Historical failure claims need the student's truthful recollection; no failure screenshots are present. |
| Conclusion/reflection — 10% | 5 | Findings from the verified lifecycle | Personal learning and comparison with other methods must be written by the student, not inferred. |
| Writing and references — 5% | Whole report | Figure/table captions, citations and final PDF | Apply Arial 12 pt, 1.5 spacing, justified body, pagination and Harvard referencing; use the confirmed Friday, 18 December 2026, 4:00 PM deadline and check the final filename. |
