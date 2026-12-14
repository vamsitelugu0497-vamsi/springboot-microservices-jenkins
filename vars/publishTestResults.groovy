def call(Map c) {
    def patterns = [
        maven : '**/target/surefire-reports/*.xml',
        gradle: '**/build/test-results/test/*.xml',
        npm   : '**/junit.xml',
        python: 'reports/junit.xml',
        go    : '**/report.xml'
    ]
    junit testResults: patterns[c.buildTool], allowEmptyResults: true
}
