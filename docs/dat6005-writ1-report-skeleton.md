# DAT6005 WRIT1 — DevOps Implementation Report Skeleton

> **Target:** 3,000-word equivalent.  
> **Prose target:** approximately 2,850 words, leaving roughly 150 words/equivalent for captions, tables and diagrams that may count under the brief.  
> Replace every bracketed instruction. Do not submit placeholder text.

## Title page

- Student ID: `[STUDENT ID]`
- Module: DAT6005
- Assessment: WRIT1 — DevOps Implementation Report
- Case study: Study Planner API
- Word count: `[FINAL COUNT]`
- Submission date: `[MOODLE DEADLINE]`

Do not include confidential credentials or unnecessary personal information.

## Contents

Generate this automatically in Word after applying heading styles.

## List of figures and tables

Use numbered captions and refer to every figure/table from the main text.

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

**Evidence/citation placeholders:** `[CITATION]`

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

**Figure placeholders:**

- `[FIGURE 1: APPLICATION ARCHITECTURE]`
- `[FIGURE 2: CI/CD ARCHITECTURE]`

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

**Evidence:**

- `[FIGURE: TASK BOARD OR TIMELINE]`
- `[TABLE: RISKS AND MITIGATIONS]`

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

**Evidence:**

- `[FIGURE: VS CODE PROJECT]`
- `[FIGURE: GIT COMMIT HISTORY]`
- `[CODE EXCERPT: IMPORTANT IMPLEMENTATION]`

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

**Evidence:**

- `[FIGURE: SUCCESSFUL MAVEN BUILD]`
- `[FIGURE: JAR ARTEFACT]`
- `[FIGURE: DOCKER IMAGE LAYERS/SIZE]`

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

**Evidence:**

- `[FIGURE: JUNIT RESULTS]`
- `[FIGURE: JACOCO REPORT]`
- `[FIGURE: FAILED THEN FIXED PIPELINE]`
- `[CODE EXCERPT: REPRESENTATIVE TEST]`

## 3.5 Release — approximately 200 words

Explain:

- Jenkins creates `1.0.<build>-<commit>`;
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

**Evidence:**

- `[FIGURE: JENKINS RELEASE VERSION]`
- `[FIGURE: DOCKER HUB TAG]`
- `[TABLE: COMMIT, BUILD, IMAGE AND ENVIRONMENT]`

## 3.6 Deploy — approximately 300 words

Explain:

- AWS Academy staging and production EC2 instances;
- Jenkins container as the Ansible control node and EC2 as managed nodes;
- Jenkins SSH credential;
- Ansible inventory/host parameters;
- playbook tasks;
- Docker installation;
- configuration copy;
- image pull;
- Compose update;
- health verification;
- manual production approval.

Explain why temporary AWS Academy API credentials were not embedded in Jenkins: the instances were created through the lab console and subsequent deployment used pinned SSH host keys.

Explain the webhook:

- GitHub push event;
- temporary ngrok endpoint;
- Jenkins build starts automatically.

Evaluate deployment strategy:

- current Compose update resembles recreate/rolling at container level;
- downtime and single-instance limitations;
- compare with blue-green or canary;
- explain why the simpler approach is proportionate.

Evaluate Learner Lab constraints such as budget, temporary sessions, changing public IP addresses and the need to stop/terminate unused instances.

Include rollback:

- previous image tag;
- playbook redeployment;
- measured recovery time.

**Evidence:**

- `[FIGURE: SUCCESSFUL GITHUB WEBHOOK]`
- `[FIGURE: STAGING ANSIBLE OUTPUT]`
- `[FIGURE: PRODUCTION APPROVAL]`
- `[FIGURE: PRODUCTION DEPLOYMENT]`
- `[FIGURE: ROLLBACK]`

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

**Evidence:** `[FIGURE: CONTAINER HEALTH AND LOGS]`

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

**Evidence:**

- `[FIGURE: PROMETHEUS TARGET UP]`
- `[FIGURE: GRAFANA DASHBOARD]`
- `[FIGURE: FAILURE/RECOVERY SIGNAL]`

---

# 4. Challenges and solutions — approximately 300 words

Use a structured table before detailed analysis:

| Challenge | Cause | Investigation | Solution | Evidence/learning |
|---|---|---|---|---|
| Docker engine unavailable initially | Docker Desktop stopped | Client existed but API failed | Start engine and verify server | `[EVIDENCE]` |
| Grafana image could not be pulled | Requested `13.4.0` tag did not exist | Compared Compose output with registry tags | Pin verified `13.3.2` release | `[EVIDENCE]` |
| Grafana returned an empty response | Host port was mapped to container port 3001 although Grafana listened on 3000 | Compared `docker compose ps` with Grafana logs | Map host 3001 to container 3000 | `[EVIDENCE]` |
| Jenkins smoke test timed out | `localhost` inside the Jenkins container referred to Jenkins, while the application was a sibling container | Compared the successful `docker run` identifier with repeated failed health requests | Poll Docker health and run endpoint checks through `docker exec` | `[EVIDENCE]` |
| Jenkins webhook cannot reach local VM | NAT/private network | GitHub delivery failure | ngrok HTTPS tunnel | `[EVIDENCE]` |
| Jenkins requires deployment secrets | Credentials cannot be committed | Security review | Jenkins Credentials and masking | `[EVIDENCE]` |
| Deployment fails | `[ACTUAL CAUSE]` | Logs and Ansible output | `[ACTUAL FIX]` | `[EVIDENCE]` |
| Monitoring metric absent | `[ACTUAL CAUSE]` | Prometheus query/target | `[ACTUAL FIX]` | `[EVIDENCE]` |

For two or three genuine challenges:

1. describe the observed symptom;
2. show evidence-based diagnosis;
3. explain alternative solutions considered;
4. justify the selected solution;
5. explain what was learned.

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

Example placeholders:

- `[AUTHOR] ([YEAR]) [TITLE]. Available at: [URL] (Accessed: [DATE]).`
- `[BOOK AUTHOR] ([YEAR]) *[BOOK TITLE]*. [EDITION]. [PLACE]: [PUBLISHER].`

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
