// dockerBuildPush(registry:, image:, tag:, credentialsId:, dockerfile:, context:)
def call(Map a) {
    def full = "${a.registry}/${a.image}:${a.tag}"
    withCredentials([usernamePassword(credentialsId: a.credentialsId,
                                      usernameVariable: 'REG_USER',
                                      passwordVariable: 'REG_PASS')]) {
        sh """
            echo "\$REG_PASS" | docker login ${a.registry} -u "\$REG_USER" --password-stdin
            docker build -f ${a.dockerfile} -t ${full} ${a.context}
            docker push ${full}
            docker logout ${a.registry}
        """
    }
    if (env.BRANCH_NAME == 'main') {
        sh "docker tag ${full} ${a.registry}/${a.image}:latest && docker push ${a.registry}/${a.image}:latest"
    }
}
