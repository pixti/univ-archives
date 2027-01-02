"""psutil로 얻을 수 없는 정보(모델명, 캐시 크기, 그래픽 카드)를 윈도우 CIM으로 조회한다."""
import json
import subprocess
import sys


def query(class_name, *properties):
    """CIM 클래스의 속성을 사전의 목록으로 돌려준다. 실패하면 빈 목록이다."""
    if sys.platform != "win32":
        return []
    command = (
        "[Console]::OutputEncoding=[Text.Encoding]::UTF8;"
        f"Get-CimInstance {class_name} | Select-Object {','.join(properties)} | ConvertTo-Json -Compress"
    )
    try:
        done = subprocess.run(
            ["powershell", "-NoProfile", "-Command", command],
            capture_output=True, timeout=20, creationflags=subprocess.CREATE_NO_WINDOW,
        )
        data = json.loads(done.stdout.decode("utf-8") or "[]")
    except (OSError, subprocess.SubprocessError, ValueError):
        return []
    return data if isinstance(data, list) else [data]
