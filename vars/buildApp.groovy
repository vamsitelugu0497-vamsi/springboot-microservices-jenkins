// Builds and unit-tests the app based on c.buildTool
def call(Map c) {
    switch (c.buildTool) {
        case 'maven':
            sh "mvn -B -ntp clean verify ${c.buildArgs}"
            break
        case 'gradle':
            sh "./gradlew clean build ${c.buildArgs}"
            break
        case 'npm':
            sh "npm ci && npm run lint --if-present && npm test ${c.buildArgs} && npm run build --if-present"
            break
        case 'python':
            sh '''
                python3 -m venv .venv
                . .venv/bin/activate
                pip install -r requirements.txt
                pytest --junitxml=reports/junit.xml
            '''
            break
        case 'go':
            sh "go test ./... -v ${c.buildArgs} && go build ./..."
            break
        default:
            error "Unsupported buildTool: ${c.buildTool}"
    }
}
