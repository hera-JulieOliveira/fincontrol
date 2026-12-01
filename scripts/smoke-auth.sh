#!/usr/bin/env bash
# Teste ponta a ponta de autenticação e permissões. Requer o backend rodando e jq.
set -euo pipefail
API=${API:-http://localhost:8080}
BODY=$(mktemp)

req() { # metodo caminho token [corpo]
  local args=(-s -o "$BODY" -w '%{http_code}' -X "$1" "$API$2" -H 'Content-Type: application/json')
  if [ -n "${3:-}" ]; then args+=(-H "Authorization: Bearer $3"); fi
  if [ -n "${4:-}" ]; then args+=(-d "$4"); fi
  curl "${args[@]}"
}

check() { # descricao esperado obtido
  if [ "$2" = "$3" ]; then
    echo "OK     $1 ($3)"
  else
    echo "FALHOU $1: esperado $2, obtido $3"; cat "$BODY"; echo; exit 1
  fi
}

S=$(req POST /auth/registrar "" '{"nome":"Ana Admin","email":"ana@teste.com","senha":"senha12345"}')
check "registrar Ana" 201 "$S"
S=$(req POST /auth/registrar "" '{"nome":"Bruno Leitor","email":"bruno@teste.com","senha":"senha12345"}')
check "registrar Bruno" 201 "$S"
S=$(req POST /auth/registrar "" '{"nome":"Ana","email":"ana@teste.com","senha":"senha12345"}')
check "e-mail duplicado" 409 "$S"
S=$(req POST /auth/registrar "" '{"nome":"","email":"invalido","senha":"123"}')
check "validacao de campos" 400 "$S"

S=$(req POST /auth/login "" '{"email":"ana@teste.com","senha":"errada123"}')
check "login com senha errada" 401 "$S"
S=$(req POST /auth/login "" '{"email":"ana@teste.com","senha":"senha12345"}')
check "login Ana" 200 "$S"
TOKEN_A=$(jq -r .accessToken "$BODY")

S=$(req GET /empresas "")
check "sem token" 401 "$S"
S=$(req GET /me "$TOKEN_A")
check "GET /me" 200 "$S"

S=$(req POST /empresas "$TOKEN_A" '{"razaoSocial":"Acme LTDA","cnpj":"11111111111111"}')
check "CNPJ invalido" 422 "$S"
S=$(req POST /empresas "$TOKEN_A" '{"razaoSocial":"Acme LTDA","nomeFantasia":"Acme","cnpj":"11.222.333/0001-81"}')
check "criar empresa" 201 "$S"
EMPRESA=$(jq -r .id "$BODY")
S=$(req POST /empresas "$TOKEN_A" '{"razaoSocial":"Outra","cnpj":"11222333000181"}')
check "CNPJ duplicado" 409 "$S"

S=$(req POST "/empresas/$EMPRESA/categorias" "$TOKEN_A" '{"nome":"Vendas","tipo":"RECEITA","cor":"#22AA55"}')
check "ADMIN cria categoria" 201 "$S"
S=$(req POST "/empresas/$EMPRESA/categorias" "$TOKEN_A" '{"nome":"vendas","tipo":"RECEITA"}')
check "categoria duplicada" 409 "$S"

S=$(req POST "/empresas/$EMPRESA/membros" "$TOKEN_A" '{"email":"bruno@teste.com","papel":"LEITOR"}')
check "ADMIN adiciona Bruno como LEITOR" 201 "$S"

S=$(req POST /auth/login "" '{"email":"bruno@teste.com","senha":"senha12345"}')
TOKEN_B=$(jq -r .accessToken "$BODY")
S=$(req GET "/empresas/$EMPRESA/categorias" "$TOKEN_B")
check "LEITOR consulta categorias" 200 "$S"
S=$(req POST "/empresas/$EMPRESA/categorias" "$TOKEN_B" '{"nome":"Aluguel","tipo":"DESPESA"}')
check "LEITOR tenta criar categoria" 403 "$S"
S=$(req GET "/empresas/$EMPRESA/membros" "$TOKEN_B")
check "LEITOR tenta listar membros" 403 "$S"

S=$(req POST /auth/registrar "" '{"nome":"Carla","email":"carla@teste.com","senha":"senha12345"}')
TOKEN_C=$(jq -r .accessToken "$BODY")
S=$(req GET "/empresas/$EMPRESA/categorias" "$TOKEN_C")
check "nao-membro acessa empresa alheia" 403 "$S"

echo; echo "Todos os cenarios passaram."
