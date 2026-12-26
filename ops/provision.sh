#!/usr/bin/env bash
set -euo pipefail
# Linux lab agent. Keep Terraform state in a stable local directory across builds.
export TF_DATA_DIR="$HOME/.smartcampus-lab/tf-data"
state="$HOME/.smartcampus-lab/tp7.tfstate"
umask 077
mkdir -p "$TF_DATA_DIR" infra/tp7/ansible/inventaire
ssh-keygen -y -f "${SC_KEY:?missing Jenkins key}" > infra/terraform-tp7/noeud/cle.pub
cd infra/terraform-tp7
docker network inspect campusdemo_default >/dev/null || { echo "Start the campusdemo stack on this Docker host first"; exit 1; }
terraform init -input=false
terraform validate
terraform plan -input=false -state="$state" -var=campus_network=campusdemo_default -out=tfplan
# Only apply non-destructive lab plans automatically.
terraform show -json tfplan | python3 -c 'import sys,json; sys.exit(any("delete" in r["change"]["actions"] for r in json.load(sys.stdin).get("resource_changes",[])))'
terraform apply -input=false -state="$state" tfplan
terraform output -state="$state" -raw inventaire > ../tp7/ansible/inventaire/hosts.ini
