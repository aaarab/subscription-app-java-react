#!/bin/bash
# Check if the specific realm OIDC configuration is reachable
curl -f http://localhost:9080/realms/kata/.well-known/openid-configuration || exit 1