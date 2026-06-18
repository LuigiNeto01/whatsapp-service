import argparse
import json
import sys
import urllib.error
import urllib.parse
import urllib.request


def post_json(url, payload, headers=None):
    data = json.dumps(payload).encode()
    request = urllib.request.Request(
        url,
        data=data,
        headers={"Content-Type": "application/json", **(headers or {})},
        method="POST",
    )
    with urllib.request.urlopen(request) as response:
        return json.load(response)


def post_form(url, fields, headers=None):
    data = urllib.parse.urlencode(fields).encode()
    request = urllib.request.Request(
        url,
        data=data,
        headers={"Content-Type": "application/x-www-form-urlencoded", **(headers or {})},
        method="POST",
    )
    with urllib.request.urlopen(request) as response:
        return json.load(response)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base-url", default="http://localhost:8080")
    parser.add_argument("--numero", required=True, help="Formato: +55DDDNUMERO")
    parser.add_argument("--mensagem", default="Teste de envio via whatsapp-service")
    args = parser.parse_args()

    login = post_json(
        f"{args.base_url}/api/auth/login",
        {"nome": "LuigiNeto", "senha": "1324"},
    )
    result = post_form(
        f"{args.base_url}/api/mensagens",
        {"numero": args.numero, "mensagem": args.mensagem},
        {"Authorization": f"Bearer {login['token']}"},
    )
    print(json.dumps(result, indent=2, ensure_ascii=False))


if __name__ == "__main__":
    try:
        main()
    except urllib.error.HTTPError as exc:
        print(exc.read().decode("utf-8", errors="replace"), file=sys.stderr)
        raise SystemExit(1)
    except urllib.error.URLError as exc:
        print(f"API indisponivel: {exc.reason}. Suba com: docker compose up -d --build", file=sys.stderr)
        raise SystemExit(1)
