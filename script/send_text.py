import argparse
import json
import sys
import urllib.error
import urllib.parse
import urllib.request


def post_json(url, payload, headers=None):
    request = urllib.request.Request(
        url,
        data=json.dumps(payload).encode(),
        headers={"Content-Type": "application/json", **(headers or {})},
        method="POST",
    )
    with urllib.request.urlopen(request) as response:
        return json.load(response)


def post_form(url, fields, headers=None):
    request = urllib.request.Request(
        url,
        data=urllib.parse.urlencode(fields).encode(),
        headers={"Content-Type": "application/x-www-form-urlencoded", **(headers or {})},
        method="POST",
    )
    with urllib.request.urlopen(request) as response:
        return json.load(response)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base-url", default="http://localhost:8080")
    parser.add_argument("--usuario", default="LuigiNeto")
    parser.add_argument("--senha", default="1324")
    parser.add_argument("--numero", required=True, help="Formato: +55DDDNÚMERO")
    parser.add_argument("--mensagem", required=True)
    args = parser.parse_args()

    login = post_json(f"{args.base_url}/api/auth/login", {"nome": args.usuario, "senha": args.senha})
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
        print(f"API indisponivel: {exc.reason}", file=sys.stderr)
        raise SystemExit(1)
