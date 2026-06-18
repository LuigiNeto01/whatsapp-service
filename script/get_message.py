import argparse
import json
import sys
import urllib.error
import urllib.parse
import urllib.request


def request_json(url, method="GET", payload=None, headers=None):
    data = None if payload is None else json.dumps(payload).encode()
    request = urllib.request.Request(
        url,
        data=data,
        headers={"Content-Type": "application/json", **(headers or {})},
        method=method,
    )
    with urllib.request.urlopen(request) as response:
        return json.load(response)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base-url", default="http://localhost:8080")
    parser.add_argument("--usuario", default="LuigiNeto")
    parser.add_argument("--senha", default="1324")
    parser.add_argument("--id", type=int)
    parser.add_argument("--status")
    parser.add_argument("--page", default="0")
    parser.add_argument("--size", default="20")
    args = parser.parse_args()

    login = request_json(f"{args.base_url}/api/auth/login", "POST", {"nome": args.usuario, "senha": args.senha})
    headers = {"Authorization": f"Bearer {login['token']}"}
    if args.id:
        result = request_json(f"{args.base_url}/api/mensagens/{args.id}", headers=headers)
    else:
        query = {"page": args.page, "size": args.size}
        if args.status:
            query["status"] = args.status
        result = request_json(f"{args.base_url}/api/mensagens?{urllib.parse.urlencode(query)}", headers=headers)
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
