"""
운영체제 과제 #5 : 디스크 스케줄링 알고리즘 구현 - 실행 파일

사용법
    python main.py              GUI 실행 (기본)
    python main.py --cli        콘솔 모드 (과제 실행예제와 동일한 입출력)

입력 파일은 이 파일과 같은 폴더의 Input.txt 로 고정되어 있다.
(테스트용으로 다른 파일을 쓰고 싶을 때만 마지막 인자로 경로를 줄 수 있음)
"""

import sys


def main(argv):
    args = [a for a in argv if not a.startswith("--")]
    path = args[0] if args else None

    if "--cli" in argv:
        from console_app import run_console
        return run_console(path)

    try:
        import tkinter  # noqa: F401
    except ImportError:
        print("tkinter 를 사용할 수 없어 콘솔 모드로 실행합니다.")
        from console_app import run_console
        return run_console(path)

    _enable_high_dpi()
    from gui import run_gui
    return run_gui(path)


def _enable_high_dpi():
    """Windows 고해상도 화면에서 글자가 흐려지지 않도록 설정"""
    if sys.platform != "win32":
        return
    try:
        import ctypes
        ctypes.windll.shcore.SetProcessDpiAwareness(1)
    except (AttributeError, OSError):
        pass


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
