pipeline {
  agent any
  options { skipDefaultCheckout(true); disableConcurrentBuilds() }
  parameters {
    booleanParam(name: 'MINIKUBE', defaultValue: false, description: 'Déployer sur le profil minikube local')
    booleanParam(name: 'TP7', defaultValue: false, description: 'Agent Linux local avec Terraform, Ansible et identifiants')
  }
  stages {
    stage('Checkout') { steps { checkout scm } }
    stage('Tests et JAR complet') {
      steps {
        script {
          if (isUnix()) { sh 'mvn -B clean verify' }
          else { bat 'mvn -B clean verify' }
        }
        archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
      }
      post { always { junit allowEmptyResults: true, testResults: 'target/*-reports/TEST-*.xml' } }
    }
    stage('Image Docker') {
      steps {
        script {
          if (isUnix()) { sh 'docker build -t smartcampus:integration .' }
          else { bat 'docker build -t smartcampus:integration .' }
        }
      }
    }
    stage('Minikube') {
      when { expression { params.MINIKUBE } }
      steps {
        script {
          if (isUnix()) { sh 'bash ops/minikube.sh' }
          else { bat '"C:/Program Files/Git/bin/bash.exe" --noprofile --norc ops/minikube.sh' }
        }
      }
    }
    stage('Infrastructure Terraform') {
      when { expression { params.TP7 } }
      steps {
        script { if (!isUnix()) { error('TP7 nécessite un agent Linux local') } }
        withCredentials([sshUserPrivateKey(credentialsId: 'smartcampus-ssh', keyFileVariable: 'SC_KEY')]) {
          sh 'bash ops/provision.sh'
        }
      }
    }
    stage('Configuration Ansible') {
      when { expression { params.TP7 } }
      steps {
        withCredentials([sshUserPrivateKey(credentialsId: 'smartcampus-ssh', keyFileVariable: 'ANSIBLE_PRIVATE_KEY_FILE'),
                         file(credentialsId: 'vault-pass', variable: 'ANSIBLE_VAULT_PASSWORD_FILE')]) {
          dir('infra/tp7/ansible') {
            sh '''
              set -eu
              ansible-inventory --graph
              ansible all -m ping
              ansible-playbook site.yml --syntax-check
              ansible-lint site.yml
              ansible-playbook site.yml -e campus_proxy=true
              for port in 8081 8082; do curl -fsS --retry 8 --retry-all-errors http://127.0.0.1:$port/api/health; done
            '''
          }
        }
      }
    }
  }
}
