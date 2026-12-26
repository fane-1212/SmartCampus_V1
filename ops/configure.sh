#!/usr/bin/env bash
set -euo pipefail
umask 077
# Keep Ansible config and private credentials on the Linux filesystem.
work=$(mktemp -d "$HOME/.campus-ansible.XXXXXXXX")
trap 'rm -rf -- "$work"' EXIT
cp -R infra/tp7/ansible "$work/project"
chmod 700 "$work/project"
tr -d '\r' < "$ANSIBLE_PRIVATE_KEY_FILE" > "$work/key"
tr -d '\r' < "$ANSIBLE_VAULT_PASSWORD_FILE" > "$work/password"
export ANSIBLE_PRIVATE_KEY_FILE="$work/key"
export ANSIBLE_VAULT_PASSWORD_FILE="$work/password"
cd "$work/project"
export ANSIBLE_CONFIG="$PWD/ansible.cfg"
test -s inventaire/hosts.ini
ansible-inventory --graph
ansible-playbook site.yml --syntax-check
ansible-lint --offline site.yml
ansible web -m ansible.builtin.wait_for_connection -a "timeout=45"
ansible web -m ansible.builtin.ping
ansible-playbook site.yml -e '{"campus_proxy":true}'
for port in 8081 8082; do
  curl -fsS --retry 8 --retry-all-errors "http://127.0.0.1:$port/api/health"
done
