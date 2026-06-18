import argparse
import json
import mimetypes
import secrets
import sys
import urllib.error
import urllib.request
from pathlib import Path


def post_json(url, payload, headers=None):
    request = urllib.request.Request(
        url,
        data=json.dumps(payload).encode(),
        headers={"Content-Type": "application/json", **(headers or {})},
        method="POST",
    )
    with urllib.request.urlopen(request) as response:
        return json.load(response)


def multipart(fields, file_field, file_path):
    boundary = "----whatservice-" + secrets.token_hex(12)
    chunks = []
    for name, value in fields.items():
        chunks.extend([
            f"--{boundary}\r\n".encode(),
            f'Content-Disposition: form-data; name="{name}"\r\n\r\n'.encode(),
            str(value).encode(),
            b"\r\n",
        ])
    mime = mimetypes.guess_type(file_path.name)[0] or "application/octet-stream"
    chunks.extend([
        f"--{boundary}\r\n".encode(),
        f'Content-Disposition: form-data; name="{file_field}"; filename="{file_path.name}"\r\n'.encode(),
        f"Content-Type: {mime}\r\n\r\n".encode(),
        file_path.read_bytes(),
        b"\r\n",
        f"--{boundary}--\r\n".encode(),
    ])
    return b"".join(chunks), boundary


def post_multipart(url, fields, file_path, headers=None):
    body, boundary = multipart(fields, "arquivo", file_path)
    request = urllib.request.Request(
        url,
        data=body,
        headers={"Content-Type": f"multipart/form-data; boundary={boundary}", **(headers or {})},
        method="POST",
    )
    with urllib.request.urlopen(request) as response:
        return json.load(response)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base-url", default="http://localhost:8080")
    parser.add_argument("--usuario", default="LuigiNeto")
    parser.add_argument("--senha", default="1324")
    parser.add_argument("--numero", required=True, help="Formato: +55DDDNUMERO")
    parser.add_argument("--mensagem", required=True)
    parser.add_argument("--arquivo", required=True)
    args = parser.parse_args()

    file_path = Path(args.arquivo)
    if not file_path.is_file():
        print(f"Arquivo nao encontrado: {file_path}", file=sys.stderr)
        raise SystemExit(1)

    login = post_json(f"{args.base_url}/api/auth/login", {"nome": args.usuario, "senha": args.senha})
    result = post_multipart(
        f"{args.base_url}/api/mensagens",
        {"numero": args.numero, "mensagem": args.mensagem},
        file_path,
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
