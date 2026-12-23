pipeline {
  agent any
  options { disableConcurrentBuilds() }
  stages {
    stage('Source') {
      steps {
        deleteDir()
        sh '''
          set -eu
          echo "$REVISION" | grep -Ex '[0-9a-f]{40}'
          git clone --no-checkout --branch main http://gitea:3000/***/fxmart.git .
          git checkout --detach "$REVISION"
          test "$(git rev-parse HEAD)" = "$REVISION"
          git log -1 --oneline
        '''
      }
    }
    stage('Test') {
      steps { sh 'docker build --no-cache --progress=plain --target test -t my-lab:test ./project' }
    }
    stage('Build') {
      steps { sh 'docker build -t my-lab:1 ./project' }
    }
    stage('Smoke') {
      steps { sh 'docker run --rm my-lab:1' }
    }
  }
}
