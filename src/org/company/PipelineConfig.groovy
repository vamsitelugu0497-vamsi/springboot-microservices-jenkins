package org.company

class PipelineConfig implements Serializable {

    static final List SUPPORTED_TOOLS = ['maven', 'gradle', 'npm', 'python', 'go']

    static Map resolve(Map user) {
        def d = [
            buildTool          : 'maven',
            buildArgs          : '',
            agentLabel         : 'docker',
            timeoutMinutes     : 45,
            registry           : 'registry.example.com/myorg',
            registryCredentials: 'registry-creds',
            dockerfile         : 'Dockerfile',
            dockerContext      : '.',
            sonar              : true,
            sonarServer        : 'sonarqube',
            sonarCmd           : 'mvn -B sonar:sonar',
            trivy              : true,
            helmChart          : 'charts/service',
            helmValuesDir      : 'deploy',
            namespacePrefix    : 'apps',
            prodApprovers      : 'release-managers',
            slackChannel       : '#ci-builds'
        ]
        def c = d + user
        if (!c.name) {
            throw new IllegalArgumentException("'name' is required")
        }
        if (!(c.buildTool in SUPPORTED_TOOLS)) {
            throw new IllegalArgumentException("buildTool must be one of ${SUPPORTED_TOOLS}")
        }
        return c
    }
}
