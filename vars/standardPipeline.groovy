/**
 * Standard CI/CD pipeline for all microservices.
 *
 * Usage in a service Jenkinsfile:
 *   @Library('company-shared-lib@main') _
 *   standardPipeline(name: 'orders-service', buildTool: 'maven')
 */
def call(Map cfg = [:]) {
    // ---- defaults + validation ----
    def c = org.company.PipelineConfig.resolve(cfg)

    pipeline {
        agent { label c.agentLabel }

        options {
            timeout(time: c.timeoutMinutes, unit: 'MINUTES')
            buildDiscarder(logRotator(numToKeepStr: '20'))
            disableConcurrentBuilds()
            timestamps()
        }

        environment {
            REGISTRY   = "${c.registry}"
            IMAGE_NAME = "${c.name}"
        }

        stages {
            stage('Checkout') {
                steps {
                    checkout scm
                    script {
                        env.GIT_SHORT = sh(script: 'git rev-parse --short HEAD', returnStdout: true).trim()
                        env.IMAGE_TAG = "${env.BRANCH_NAME.replaceAll('[^a-zA-Z0-9._-]', '-')}-${env.BUILD_NUMBER}-${env.GIT_SHORT}"
                    }
                }
            }

            stage('Build & Unit Test') {
                steps {
                    script { buildApp(c) }
                }
                post {
                    always {
                        script { publishTestResults(c) }
                    }
                }
            }

            stage('Code Quality') {
                when { expression { c.sonar } }
                steps {
                    withSonarQubeEnv(c.sonarServer) {
                        sh c.sonarCmd
                    }
                    timeout(time: 10, unit: 'MINUTES') {
                        waitForQualityGate abortPipeline: true
                    }
                }
            }

            stage('Docker Build & Push') {
                when { anyOf { branch 'main'; branch 'develop'; branch 'release/*' } }
                steps {
                    script {
                        dockerBuildPush(
                            registry: c.registry,
                            image: c.name,
                            tag: env.IMAGE_TAG,
                            credentialsId: c.registryCredentials,
                            dockerfile: c.dockerfile,
                            context: c.dockerContext
                        )
                    }
                }
            }

            stage('Image Scan') {
                when { expression { c.trivy && (env.BRANCH_NAME in ['main', 'develop'] || env.BRANCH_NAME.startsWith('release/')) } }
                steps {
                    sh "trivy image --exit-code 1 --severity CRITICAL ${c.registry}/${c.name}:${env.IMAGE_TAG}"
                }
            }

            stage('Deploy DEV') {
                when { branch 'develop' }
                steps {
                    script { deployHelm(c, 'dev', env.IMAGE_TAG) }
                }
            }

            stage('Deploy STAGING') {
                when { anyOf { branch 'main'; branch 'release/*' } }
                steps {
                    script { deployHelm(c, 'staging', env.IMAGE_TAG) }
                }
            }

            stage('Approve PROD') {
                when { branch 'main' }
                steps {
                    timeout(time: 24, unit: 'HOURS') {
                        input message: "Deploy ${c.name}:${env.IMAGE_TAG} to PRODUCTION?",
                              submitter: c.prodApprovers
                    }
                }
            }

            stage('Deploy PROD') {
                when { branch 'main' }
                steps {
                    script { deployHelm(c, 'prod', env.IMAGE_TAG) }
                }
            }
        }

        post {
            success { script { notifySlack(c, 'SUCCESS') } }
            failure { script { notifySlack(c, 'FAILURE') } }
            unstable { script { notifySlack(c, 'UNSTABLE') } }
            cleanup { cleanWs() }
        }
    }
}
