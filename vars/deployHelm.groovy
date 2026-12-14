// deployHelm(config, 'dev'|'staging'|'prod', imageTag)
def call(Map c, String envName, String tag) {
    def ns = "${c.namespacePrefix}-${envName}"
    withCredentials([file(credentialsId: "kubeconfig-${envName}", variable: 'KUBECONFIG')]) {
        sh """
            helm upgrade --install ${c.name} ${c.helmChart} \
              --namespace ${ns} --create-namespace \
              -f ${c.helmValuesDir}/values-${envName}.yaml \
              --set image.repository=${c.registry}/${c.name} \
              --set image.tag=${tag} \
              --atomic --timeout 5m
            kubectl -n ${ns} rollout status deployment/${c.name} --timeout=180s
        """
    }
}
