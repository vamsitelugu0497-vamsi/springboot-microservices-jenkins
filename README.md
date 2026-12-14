# Jenkins Shared Library (company-shared-lib)

```
├── vars/
│   ├── standardPipeline.groovy   # main entry point
│   ├── buildApp.groovy           # maven / gradle / npm / python / go
│   ├── publishTestResults.groovy
│   ├── dockerBuildPush.groovy
│   ├── deployHelm.groovy
│   └── notifySlack.groovy
├── src/org/company/PipelineConfig.groovy   # defaults + validation
└── examples/
```

## Setup
1. Push this repo to Git (e.g. `jenkins-shared-library`).
2. Jenkins → Manage Jenkins → System → Global Trusted Pipeline Libraries
   - Name: `company-shared-lib`
   - Default version: `main`
   - Retrieval: Modern SCM → your Git repo
3. Add each service as a Multibranch Pipeline job.
4. Service Jenkinsfile:
   ```groovy
   @Library('company-shared-lib@main') _
   standardPipeline(name: 'orders-service', buildTool: 'maven')
   ```

## Required Jenkins credentials / plugins
- `registry-creds` (username/password), `kubeconfig-dev|staging|prod` (secret file)
- Plugins: Pipeline, Multibranch, Docker Pipeline, SonarQube Scanner, Slack Notification, Credentials Binding
- Agents with: docker, helm, kubectl, trivy (and mvn/node/go as needed)

## Branch flow
| Branch      | Build/Test | Image push | Deploy                      |
|-------------|-----------|------------|-----------------------------|
| PR / feature| yes       | no         | no                          |
| develop     | yes       | yes        | dev                         |
| release/*   | yes       | yes        | staging                     |
| main        | yes       | yes        | staging → approval → prod   |

## Overridable options
`buildTool, buildArgs, agentLabel, timeoutMinutes, registry, registryCredentials, dockerfile,
dockerContext, sonar, sonarServer, sonarCmd, trivy, helmChart, helmValuesDir, namespacePrefix,
prodApprovers, slackChannel`
