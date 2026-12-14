def call(Map c, String status) {
    def colors = [SUCCESS: 'good', FAILURE: 'danger', UNSTABLE: 'warning']
    slackSend(
        channel: c.slackChannel,
        color: colors[status] ?: '#999999',
        message: "*${status}* — ${c.name} `${env.BRANCH_NAME}` #${env.BUILD_NUMBER} (<${env.BUILD_URL}|open>)"
    )
}
